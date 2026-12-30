package net.scorevi.tacz_innovations_kbhelper.wildcard;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class StructureLootScanner {
    private static final Logger LOGGER = LoggerFactory.getLogger("tacz_innovations_kbhelper");
    private static final long MAX_TEMPLATE_NBT_BYTES = 512L * 1024L * 1024L;
    private static final long SCAN_TIMEOUT_SECONDS = 120L;
    private static final int MAX_LOGGED_FAILURES = 10;
    private static final int MAX_FAILURE_MESSAGE_LENGTH = 160;
    private static final String[] CONTAINER_KEYWORDS = { "chest", "barrel", "crate", "shulker", "stash", "supply" };
    private static final ConcurrentHashMap<String, Boolean> CONTAINER_BLOCK_CACHE = new ConcurrentHashMap<>();
    private static volatile List<BlockEntityType<?>> blockEntityTypes;

    private StructureLootScanner() {
    }

    public static List<String> scan(ResourceManager resourceManager) {
        if (resourceManager == null)
            return null;
        Map<ResourceLocation, Resource> templateResources;
        Map<ResourceLocation, Resource> worldgenResources;
        boolean worldgenListingFailed = false;
        try {
            templateResources = resourceManager.listResources("structure", rl -> rl.getPath().endsWith(".nbt"));
        } catch (Throwable t) {
            LOGGER.warn("[tacz_wildcard] Structure template listing failed: {}", t.toString());
            return null;
        }
        try {
            worldgenResources = resourceManager.listResources("worldgen", rl -> rl.getPath().endsWith(".json"));
        } catch (Throwable t) {
            worldgenListingFailed = true;
            worldgenResources = Collections.emptyMap();
            LOGGER.warn("[tacz_wildcard] Worldgen listing failed (continuing with structure templates): {}",
                    t.toString());
        }
        if (templateResources.isEmpty() && worldgenResources.isEmpty()) {
            return worldgenListingFailed ? null : Collections.emptyList();
        }

        Set<String> tables = ConcurrentHashMap.newKeySet();
        List<String> failures = Collections.synchronizedList(new ArrayList<>());
        AtomicInteger failed = new AtomicInteger();
        int totalTasks = templateResources.size() + worldgenResources.size();
        int threads = Math.max(2, Math.min(12, Runtime.getRuntime().availableProcessors()));
        ExecutorService pool = Executors.newFixedThreadPool(threads, r -> {
            Thread thread = new Thread(r, "tacz-wildcard-structure-scan");
            thread.setDaemon(true);
            return thread;
        });
        boolean completed = false;
        try {
            for (Map.Entry<ResourceLocation, Resource> entry : templateResources.entrySet()) {
                String resourceId = entry.getKey().toString();
                Resource resource = entry.getValue();
                pool.execute(() -> {
                    try (InputStream in = resource.open()) {
                        CompoundTag root = NbtIo.readCompressed(in, NbtAccounter.create(MAX_TEMPLATE_NBT_BYTES));
                        extractTemplate(root, tables);
                    } catch (Throwable t) {
                        recordFailure(failures, failed, resourceId, t);
                    }
                });
            }
            for (Map.Entry<ResourceLocation, Resource> entry : worldgenResources.entrySet()) {
                String resourceId = entry.getKey().toString();
                Resource resource = entry.getValue();
                pool.execute(() -> {
                    try (InputStream in = resource.open()) {
                        JsonElement root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                        extractWorldgenJson(root, tables);
                    } catch (Throwable t) {
                        recordFailure(failures, failed, resourceId, t);
                    }
                });
            }
            pool.shutdown();
            completed = pool.awaitTermination(SCAN_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            pool.shutdownNow();
        }
        if (!completed) {
            LOGGER.warn(
                    "[tacz_wildcard] Structure scan did not finish within {} seconds; returning no result for fallback.",
                    SCAN_TIMEOUT_SECONDS);
            return null;
        }
        List<String> result = new ArrayList<>(tables);
        Collections.sort(result);
        int failedCount = failed.get();
        if (failedCount > 0) {
            int readable = totalTasks - failedCount;
            if (readable <= 0) {
                LOGGER.warn(
                        "[tacz_wildcard] Structure scan failed on all {} resources ({}); returning no result for fallback.",
                        totalTasks, summarizeFailures(failures));
                return null;
            }
            LOGGER.warn(
                    "[tacz_wildcard] Structure scan skipped {} of {} unreadable resources; continuing with partial coverage ({} container tables). Skipped: {}",
                    failedCount, totalTasks, result.size(), summarizeFailures(failures));
        }
        return result;
    }

    private static void recordFailure(List<String> failures, AtomicInteger failed, String resourceId, Throwable t) {
        failed.incrementAndGet();
        try {
            if (failures.size() < MAX_LOGGED_FAILURES) {
                String message = t.getMessage();
                if (message != null && message.length() > MAX_FAILURE_MESSAGE_LENGTH) {
                    message = message.substring(0, MAX_FAILURE_MESSAGE_LENGTH) + "...";
                }
                String reason = t.getClass().getSimpleName() + (message != null ? ": " + message : "");
                failures.add(resourceId + " (" + reason + ")");
            }
        } catch (Throwable ignored) {
        }
    }

    private static String summarizeFailures(List<String> failures) {
        try {
            synchronized (failures) {
                if (failures.isEmpty())
                    return "<details unavailable>";
                return String.join("; ", failures);
            }
        } catch (Throwable ignored) {
            return "<details unavailable>";
        }
    }

    private static void extractTemplate(CompoundTag root, Set<String> out) {
        if (root == null)
            return;
        List<List<String>> palettes = new ArrayList<>();
        ListTag palettesTag = root.getList("palettes", 9);
        if (!palettesTag.isEmpty()) {
            for (int i = 0; i < palettesTag.size(); i++) {
                palettes.add(readPaletteNames(palettesTag.getList(i)));
            }
        } else {
            ListTag single = root.getList("palette", 10);
            if (!single.isEmpty())
                palettes.add(readPaletteNames(single));
        }
        if (palettes.isEmpty())
            return;

        ListTag blocks = root.getList("blocks", 10);
        if (blocks.isEmpty())
            return;
        for (int i = 0; i < blocks.size(); i++) {
            CompoundTag blockEntry = blocks.getCompound(i);
            if (!blockEntry.contains("state", 3))
                continue;
            CompoundTag nbt = blockEntry.getCompound("nbt");
            String lootTable = nbt.getString("LootTable");
            if (lootTable == null || lootTable.isEmpty())
                continue;
            int stateIndex = blockEntry.getInt("state");
            if (stateIndex < 0)
                continue;
            for (List<String> names : palettes) {
                if (stateIndex < names.size() && isContainerBlock(names.get(stateIndex))) {
                    out.add(normalizeLootTableId(lootTable));
                    break;
                }
            }
        }
    }

    private static void extractWorldgenJson(JsonElement element, Set<String> out) {
        if (element == null)
            return;
        if (element.isJsonObject()) {
            JsonObject obj = element.getAsJsonObject();
            if (obj.has("block_entity_modifier") && obj.get("block_entity_modifier").isJsonObject()) {
                JsonObject modifier = obj.getAsJsonObject("block_entity_modifier");
                String type = getString(modifier, "type");
                if (type != null && (type.equals("minecraft:append_loot") || type.endsWith(":append_loot"))) {
                    String lootTable = getString(modifier, "loot_table");
                    if (lootTable != null && !lootTable.isEmpty() && hasContainerBlockState(obj)) {
                        out.add(normalizeLootTableId(lootTable));
                    }
                }
            }
            if (obj.has("loot_table_mapping") && obj.get("loot_table_mapping").isJsonObject()) {
                for (Map.Entry<String, JsonElement> mapping : obj.getAsJsonObject("loot_table_mapping").entrySet()) {
                    String key = mapping.getKey();
                    if (key != null && !key.isEmpty())
                        out.add(normalizeLootTableId(key));
                    if (mapping.getValue() != null && mapping.getValue().isJsonPrimitive()) {
                        String value = mapping.getValue().getAsString();
                        if (value != null && !value.isEmpty())
                            out.add(normalizeLootTableId(value));
                    }
                }
            }
            if (obj.has("loot_table")) {
                String lootTable = getString(obj, "loot_table");
                if (lootTable != null && !lootTable.isEmpty() && hasContainerBlockState(obj)) {
                    out.add(normalizeLootTableId(lootTable));
                }
            }
            for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
                extractWorldgenJson(entry.getValue(), out);
            }
        } else if (element.isJsonArray()) {
            JsonArray array = element.getAsJsonArray();
            for (JsonElement child : array) {
                extractWorldgenJson(child, out);
            }
        }
    }

    private static boolean hasContainerBlockState(JsonObject obj) {
        for (String field : new String[] { "output_state", "loot_container", "block", "state" }) {
            if (obj.has(field)) {
                String name = findBlockStateName(obj.get(field));
                if (name != null && isContainerBlock(name))
                    return true;
            }
        }
        String directName = getString(obj, "Name");
        return directName != null && isContainerBlock(directName);
    }

    private static String findBlockStateName(JsonElement element) {
        if (element == null)
            return null;
        if (element.isJsonObject()) {
            JsonObject obj = element.getAsJsonObject();
            if (obj.has("Name") && obj.get("Name").isJsonPrimitive())
                return obj.get("Name").getAsString();
            for (String field : new String[] { "state", "block", "loot_container", "output_state" }) {
                if (obj.has(field)) {
                    String name = findBlockStateName(obj.get(field));
                    if (name != null)
                        return name;
                }
            }
        } else if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                String name = findBlockStateName(child);
                if (name != null)
                    return name;
            }
        }
        return null;
    }

    private static String getString(JsonObject obj, String key) {
        if (obj == null || !obj.has(key))
            return null;
        JsonElement value = obj.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : null;
    }

    private static List<String> readPaletteNames(ListTag paletteTag) {
        List<String> names = new ArrayList<>(paletteTag.size());
        for (int i = 0; i < paletteTag.size(); i++) {
            CompoundTag entry = paletteTag.getCompound(i);
            names.add(entry.getString("Name"));
        }
        return names;
    }

    private static String normalizeLootTableId(String raw) {
        if (raw == null)
            return "";
        String trimmed = raw.trim();
        if (trimmed.isEmpty())
            return "";
        return trimmed.indexOf(':') < 0 ? "minecraft:" + trimmed : trimmed;
    }

    private static boolean isContainerBlock(String blockId) {
        if (blockId == null || blockId.isEmpty())
            return false;
        return CONTAINER_BLOCK_CACHE.computeIfAbsent(blockId, StructureLootScanner::resolveContainerBlock);
    }

    private static boolean resolveContainerBlock(String blockId) {
        try {
            ResourceLocation rl = ResourceLocation.tryParse(blockId);
            if (rl == null)
                return false;
            String path = rl.getPath();
            for (String keyword : CONTAINER_KEYWORDS) {
                if (path.contains(keyword))
                    return true;
            }
            var block = BuiltInRegistries.BLOCK.get(rl);
            if (block == null)
                return false;
            BlockState state = block.defaultBlockState();
            for (BlockEntityType<?> type : getBlockEntityTypes()) {
                try {
                    if (type.isValid(state)) {
                        var be = type.create(BlockPos.ZERO, state);
                        if (be instanceof RandomizableContainerBlockEntity
                                && !(be instanceof DispenserBlockEntity)
                                && !(be instanceof HopperBlockEntity)) {
                            return true;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static List<BlockEntityType<?>> getBlockEntityTypes() {
        List<BlockEntityType<?>> types = blockEntityTypes;
        if (types != null)
            return types;
        synchronized (StructureLootScanner.class) {
            types = blockEntityTypes;
            if (types != null)
                return types;
            List<BlockEntityType<?>> collected = new ArrayList<>();
            try {
                for (BlockEntityType<?> type : BuiltInRegistries.BLOCK_ENTITY_TYPE) {
                    if (type != null)
                        collected.add(type);
                }
            } catch (Throwable ignored) {
            }
            blockEntityTypes = collected;
            return collected;
        }
    }
}

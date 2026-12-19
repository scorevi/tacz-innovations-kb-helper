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

import java.io.InputStream;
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

public final class StructureLootScanner {
    private static final String[] CONTAINER_KEYWORDS = {"chest", "barrel", "crate", "shulker", "stash", "supply"};
    private static final ConcurrentHashMap<String, Boolean> CONTAINER_BLOCK_CACHE = new ConcurrentHashMap<>();
    private static volatile List<BlockEntityType<?>> blockEntityTypes;

    private StructureLootScanner() {
    }

    public static List<String> scan(ResourceManager resourceManager) {
        if (resourceManager == null) return null;
        Map<ResourceLocation, Resource> resources;
        try {
            resources = resourceManager.listResources("structure", rl -> rl.getPath().endsWith(".nbt"));
        } catch (Throwable t) {
            return null;
        }
        if (resources.isEmpty()) return Collections.emptyList();

        Set<String> tables = ConcurrentHashMap.newKeySet();
        AtomicInteger failed = new AtomicInteger();
        int threads = Math.max(2, Math.min(12, Runtime.getRuntime().availableProcessors()));
        ExecutorService pool = Executors.newFixedThreadPool(threads, r -> {
            Thread thread = new Thread(r, "tacz-wildcard-structure-scan");
            thread.setDaemon(true);
            return thread;
        });
        try {
            for (Resource resource : resources.values()) {
                pool.execute(() -> {
                    try (InputStream in = resource.open()) {
                        CompoundTag root = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
                        extract(root, tables);
                    } catch (Throwable t) {
                        failed.incrementAndGet();
                    }
                });
            }
            pool.shutdown();
            pool.awaitTermination(5, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            pool.shutdownNow();
        }

        List<String> result = new ArrayList<>(tables);
        Collections.sort(result);
        return result;
    }

    private static void extract(CompoundTag root, Set<String> out) {
        if (root == null) return;
        List<List<String>> palettes = new ArrayList<>();
        ListTag palettesTag = root.getList("palettes", 9);
        if (!palettesTag.isEmpty()) {
            for (int i = 0; i < palettesTag.size(); i++) {
                palettes.add(readPaletteNames(palettesTag.getList(i)));
            }
        } else {
            ListTag single = root.getList("palette", 10);
            if (!single.isEmpty()) palettes.add(readPaletteNames(single));
        }
        if (palettes.isEmpty()) return;

        ListTag blocks = root.getList("blocks", 10);
        if (blocks.isEmpty()) return;
        for (int i = 0; i < blocks.size(); i++) {
            CompoundTag blockEntry = blocks.getCompound(i);
            if (!blockEntry.contains("state", 3)) continue;
            CompoundTag nbt = blockEntry.getCompound("nbt");
            String lootTable = nbt.getString("LootTable");
            if (lootTable == null || lootTable.isEmpty()) continue;
            int stateIndex = blockEntry.getInt("state");
            if (stateIndex < 0) continue;
            for (List<String> names : palettes) {
                if (stateIndex < names.size() && isContainerBlock(names.get(stateIndex))) {
                    out.add(normalizeLootTableId(lootTable));
                    break;
                }
            }
        }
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
        if (raw == null) return "";
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return "";
        return trimmed.indexOf(':') < 0 ? "minecraft:" + trimmed : trimmed;
    }

    private static boolean isContainerBlock(String blockId) {
        if (blockId == null || blockId.isEmpty()) return false;
        return CONTAINER_BLOCK_CACHE.computeIfAbsent(blockId, StructureLootScanner::resolveContainerBlock);
    }

    private static boolean resolveContainerBlock(String blockId) {
        try {
            ResourceLocation rl = ResourceLocation.tryParse(blockId);
            if (rl == null) return false;
            String path = rl.getPath();
            for (String keyword : CONTAINER_KEYWORDS) {
                if (path.contains(keyword)) return true;
            }
            var block = BuiltInRegistries.BLOCK.get(rl);
            if (block == null) return false;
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
        if (types != null) return types;
        synchronized (StructureLootScanner.class) {
            types = blockEntityTypes;
            if (types != null) return types;
            List<BlockEntityType<?>> collected = new ArrayList<>();
            try {
                for (BlockEntityType<?> type : BuiltInRegistries.BLOCK_ENTITY_TYPE) {
                    if (type != null) collected.add(type);
                }
            } catch (Throwable ignored) {
            }
            blockEntityTypes = collected;
            return collected;
        }
    }
}

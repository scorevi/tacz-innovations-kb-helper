package net.scorevi.tacz_innovations_kbhelper.wildcard;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

public final class WildcardContainerInjector {
    private static final Logger LOGGER = LoggerFactory.getLogger("tacz_innovations_kbhelper");
    private static final ResourceLocation ADDON_TABLE_ID = ResourceLocation.fromNamespaceAndPath("tacz_wildcard", "chests/addon_guns");
    private static final ResourceKey<LootTable> ADDON_TABLE_KEY = ResourceKey.create(Registries.LOOT_TABLE, ADDON_TABLE_ID);
    private static final String[] CONTAINER_KEYWORDS = {"chest", "barrel", "crate", "shulker", "stash", "supply"};
    private static volatile double dropChance = 0.10d;
    private static long lastErrorLog = 0L;
    private static final Map<LootTable, ResourceLocation> TABLE_IDS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Set<String> TOUCHED_TABLES = ConcurrentHashMap.newKeySet();
    private static volatile Set<String> STATIC_COVERED_TABLES = Collections.emptySet();
    private static final AtomicLong CONTAINER_FILLS = new AtomicLong();
    private static final AtomicLong INJECTIONS = new AtomicLong();
    private static volatile String runtimeAddonTableJson = null;
    private static volatile LootTable runtimeAddonTable = null;
    private static volatile String runtimeAddonTableError = null;
    private static final java.util.concurrent.atomic.AtomicBoolean wildcardRebuildRequested =
            new java.util.concurrent.atomic.AtomicBoolean(false);

    private WildcardContainerInjector() {
    }

    public static void requestWildcardRebuild() {
        wildcardRebuildRequested.set(true);
    }

    public static boolean consumeWildcardRebuildRequest() {
        try {
            return wildcardRebuildRequested.getAndSet(false);
        } catch (Throwable t) {
            return false;
        }
    }

    public static void rememberLootTableKey(LootTable table, ResourceKey<LootTable> key) {
        try {
            if (table != null && key != null) TABLE_IDS.put(table, key.location());
        } catch (Throwable ignored) {
        }
    }

    public static int getTouchedTableCount() {
        return TOUCHED_TABLES.size();
    }

    public static List<String> getTouchedTables() {
        List<String> out = new ArrayList<>(TOUCHED_TABLES);
        Collections.sort(out);
        return out;
    }

    public static long getContainerFillCount() {
        return CONTAINER_FILLS.get();
    }

    public static long getInjectionCount() {
        return INJECTIONS.get();
    }

    public static boolean isAvailable() {
        return true;
    }

    public static void configure(double chance) {
        if (Double.isFinite(chance)) {
            dropChance = Math.max(0.0d, Math.min(1.0d, chance));
        }
    }

    public static void setCoveredTables(java.util.Collection<String> tableIds) {
        Set<String> next = ConcurrentHashMap.newKeySet();
        if (tableIds != null) {
            for (String id : tableIds) {
                if (id != null && !id.isEmpty()) next.add(id);
            }
        }
        STATIC_COVERED_TABLES = next;
    }

    // KubeJS pushes the freshly generated addon_guns loot table JSON here after a runtime refresh.
    // The override is consumed live by both the static global loot modifier (via the
    // ReloadableServerRegistries Holder mixin) and the dynamic container injector, so a stale
    // on-disk datapack no longer needs a /reload or a relaunch.
    public static void setRuntimeAddonTableJson(String json) {
        try {
            runtimeAddonTableJson = (json == null || json.isEmpty()) ? null : json;
            runtimeAddonTable = null;
            runtimeAddonTableError = null;
            if (runtimeAddonTableJson != null) {
                startPrewarmThread();
            }
        } catch (Throwable t) {
            runtimeAddonTableJson = null;
            runtimeAddonTable = null;
        }
    }

    private static void startPrewarmThread() {
        try {
            Thread thread = new Thread(WildcardContainerInjector::getRuntimeAddonTable,
                    "tacz-kbhelper-loot-prewarm");
            thread.setDaemon(true);
            thread.start();
        } catch (Throwable ignored) {
        }
    }

    public static void clearRuntimeAddonTable() {
        setRuntimeAddonTableJson(null);
    }

    public static void resetServerState() {
        setRuntimeAddonTableJson(null);
        STATIC_COVERED_TABLES = Collections.emptySet();
        TOUCHED_TABLES.clear();
        CONTAINER_FILLS.set(0L);
        INJECTIONS.set(0L);
        wildcardRebuildRequested.set(false);
        dropChance = 0.10d;
        lastErrorLog = 0L;
    }

    public static boolean hasRuntimeAddonTable() {
        return runtimeAddonTableJson != null;
    }

    public static LootTable getRuntimeOverrideFor(ResourceKey<LootTable> key) {
        if (key == null || !ADDON_TABLE_ID.equals(key.location())) return null;
        return getRuntimeAddonTable();
    }

    public static LootTable getRuntimeAddonTable() {
        if (runtimeAddonTableJson == null) return null;
        LootTable cached = runtimeAddonTable;
        if (cached != null) return cached;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return null;
        try {
            synchronized (WildcardContainerInjector.class) {
                if (runtimeAddonTable != null) return runtimeAddonTable;
                String json = runtimeAddonTableJson;
                if (json == null) return null;
                JsonElement element = JsonParser.parseString(json);
                RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, server.registryAccess());
                DataResult<LootTable> result = LootTable.DIRECT_CODEC.parse(ops, element);
                Optional<LootTable> parsed = result.result();
                if (parsed.isPresent()) {
                    if (runtimeAddonTableJson != json) {
                        return null;
                    }
                    LootTable table = parsed.get();
                    try {
                        table.setLootTableId(ADDON_TABLE_ID);
                    } catch (Throwable ignored) {
                    }
                    runtimeAddonTable = table;
                    runtimeAddonTableError = null;
                    LOGGER.info("[tacz_wildcard] Runtime addon_guns loot table override active ({} chars).", json.length());
                    return table;
                }
                String error = result.error().map(Object::toString).orElse("unknown decode error");
                if (!error.equals(runtimeAddonTableError)) {
                    runtimeAddonTableError = error;
                    LOGGER.warn("[tacz_wildcard] Could not parse runtime addon_guns loot table ({}); using the loaded table instead.", error);
                }
                return null;
            }
        } catch (Throwable t) {
            String error = t.toString();
            if (!error.equals(runtimeAddonTableError)) {
                runtimeAddonTableError = error;
                LOGGER.warn("[tacz_wildcard] Runtime addon_guns loot table override failed ({}); using the loaded table instead.", error);
            }
            return null;
        }
    }

    public static void inject(LootTable sourceTable, Container container, LootParams params) {
        ServerLevel fallbackLevel = params != null ? params.getLevel() : null;
        long fallbackSeed = fallbackLevel != null
                ? fallbackLevel.getRandom().nextLong()
                : ThreadLocalRandom.current().nextLong();
        inject(sourceTable, container, params, fallbackSeed);
    }

    public static void inject(LootTable sourceTable, Container container, LootParams params, long fillSeed) {
        try {
            if (container == null || params == null) return;
            if (!(container instanceof BlockEntity blockEntity)) return;
            if (!isContainerBlockEntity(blockEntity)) return;

            CONTAINER_FILLS.incrementAndGet();
            ResourceLocation tableId = null;
            try {
                tableId = sourceTable != null ? TABLE_IDS.get(sourceTable) : null;
                if (tableId != null) {
                    String idText = tableId.toString();
                    TOUCHED_TABLES.add(idText);
                    if (ADDON_TABLE_ID.equals(tableId)) return;
                    if (STATIC_COVERED_TABLES.contains(idText)) return;
                }
            } catch (Throwable ignored) {
            }

            double chance = dropChance;
            if (chance <= 0.0d) return;
            if (chance < 1.0d && ThreadLocalRandom.current().nextDouble() >= chance) return;

            ServerLevel level = params.getLevel();
            if (level == null) return;
            LootTable table = getRuntimeAddonTable();
            if (table == null) table = level.getServer().reloadableRegistries().getLootTable(ADDON_TABLE_KEY);
            if (table == null) return;
            if (sourceTable == table) return;

            List<ItemStack> generated = table.getRandomItems(params, fillSeed);
            if (generated == null || generated.isEmpty()) return;
            INJECTIONS.incrementAndGet();

            boolean anyPlaced = false;
            for (ItemStack stack : generated) {
                if (stack == null || stack.isEmpty()) continue;
                boolean placed = false;
                int size = container.getContainerSize();
                for (int i = 0; i < size; i++) {
                    ItemStack existing = container.getItem(i);
                    if (existing == null || existing.isEmpty()) {
                        container.setItem(i, stack.copy());
                        placed = true;
                        anyPlaced = true;
                        break;
                    }
                }
                if (!placed) {
                    Vec3 origin = params.getOptionalParameter(LootContextParams.ORIGIN);
                    if (origin != null) {
                        Containers.dropItemStack(level, origin.x, origin.y, origin.z, stack.copy());
                    }
                }
            }
            if (anyPlaced) {
                container.setChanged();
            }
        } catch (Throwable t) {
            long now = System.currentTimeMillis();
            if (now - lastErrorLog > 60000L) {
                lastErrorLog = now;
                LOGGER.warn("[tacz_wildcard] Dynamic container wildcard injection failed: {}", t.toString());
            }
        }
    }

    private static boolean isContainerBlockEntity(BlockEntity blockEntity) {
        if (blockEntity instanceof DispenserBlockEntity || blockEntity instanceof HopperBlockEntity) return false;
        if (blockEntity instanceof RandomizableContainerBlockEntity) return true;
        try {
            String path = BuiltInRegistries.BLOCK.getKey(blockEntity.getBlockState().getBlock()).getPath();
            for (String keyword : CONTAINER_KEYWORDS) {
                if (path.contains(keyword)) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }
}

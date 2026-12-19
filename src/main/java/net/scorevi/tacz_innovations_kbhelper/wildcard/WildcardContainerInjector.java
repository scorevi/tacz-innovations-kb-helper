package net.scorevi.tacz_innovations_kbhelper.wildcard;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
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
    private static final Set<String> STATIC_COVERED_TABLES = ConcurrentHashMap.newKeySet();
    private static final AtomicLong CONTAINER_FILLS = new AtomicLong();
    private static final AtomicLong INJECTIONS = new AtomicLong();

    private WildcardContainerInjector() {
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
        STATIC_COVERED_TABLES.clear();
        if (tableIds == null) return;
        for (String id : tableIds) {
            if (id != null && !id.isEmpty()) STATIC_COVERED_TABLES.add(id);
        }
    }

    public static void inject(LootTable sourceTable, Container container, LootParams params) {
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
                    if (STATIC_COVERED_TABLES.contains(idText)) return;
                }
            } catch (Throwable ignored) {
            }

            double chance = dropChance;
            if (chance <= 0.0d) return;
            if (chance < 1.0d && ThreadLocalRandom.current().nextDouble() >= chance) return;

            ServerLevel level = params.getLevel();
            if (level == null) return;
            LootTable table = level.getServer().reloadableRegistries().getLootTable(ADDON_TABLE_KEY);
            if (table == null) return;

            List<ItemStack> generated = table.getRandomItems(params, level.getRandom().nextLong());
            if (generated == null || generated.isEmpty()) return;
            INJECTIONS.incrementAndGet();

            for (ItemStack stack : generated) {
                if (stack == null || stack.isEmpty()) continue;
                boolean placed = false;
                int size = container.getContainerSize();
                for (int i = 0; i < size; i++) {
                    ItemStack existing = container.getItem(i);
                    if (existing == null || existing.isEmpty()) {
                        container.setItem(i, stack.copy());
                        placed = true;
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
            container.setChanged();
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

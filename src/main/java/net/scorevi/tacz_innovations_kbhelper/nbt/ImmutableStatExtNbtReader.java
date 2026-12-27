package net.scorevi.tacz_innovations_kbhelper.nbt;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.scorevi.tacz_innovations_kbhelper.core.ImmutableStatExt;
import net.scorevi.tacz_innovations_kbhelper.core.ImmutableStatExtParser;

public final class ImmutableStatExtNbtReader {

    private static final String KITBASH_KEY = "Kitbash";
    private static final String EXT_KEY = "Ext";
    private static final String VERSION_KEY = "Version";
    private static final String RELOAD_TIME_SCALE_KEY = "ReloadTimeScale";
    private static final String BOLT_TIME_SCALE_KEY = "BoltTimeScale";
    private static final String SPRINT_TIME_SCALE_KEY = "SprintTimeScale";
    private static final String DRAW_TIME_SCALE_KEY = "DrawTimeScale";

    private static final class Cache {
        private CustomData customData;
        private ImmutableStatExt ext = ImmutableStatExt.NONE;
        private boolean valid;
    }

    private static final ThreadLocal<Cache> CACHE = ThreadLocal.withInitial(Cache::new);

    private ImmutableStatExtNbtReader() {
    }

    public static ImmutableStatExt read(ItemStack stack) {
        if (stack == null) {
            return ImmutableStatExt.NONE;
        }
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null || customData.isEmpty()) {
            return ImmutableStatExt.NONE;
        }
        // Timing getters run on every reload/bolt/sprint/draw calculation; reuse the parsed
        // result while the stack's immutable custom-data component instance is unchanged.
        Cache cache = CACHE.get();
        if (cache.valid && cache.customData == customData) {
            return cache.ext;
        }
        CompoundTag root = customData.copyTag();
        ImmutableStatExt result = parseRoot(root);
        cache.customData = customData;
        cache.ext = result;
        cache.valid = true;
        return result;
    }

    private static ImmutableStatExt parseRoot(CompoundTag root) {
        if (root == null || root.isEmpty()) {
            return ImmutableStatExt.NONE;
        }
        Tag kitbashTag = root.get(KITBASH_KEY);
        if (!(kitbashTag instanceof CompoundTag kitbash)) {
            return ImmutableStatExt.NONE;
        }
        Tag extTag = kitbash.get(EXT_KEY);
        if (!(extTag instanceof CompoundTag ext)) {
            return ImmutableStatExt.NONE;
        }
        Integer version = readInteger(ext, VERSION_KEY);
        Double reloadTimeScale = readFiniteDouble(ext, RELOAD_TIME_SCALE_KEY);
        Double boltTimeScale = readFiniteDouble(ext, BOLT_TIME_SCALE_KEY);
        Double sprintTimeScale = readFiniteDouble(ext, SPRINT_TIME_SCALE_KEY);
        Double drawTimeScale = readFiniteDouble(ext, DRAW_TIME_SCALE_KEY);
        return ImmutableStatExtParser.parse(version, reloadTimeScale, boltTimeScale,
                sprintTimeScale, drawTimeScale);
    }

    private static Integer readInteger(CompoundTag compound, String key) {
        Tag tag = compound.get(key);
        if (!(tag instanceof NumericTag numericTag)) {
            return null;
        }
        byte id = tag.getId();
        if (id == Tag.TAG_BYTE || id == Tag.TAG_SHORT || id == Tag.TAG_INT) {
            return numericTag.getAsInt();
        }
        if (id == Tag.TAG_LONG) {
            long value = numericTag.getAsLong();
            if (value > Integer.MAX_VALUE) {
                return Integer.MAX_VALUE;
            }
            if (value < Integer.MIN_VALUE) {
                return Integer.MIN_VALUE;
            }
            return (int) value;
        }
        return null;
    }

    private static Double readFiniteDouble(CompoundTag compound, String key) {
        Tag tag = compound.get(key);
        if (!(tag instanceof NumericTag numericTag)) {
            return null;
        }
        byte id = tag.getId();
        if (id != Tag.TAG_FLOAT && id != Tag.TAG_DOUBLE) {
            return null;
        }
        double value = numericTag.getAsDouble();
        if (!Double.isFinite(value)) {
            return null;
        }
        return value;
    }
}

package net.scorevi.tacz_innovations_kbhelper.nbt;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.scorevi.tacz_innovations_kbhelper.core.MagazineCapacityExt;
import net.scorevi.tacz_innovations_kbhelper.core.MagazineCapacityExtParser;

public final class MagazineCapacityExtNbtReader {

    private static final String KITBASH_KEY = "Kitbash";
    private static final String EXT_KEY = "Ext";
    private static final String VERSION_KEY = "Version";
    private static final String MAGAZINE_CAPACITY_PERCENT_KEY = "MagazineCapacityPercent";
    private static final String MAGAZINE_CAPACITY_TIER_KEY = "MagazineCapacityTier";

    private MagazineCapacityExtNbtReader() {
    }

    public static MagazineCapacityExt read(CompoundTag attachmentCustom, double maxPercentCap) {
        if (attachmentCustom == null || attachmentCustom.isEmpty()) {
            return MagazineCapacityExt.NONE;
        }
        Tag kitbashTag = attachmentCustom.get(KITBASH_KEY);
        if (!(kitbashTag instanceof CompoundTag kitbash)) {
            return MagazineCapacityExt.NONE;
        }
        Tag extTag = kitbash.get(EXT_KEY);
        if (!(extTag instanceof CompoundTag ext)) {
            return MagazineCapacityExt.NONE;
        }
        Integer version = readInteger(ext, VERSION_KEY);
        Double capacityPercent = readFiniteDouble(ext, MAGAZINE_CAPACITY_PERCENT_KEY);
        Integer capacityTier = readInteger(ext, MAGAZINE_CAPACITY_TIER_KEY);
        return MagazineCapacityExtParser.parse(version, capacityPercent, capacityTier, maxPercentCap);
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

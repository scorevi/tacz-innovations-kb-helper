package net.scorevi.tacz_innovations_kbhelper.nbt;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.scorevi.tacz_innovations_kbhelper.core.KitbashExt;
import net.scorevi.tacz_innovations_kbhelper.core.KitbashExtParser;

public final class KitbashExtNbtReader {

    private static final String KITBASH_KEY = "Kitbash";
    private static final String EXT_KEY = "Ext";
    private static final String VERSION_KEY = "Version";
    private static final String AMMO_CAPACITY_BONUS_KEY = "AmmoCapacityBonus";

    private KitbashExtNbtReader() {
    }

    public static KitbashExt read(ItemStack stack, int maxBonusCap) {
        if (stack == null) {
            return KitbashExt.NONE;
        }
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null || customData.isEmpty()) {
            return KitbashExt.NONE;
        }
        CompoundTag root = customData.copyTag();
        if (root == null || root.isEmpty()) {
            return KitbashExt.NONE;
        }
        Tag kitbashTag = root.get(KITBASH_KEY);
        if (!(kitbashTag instanceof CompoundTag kitbash)) {
            return KitbashExt.NONE;
        }
        Tag extTag = kitbash.get(EXT_KEY);
        if (!(extTag instanceof CompoundTag ext)) {
            return KitbashExt.NONE;
        }
        Integer version = readInteger(ext, VERSION_KEY);
        Integer ammoCapacityBonus = readInteger(ext, AMMO_CAPACITY_BONUS_KEY);
        return KitbashExtParser.parse(version, ammoCapacityBonus, maxBonusCap);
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
}

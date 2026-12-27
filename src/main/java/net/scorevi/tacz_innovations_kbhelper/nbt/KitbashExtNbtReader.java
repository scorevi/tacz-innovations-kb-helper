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

    private static final class Cache {
        private CustomData customData;
        private int maxBonusCap;
        private KitbashExt ext = KitbashExt.NONE;
        private boolean valid;
    }

    private static final ThreadLocal<Cache> CACHE = ThreadLocal.withInitial(Cache::new);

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
        // Ammo-count queries happen frequently (HUD/reload/scanning); reuse the clamped parse
        // while the stack's immutable custom-data component and cap are unchanged.
        Cache cache = CACHE.get();
        if (cache.valid && cache.customData == customData && cache.maxBonusCap == maxBonusCap) {
            return cache.ext;
        }
        CompoundTag root = customData.copyTag();
        KitbashExt result = parseRoot(root, maxBonusCap);
        cache.customData = customData;
        cache.maxBonusCap = maxBonusCap;
        cache.ext = result;
        cache.valid = true;
        return result;
    }

    private static KitbashExt parseRoot(CompoundTag root, int maxBonusCap) {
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

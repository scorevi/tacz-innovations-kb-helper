package net.scorevi.tacz_innovations_kbhelper.nbt;

import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.scorevi.tacz_innovations_kbhelper.core.MagazineCapacityExt;

/**
 * Read-through cache for the mounted EXTENDED_MAG custom data used by the
 * AttachmentDataUtils mixin. Kept outside the mixin package because Mixin
 * forbids direct references to classes in a configured mixin package.
 */
public final class MagazineCapacityExtCache {

    private static final class Entry {
        private CustomData customData;
        private double maxPercent;
        private MagazineCapacityExt ext = MagazineCapacityExt.NONE;
        private boolean valid;
    }

    private static final ThreadLocal<Entry> CACHE = ThreadLocal.withInitial(Entry::new);

    private MagazineCapacityExtCache() {
    }

    public static MagazineCapacityExt read(ItemStack gunStack, IGun iGun, double maxPercent) {
        CustomData customData = gunStack.get(DataComponents.CUSTOM_DATA);
        Entry cache = CACHE.get();
        if (customData != null && cache.valid && cache.customData == customData
                && Double.compare(cache.maxPercent, maxPercent) == 0) {
            return cache.ext;
        }
        CompoundTag attachmentCustom = iGun.getAttachmentTag(gunStack, AttachmentType.EXTENDED_MAG);
        MagazineCapacityExt ext = MagazineCapacityExtNbtReader.read(attachmentCustom, maxPercent);
        if (customData != null) {
            cache.customData = customData;
            cache.maxPercent = maxPercent;
            cache.ext = ext;
            cache.valid = true;
        }
        return ext;
    }
}

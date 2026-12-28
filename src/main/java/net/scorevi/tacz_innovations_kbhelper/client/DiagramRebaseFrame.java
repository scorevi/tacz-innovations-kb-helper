package net.scorevi.tacz_innovations_kbhelper.client;

import com.tacz.guns.resource.modifier.AttachmentCacheProperty;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import net.minecraft.world.item.ItemStack;

/**
 * Per-frame cache for the addon-free property cache used by the refit diagram rebase.
 */
public final class DiagramRebaseFrame {

    private static ItemStack stack;
    private static GunData gunData;
    private static AttachmentCacheProperty cleanCache;

    private DiagramRebaseFrame() {
    }

    public static void reset() {
        stack = null;
        gunData = null;
        cleanCache = null;
    }

    public static AttachmentCacheProperty cleanCache(ItemStack itemStack, GunData data) {
        if (stack == itemStack && gunData == data && cleanCache != null) {
            return cleanCache;
        }
        AttachmentCacheProperty clean = new AttachmentCacheProperty();
        clean.eval(itemStack, data);
        stack = itemStack;
        gunData = data;
        cleanCache = clean;
        return clean;
    }
}

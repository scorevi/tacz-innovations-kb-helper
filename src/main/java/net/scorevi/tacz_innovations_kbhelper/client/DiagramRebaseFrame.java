package net.scorevi.tacz_innovations_kbhelper.client;

import com.tacz.guns.resource.modifier.AttachmentCacheProperty;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.scorevi.tacz_innovations_kbhelper.nbt.KitbashTagReader;

/**
 * Per-frame cache for the addon-free property cache used by the refit diagram rebase.
 * All values are derived from the current stack and are discarded when the draw call ends.
 */
public final class DiagramRebaseFrame {

    private static ItemStack stack;
    private static GunData gunData;
    private static CustomData customData;
    private static AttachmentCacheProperty cleanCache;
    private static boolean cleanFailed;

    private static ItemStack contextStack;
    private static CustomData contextCustomData;
    private static Boolean kitbashContext;

    private DiagramRebaseFrame() {
    }

    public static void reset() {
        stack = null;
        gunData = null;
        customData = null;
        cleanCache = null;
        cleanFailed = false;
        contextStack = null;
        contextCustomData = null;
        kitbashContext = null;
    }

    public static boolean hasKitbashContext(ItemStack itemStack) {
        if (itemStack == null) {
            return false;
        }
        CustomData currentCustomData = itemStack.get(DataComponents.CUSTOM_DATA);
        if (kitbashContext != null && contextStack == itemStack && contextCustomData == currentCustomData) {
            return kitbashContext;
        }
        boolean result = KitbashTagReader.hasKitbashContext(itemStack);
        contextStack = itemStack;
        contextCustomData = currentCustomData;
        kitbashContext = result;
        return result;
    }

    public static AttachmentCacheProperty cleanCache(ItemStack itemStack, GunData data) {
        if (itemStack == null || data == null || cleanFailed) {
            return null;
        }
        CustomData currentCustomData = itemStack.get(DataComponents.CUSTOM_DATA);
        if (cleanCache != null
                && stack == itemStack
                && gunData == data
                && customData == currentCustomData) {
            return cleanCache;
        }
        try {
            AttachmentCacheProperty clean = new AttachmentCacheProperty();
            clean.eval(itemStack, data);
            stack = itemStack;
            gunData = data;
            customData = currentCustomData;
            cleanCache = clean;
            cleanFailed = false;
            return clean;
        } catch (Throwable t) {
            cleanFailed = true;
            return null;
        }
    }
}

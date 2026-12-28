package net.scorevi.tacz_innovations_kbhelper.nbt;

import com.mojang.logging.LogUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.scorevi.tacz_innovations_kbhelper.core.GltSlotBorderClassifier;
import net.scorevi.tacz_innovations_kbhelper.core.GltSlotBorderTier;
import org.slf4j.Logger;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Read-only reader that maps a tiered loot item (UF/PF gun or AUF/APF attachment) to its border tier.
 *
 * <p>Reads the custom-data tag through its read-only view and never mutates the stack or tag. All
 * tag shapes and the tier schema version are validated before they are trusted so malformed or
 * unknown-version custom data falls back to {@link GltSlotBorderTier#NONE}.</p>
 */
public final class GltSlotBorderNbtReader {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final AtomicBoolean READ_FAILURE_WARNED = new AtomicBoolean();

    private static final String KITBASH_KEY = "Kitbash";
    private static final String UF_KEY = "UF";
    private static final String PF_KEY = "PF";
    private static final String ATTACHMENT_UF_KEY = "AUF";
    private static final String ATTACHMENT_PF_KEY = "APF";
    private static final String VERSION_KEY = "Version";

    private GltSlotBorderNbtReader() {
    }

    @SuppressWarnings("deprecation")
    public static GltSlotBorderTier read(ItemStack stack) {
        try {
            if (stack == null || stack.isEmpty()) {
                return GltSlotBorderTier.NONE;
            }
            CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
            if (customData == null || customData.isEmpty()) {
                return GltSlotBorderTier.NONE;
            }
            if (!customData.contains(UF_KEY) && !customData.contains(PF_KEY) && !customData.contains(KITBASH_KEY)) {
                return GltSlotBorderTier.NONE;
            }
            CompoundTag root = customData.getUnsafe();
            return resolveRoot(root);
        } catch (Throwable error) {
            warnReadFailureOnce(error);
        }
        return GltSlotBorderTier.NONE;
    }

    public static GltSlotBorderTier resolveRoot(CompoundTag root) {
        try {
            if (root == null || root.isEmpty()) {
                return GltSlotBorderTier.NONE;
            }
            Tag kitbashTag = root.get(KITBASH_KEY);
            CompoundTag kitbash = kitbashTag instanceof CompoundTag compound ? compound : null;
            return GltSlotBorderClassifier.classify(
                    hasSupportedTier(root, PF_KEY),
                    hasSupportedTier(root, UF_KEY),
                    kitbash != null && hasSupportedTier(kitbash, ATTACHMENT_PF_KEY),
                    kitbash != null && hasSupportedTier(kitbash, ATTACHMENT_UF_KEY));
        } catch (Throwable error) {
            warnReadFailureOnce(error);
        }
        return GltSlotBorderTier.NONE;
    }

    private static boolean hasSupportedTier(CompoundTag parent, String tierKey) {
        Tag tierTag = parent.get(tierKey);
        if (!(tierTag instanceof CompoundTag tierCompound)) {
            return false;
        }
        Tag versionTag = tierCompound.get(VERSION_KEY);
        if (!(versionTag instanceof NumericTag numericTag)) {
            return false;
        }
        byte id = versionTag.getId();
        boolean integerTagType = id == Tag.TAG_BYTE
                || id == Tag.TAG_SHORT
                || id == Tag.TAG_INT
                || id == Tag.TAG_LONG;
        return GltSlotBorderClassifier.isSupportedVersionTag(integerTagType, numericTag.getAsLong());
    }

    private static void warnReadFailureOnce(Throwable error) {
        if (READ_FAILURE_WARNED.compareAndSet(false, true)) {
            LOGGER.warn("KB Helper slot border tier reader failed; affected slots may not show borders.", error);
        }
    }
}

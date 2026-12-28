package net.scorevi.tacz_innovations_kbhelper.nbt;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.scorevi.tacz_innovations_kbhelper.core.GltSlotBorderTier;

/**
 * Read-only reader that maps a tiered loot item (UF/PF gun or AUF/APF attachment) to its border tier.
 *
 * <p>Uses a copied custom-data tag and never mutates the stack. All tag shapes are validated before
 * they are trusted so malformed custom data silently falls back to {@link GltSlotBorderTier#NONE}.</p>
 */
public final class GltSlotBorderNbtReader {

    private static final String KITBASH_KEY = "Kitbash";
    private static final String UF_KEY = "UF";
    private static final String PF_KEY = "PF";
    private static final String ATTACHMENT_UF_KEY = "AUF";
    private static final String ATTACHMENT_PF_KEY = "APF";
    private static final String VERSION_KEY = "Version";

    private GltSlotBorderNbtReader() {
    }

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
            CompoundTag root = customData.copyTag();
            return resolveRoot(root);
        } catch (Throwable ignored) {
        }
        return GltSlotBorderTier.NONE;
    }

    public static GltSlotBorderTier resolveRoot(CompoundTag root) {
        try {
            if (root == null || root.isEmpty()) {
                return GltSlotBorderTier.NONE;
            }
            if (hasVersionedTier(root, PF_KEY)) {
                return GltSlotBorderTier.PF_GUN;
            }
            if (hasVersionedTier(root, UF_KEY)) {
                return GltSlotBorderTier.UF_GUN;
            }
            Tag kitbashTag = root.get(KITBASH_KEY);
            if (kitbashTag instanceof CompoundTag kitbash) {
                if (hasVersionedTier(kitbash, ATTACHMENT_PF_KEY)) {
                    return GltSlotBorderTier.PF_ATTACHMENT;
                }
                if (hasVersionedTier(kitbash, ATTACHMENT_UF_KEY)) {
                    return GltSlotBorderTier.UF_ATTACHMENT;
                }
            }
        } catch (Throwable ignored) {
        }
        return GltSlotBorderTier.NONE;
    }

    private static boolean hasVersionedTier(CompoundTag parent, String tierKey) {
        Tag tierTag = parent.get(tierKey);
        if (!(tierTag instanceof CompoundTag tierCompound)) {
            return false;
        }
        Tag versionTag = tierCompound.get(VERSION_KEY);
        if (versionTag == null) {
            return false;
        }
        byte id = versionTag.getId();
        return id == Tag.TAG_BYTE || id == Tag.TAG_SHORT || id == Tag.TAG_INT || id == Tag.TAG_LONG;
    }
}

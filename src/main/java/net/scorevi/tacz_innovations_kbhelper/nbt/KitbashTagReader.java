package net.scorevi.tacz_innovations_kbhelper.nbt;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Detects whether a held gun carries addon stat data that affects its refit property diagram.
 */
public final class KitbashTagReader {

    private static final String KITBASH_KEY = "Kitbash";
    private static final String UF_KEY = "UF";
    private static final String PF_KEY = "PF";
    private static final String COMPOSITE_KEY = "KitbashComposite";
    private static final String FUSION_COUNT_KEY = "FusionCount";
    private static final String COMPONENTS_KEY = "components";
    private static final String CUSTOM_DATA_COMPONENT = "minecraft:custom_data";
    private static final String[] ATTACHMENT_SLOT_KEYS = {
            "AttachmentSCOPE",
            "AttachmentMUZZLE",
            "AttachmentGRIP",
            "AttachmentLASER",
            "AttachmentEXTENDED_MAG",
            "AttachmentSTOCK",
            "AttachmentAMMO_MOD"
    };

    private KitbashTagReader() {
    }

    public static boolean hasKitbashContext(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null || customData.isEmpty()) {
            return false;
        }
        CompoundTag root = customData.copyTag();
        if (root == null || root.isEmpty()) {
            return false;
        }
        if (hasNonEmptyCompound(root, KITBASH_KEY)) {
            return true;
        }
        if (hasNonEmptyCompound(root, UF_KEY) || hasNonEmptyCompound(root, PF_KEY)) {
            return true;
        }
        if (root.contains(COMPOSITE_KEY, Tag.TAG_BYTE) && root.getBoolean(COMPOSITE_KEY)) {
            return true;
        }
        if (root.contains(FUSION_COUNT_KEY, Tag.TAG_INT) && root.getInt(FUSION_COUNT_KEY) > 0) {
            return true;
        }
        for (String slotKey : ATTACHMENT_SLOT_KEYS) {
            if (root.contains(slotKey, Tag.TAG_COMPOUND) && attachmentSlotHasKitbash(root.getCompound(slotKey))) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasNonEmptyCompound(CompoundTag compound, String key) {
        Tag tag = compound.get(key);
        return tag instanceof CompoundTag child && !child.isEmpty();
    }

    private static boolean attachmentSlotHasKitbash(CompoundTag slot) {
        if (slot == null || slot.isEmpty()) {
            return false;
        }
        if (hasNonEmptyCompound(slot, KITBASH_KEY)) {
            return true;
        }
        Tag componentsTag = slot.get(COMPONENTS_KEY);
        if (!(componentsTag instanceof CompoundTag components)) {
            return false;
        }
        Tag customTag = components.get(CUSTOM_DATA_COMPONENT);
        if (!(customTag instanceof CompoundTag custom)) {
            return false;
        }
        return hasNonEmptyCompound(custom, KITBASH_KEY);
    }
}

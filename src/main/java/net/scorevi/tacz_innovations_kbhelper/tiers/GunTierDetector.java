package net.scorevi.tacz_innovations_kbhelper.tiers;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.scorevi.tacz_innovations_kbhelper.config.Config;
import net.scorevi.tacz_innovations_kbhelper.core.GunTierRules;
import net.scorevi.tacz_innovations_kbhelper.core.TierStatMath;

/**
 * Stateless bridge for the UF/PF tiered gun systems.
 *
 * <p>All methods are pure reads/computations: NBT reads use a copied tag, serials are deterministic
 * FNV-1a hashes, and config values come from the reload-safe companion config. No mutable static
 * state, registration path, or cache lives here, so script reloads cannot duplicate or stale it.</p>
 */
public final class GunTierDetector {

    private static final String UF_KEY = "UF";
    private static final String PF_KEY = "PF";
    private static final String VERSION_KEY = "Version";

    private GunTierDetector() {
    }

    public static boolean isUfGun(ItemStack stack) {
        return hasTierCompound(stack, UF_KEY);
    }

    public static boolean isPfGun(ItemStack stack) {
        return hasTierCompound(stack, PF_KEY);
    }

    public static String ufSerial(String gunId, String entryKey, String salt) {
        return applyConfiguredPrefix(
                TierStatMath.ufSerial(gunId, entryKey, salt),
                Config.getUnfusedMarkerPrefix(),
                TierStatMath.UF_PREFIX
        );
    }

    public static String pfSerial(String gunId, String entryKey, String salt) {
        return applyConfiguredPrefix(
                TierStatMath.pfSerial(gunId, entryKey, salt),
                Config.getPrefusedMarkerPrefix(),
                TierStatMath.PF_PREFIX
        );
    }

    private static String applyConfiguredPrefix(String serial, String configuredPrefix, String defaultPrefix) {
        String prefix = configuredPrefix == null || configuredPrefix.isBlank() ? defaultPrefix : configuredPrefix;
        String hex = serial.startsWith(defaultPrefix) ? serial.substring(defaultPrefix.length()) : serial;
        return prefix + hex;
    }

    /**
     * Pre-baked UF bonus scaled by a deterministic percentage range of the gun's actual base stats.
     */
    public static UFStatRecord ufBakedStats(String gunType, String caliber, String recipeValue,
                                            double baseDamage, double baseArmorIgnore, double baseHeadshot,
                                            double basePierce, double baseAmmoSpeed) {
        UFStatRecord base = new UFStatRecord(baseDamage, baseArmorIgnore, baseHeadshot, basePierce, baseAmmoSpeed);
        return TierStatMath.ufBakedStats(
                base,
                Config.getUnfusedBonusPercentMin(),
                Config.getUnfusedBonusPercentMax(),
                statSeed(gunType, caliber, recipeValue)
        );
    }

    /**
     * Pre-baked PF bonus scaled by a deterministic percentage range of the gun's actual base stats.
     */
    public static PFStatRecord pfBakedStats(String gunType, String caliber, String recipeValue,
                                            double baseDamage, double baseArmorIgnore, double baseHeadshot,
                                            double basePierce, double baseAmmoSpeed) {
        PFStatRecord base = new PFStatRecord(baseDamage, baseArmorIgnore, baseHeadshot, basePierce, baseAmmoSpeed);
        return TierStatMath.pfBakedStats(
                base,
                Config.getPrefusedBonusPercentMin(),
                Config.getPrefusedBonusPercentMax(),
                statSeed(gunType, caliber, recipeValue)
        );
    }

    private static String statSeed(String gunType, String caliber, String recipeValue) {
        return (gunType == null ? "" : gunType) + "|" + (caliber == null ? "" : caliber) + "|" + (recipeValue == null ? "" : recipeValue);
    }

    /**
     * Returns "" when the gun is allowed as a right-hand donor, otherwise a donor block reason.
     * UF origin is checked before Kitbash/PF so a kitbashed UF+KB gun remains UF.
     */
    public static String getDonorBlockReason(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return "";
        }
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null || customData.isEmpty()) {
            return "";
        }
        CompoundTag root = customData.copyTag();
        if (root == null || root.isEmpty()) {
            return "";
        }
        if (hasTierCompound(root, UF_KEY)) {
            return "uf_donor";
        }
        if (hasTierCompound(root, PF_KEY)) {
            return "pf_donor";
        }
        if (isLegacyPreV2Donor(root)) {
            return "legacy_donor";
        }
        return "";
    }

    /**
     * Strict gun-tier donor gate shared with the KubeJS addon (mirrored by its NBT fallback).
     * Returns "" when allowed, otherwise a donor block reason. PF donors and legacy pre-v2
     * donors are blocked for every chassis; a UF chassis accepts UF donors only; a PF chassis
     * accepts UF or unmarked donors; an unmarked chassis accepts unmarked donors only.
     */
    public static String getStrictDonorBlockReason(ItemStack stack, boolean chassisPf, boolean chassisUf) {
        if (stack == null || stack.isEmpty()) {
            return "";
        }
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null || customData.isEmpty()) {
            return "";
        }
        CompoundTag root = customData.copyTag();
        if (root == null || root.isEmpty()) {
            return "";
        }
        boolean donorPf = hasTierCompound(root, PF_KEY);
        boolean donorUf = hasTierCompound(root, UF_KEY);
        boolean donorLegacy = !donorPf && !donorUf && isLegacyPreV2Donor(root);
        return GunTierRules.getStrictDonorBlockReason(chassisPf, chassisUf, donorPf, donorUf, donorLegacy);
    }

    private static boolean isLegacyPreV2Donor(CompoundTag root) {
        if (root.contains("KitbashAttachment", Tag.TAG_COMPOUND)) {
            return true;
        }
        boolean hasKitCompound = root.contains("Kitbash", Tag.TAG_COMPOUND);
        int fusionCount = root.contains("FusionCount", Tag.TAG_INT) ? root.getInt("FusionCount") : 0;
        if (!hasKitCompound) {
            return fusionCount > 0;
        }
        CompoundTag kit = root.getCompound("Kitbash");
        if (!kit.contains(VERSION_KEY)) {
            return true;
        }
        String origin = kit.contains("OriginSerial", Tag.TAG_STRING) ? kit.getString("OriginSerial") : "";
        return origin.isEmpty() && fusionCount > 0;
    }

    private static boolean hasTierCompound(ItemStack stack, String tierKey) {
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
        return hasTierCompound(root, tierKey);
    }

    private static boolean hasTierCompound(CompoundTag root, String tierKey) {
        if (root == null || root.isEmpty()) {
            return false;
        }
        Tag tierTag = root.get(tierKey);
        if (!(tierTag instanceof CompoundTag compound)) {
            return false;
        }
        return compound.contains(VERSION_KEY);
    }
}

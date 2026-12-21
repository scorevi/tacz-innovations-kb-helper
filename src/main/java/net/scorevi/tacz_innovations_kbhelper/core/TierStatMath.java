package net.scorevi.tacz_innovations_kbhelper.core;

import net.scorevi.tacz_innovations_kbhelper.tiers.PFStatRecord;
import net.scorevi.tacz_innovations_kbhelper.tiers.PfStatCurve;
import net.scorevi.tacz_innovations_kbhelper.tiers.UFStatRecord;

import java.util.Locale;

public final class TierStatMath {

    public static final String UF_PREFIX = "UF-";
    public static final String PF_PREFIX = "PF-";
    public static final int PF_BASE_FUSION_CAP = 3;

    private static final double MIN_FINITE = 1.0e-12;
    private static final double MAX_RECIPE_REFERENCE = 10.0;
    private static final double MAX_UF_DAMAGE = 100.0;
    private static final double MAX_ARMOR_IGNORE = 1.0;
    private static final double MAX_HEADSHOT = 10.0;
    private static final double MAX_PIERCE = 20.0;
    private static final double MAX_AMMO_SPEED = 100000.0;
    private static final double MAX_PF_DAMAGE = 500.0;
    private static final double MAX_ROUNDABLE = 1.0e12;

    private TierStatMath() {
    }

    public static String ufSerial(String gunId, String entryKey, String salt) {
        return UF_PREFIX + fnv1aHex(serialPayload(salt, "uf1", gunId, entryKey));
    }

    public static String pfSerial(String gunId, String entryKey, String salt) {
        return PF_PREFIX + fnv1aHex(serialPayload(salt, "pf2", gunId, entryKey));
    }

    public static String fnv1aHex(String text) {
        String value = text == null ? "" : text;
        int hash = 0x811c9dc5;
        for (int i = 0; i < value.length(); i++) {
            hash ^= value.charAt(i);
            hash *= 0x01000193;
        }
        return String.format(Locale.ROOT, "%08X", hash);
    }

    public static UFStatRecord clampUfBonus(UFStatRecord configured) {
        if (configured == null) {
            return UFStatRecord.ZERO;
        }
        double damage = clampToCap(configured.damage(), MAX_UF_DAMAGE);
        double armorIgnore = clampToCap(configured.armorIgnore(), MAX_ARMOR_IGNORE);
        double headshot = clampToCap(configured.headshot(), MAX_HEADSHOT);
        double pierce = clampToCap(configured.pierce(), MAX_PIERCE);
        double ammoSpeed = clampToCap(configured.ammoSpeed(), MAX_AMMO_SPEED);
        return new UFStatRecord(damage, armorIgnore, headshot, pierce, ammoSpeed);
    }

    /**
     * Pre-baked UF bonus: take the configured maximum values and scale them minimally
     * (75%..100%) from the gun type plus caliber/recipe value. Values never exceed the
     * configured bonuses, so runtime caps stay meaningful.
     */
    public static UFStatRecord ufBakedStats(UFStatRecord configured, String gunType, String caliber, String recipeValue) {
        UFStatRecord base = clampUfBonus(configured);
        double typeQuality = clamp01((gunTypeFactor(gunType) - 0.40) / 0.60);
        double sourceQuality = sourceFactor(caliber, recipeValue);
        double quality = clamp01(0.65 * typeQuality + 0.35 * sourceQuality);
        double scale = 0.75 + 0.25 * quality;
        return new UFStatRecord(
                clampToCap(base.damage() * scale, MAX_UF_DAMAGE),
                clampToCap(base.armorIgnore() * scale, MAX_ARMOR_IGNORE),
                clampToCap(base.headshot() * scale, MAX_HEADSHOT),
                clampToCap(base.pierce() * scale, MAX_PIERCE),
                clampToCap(base.ammoSpeed() * scale, MAX_AMMO_SPEED)
        );
    }

    public static PFStatRecord pfBakedStats(String gunType, String caliber, String recipeValue,
                                            PFStatRecord targets, PfStatCurve curve,
                                            int baseFusionCap, int maxFusionCap) {
        if (targets == null || curve == null) {
            return PFStatRecord.ZERO;
        }

        double targetDamage = nonNegativeFinite(targets.damage(), MAX_PF_DAMAGE);
        double targetArmorIgnore = nonNegativeFinite(targets.armorIgnore(), MAX_ARMOR_IGNORE);
        double targetHeadshot = nonNegativeFinite(targets.headshot(), MAX_HEADSHOT);
        double targetPierce = nonNegativeFinite(targets.pierce(), MAX_PIERCE);
        double targetAmmoSpeed = nonNegativeFinite(targets.ammoSpeed(), MAX_AMMO_SPEED);

        double baseCapShare = clampFinite(curve.baseCapShare(), 0.0, 1.0, PfStatCurve.DEFAULTS.baseCapShare());
        double exponent = clampFinite(curve.exponent(), 0.1, 5.0, PfStatCurve.DEFAULTS.exponent());
        double guaranteedShare = clampFinite(curve.guaranteedShare(), 0.0, 1.0, PfStatCurve.DEFAULTS.guaranteedShare());

        int baseCap = Math.max(1, baseFusionCap);
        int globalCap = Math.max(baseCap, maxFusionCap > 0 ? maxFusionCap : baseCap);

        // Mirrors the gun fusion curve at PF level 1: blend progress against the base cap and
        // the global PF cap, then attenuate by the configured exponent.
        double localProgress = Math.pow(clamp01(1.0 / baseCap), exponent);
        double globalProgress = Math.pow(clamp01(1.0 / globalCap), exponent);
        double levelRatio = clamp01(baseCapShare * localProgress + (1.0 - baseCapShare) * globalProgress);

        double typeFactor = gunTypeFactor(gunType);
        double sourceFactor = sourceFactor(caliber, recipeValue);
        double blended = clamp01(baseCapShare * typeFactor + (1.0 - baseCapShare) * sourceFactor);
        double curved = Math.pow(blended, exponent);

        // guaranteedShare scales the level-one guaranteed base grant; the gun-quality factor
        // varies each gun between 0.75x and 1.25x of that baseline.
        double qualityMultiplier = 0.75 + 0.50 * curved;
        double share = clampFinite(guaranteedShare * levelRatio * qualityMultiplier, 0.0, 1.0, 0.0);

        return new PFStatRecord(
                clampToCap(targetDamage * share, targetDamage),
                clampToCap(targetArmorIgnore * share, targetArmorIgnore),
                clampToCap(targetHeadshot * share, targetHeadshot),
                clampToCap(targetPierce * share, targetPierce),
                clampToCap(targetAmmoSpeed * share, targetAmmoSpeed)
        );
    }

    private static String serialPayload(String salt, String discriminator, String gunId, String entryKey) {
        return safe(salt) + "|" + discriminator + "|" + safe(gunId) + "|" + safe(entryKey);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static double gunTypeFactor(String gunType) {
        String normalized = safe(gunType).trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            return 0.55;
        }
        if (containsAny(normalized, "rpg", "launcher", "rocket", "grenade")) {
            return 0.95;
        }
        if (containsAny(normalized, "sniper", "awp", "anti-materiel", "antimateriel")) {
            return 0.85;
        }
        if (containsAny(normalized, "machine", "lmg", "hmg", "gatling")) {
            return 0.75;
        }
        if (containsAny(normalized, "dmr", "marksman", "designated")) {
            return 0.70;
        }
        if (normalized.contains("shotgun") || normalized.contains("shot_gun")) {
            return 0.58;
        }
        if (normalized.contains("rifle")) {
            return 0.60;
        }
        if (normalized.contains("smg") || normalized.contains("submachine")) {
            return 0.50;
        }
        if (normalized.contains("pistol") || normalized.contains("handgun") || normalized.contains("revolver")) {
            return 0.45;
        }
        // mg checked after smg so "smg" is not classified as a machine gun.
        if (normalized.equals("mg") || normalized.endsWith("_mg") || normalized.startsWith("mg_")
                || normalized.endsWith("mg")) {
            return 0.75;
        }
        return 0.35 + 0.35 * hashUnit(normalized);
    }

    private static boolean containsAny(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) {
                return true;
            }
        }
        return false;
    }

    private static double sourceFactor(String caliber, String recipeValue) {
        double caliberFactor = hashUnit("caliber:" + safe(caliber));
        Double parsedRecipe = parsePositiveDouble(recipeValue);
        double recipeFactor;
        if (parsedRecipe != null) {
            recipeFactor = clamp01(parsedRecipe / (parsedRecipe + MAX_RECIPE_REFERENCE));
        } else {
            recipeFactor = hashUnit("recipe:" + safe(caliber) + "|" + safe(recipeValue));
        }
        return clamp01(0.5 * caliberFactor + 0.5 * recipeFactor);
    }

    private static double hashUnit(String text) {
        int hash = 0x811c9dc5;
        String value = safe(text);
        for (int i = 0; i < value.length(); i++) {
            hash ^= value.charAt(i);
            hash *= 0x01000193;
        }
        return clamp01((hash & 0xFFFFFFFFL) / 4294967295.0);
    }

    private static Double parsePositiveDouble(String text) {
        String value = safe(text).trim();
        if (value.isEmpty()) {
            return null;
        }
        try {
            double parsed = Double.parseDouble(value);
            if (!Double.isFinite(parsed) || parsed <= 0.0) {
                return null;
            }
            return parsed;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static double clampToCap(double value, double cap) {
        double safeCap = nonNegativeFinite(cap, Double.MAX_VALUE);
        if (safeCap <= 0.0 || !Double.isFinite(value) || value <= 0.0) {
            return 0.0;
        }
        double clamped = Math.min(value, safeCap);
        if (clamped < MIN_FINITE) {
            return 0.0;
        }
        if (clamped > MAX_ROUNDABLE) {
            return clamped;
        }
        return round4(clamped);
    }

    private static double nonNegativeFinite(double value, double max) {
        if (!Double.isFinite(value) || value <= 0.0) {
            return 0.0;
        }
        return Math.min(value, max);
    }

    private static double clamp01(double value) {
        if (!Double.isFinite(value)) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, value));
    }

    private static double clampFinite(double value, double min, double max, double fallback) {
        double safeFallback = fallback;
        if (!Double.isFinite(value)) {
            return safeFallback;
        }
        return Math.max(min, Math.min(max, value));
    }

    private static double round4(double value) {
        return Math.round(value * 10000.0) / 10000.0;
    }
}

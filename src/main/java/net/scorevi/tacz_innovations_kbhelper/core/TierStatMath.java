package net.scorevi.tacz_innovations_kbhelper.core;

import net.scorevi.tacz_innovations_kbhelper.tiers.PFStatRecord;
import net.scorevi.tacz_innovations_kbhelper.tiers.UFStatRecord;

import java.util.Locale;

public final class TierStatMath {

    public static final String UF_PREFIX = "UF-";
    public static final String PF_PREFIX = "PF-";
    public static final int PF_BASE_FUSION_CAP = 3;

    private static final double MIN_FINITE = 1.0e-12;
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

    /**
     * UF pre-baked bonus: each component is baseStat * percent, where percent is chosen
     * deterministically within [minPercent, maxPercent] for this gun. No absolute caps.
     */
    public static UFStatRecord ufBakedStats(UFStatRecord baseStats, double minPercent, double maxPercent, String seed) {
        double percent = percentFor(minPercent, maxPercent, seed);
        UFStatRecord base = baseStats == null ? UFStatRecord.ZERO : baseStats;
        return new UFStatRecord(
                scaleComponent(base.damage(), percent),
                scaleComponent(base.armorIgnore(), percent),
                scaleComponent(base.headshot(), percent),
                scaleComponent(base.pierce(), percent),
                scaleComponent(base.ammoSpeed(), percent)
        );
    }

    /**
     * PF pre-baked bonus: each component is baseStat * percent, where percent is chosen
     * deterministically within [minPercent, maxPercent] for this gun. No absolute caps.
     */
    public static PFStatRecord pfBakedStats(PFStatRecord baseStats, double minPercent, double maxPercent, String seed) {
        double percent = percentFor(minPercent, maxPercent, seed);
        PFStatRecord base = baseStats == null ? PFStatRecord.ZERO : baseStats;
        return new PFStatRecord(
                scaleComponent(base.damage(), percent),
                scaleComponent(base.armorIgnore(), percent),
                scaleComponent(base.headshot(), percent),
                scaleComponent(base.pierce(), percent),
                scaleComponent(base.ammoSpeed(), percent)
        );
    }

    private static double percentFor(double minPercent, double maxPercent, String seed) {
        double min = clampFinite(minPercent, 0.0, 1.0, 0.0);
        double max = Math.max(min, clampFinite(maxPercent, 0.0, 1.0, min));
        double t = hashUnit(safe(seed));
        return min + (max - min) * t;
    }

    private static double scaleComponent(double baseValue, double percent) {
        if (!Double.isFinite(baseValue) || baseValue <= 0.0 || !Double.isFinite(percent) || percent <= 0.0) {
            return 0.0;
        }
        double value = baseValue * percent;
        if (!Double.isFinite(value) || value < MIN_FINITE) {
            return 0.0;
        }
        if (value > MAX_ROUNDABLE) {
            return value;
        }
        return round4(value);
    }

    private static String serialPayload(String salt, String discriminator, String gunId, String entryKey) {
        return safe(salt) + "|" + discriminator + "|" + safe(gunId) + "|" + safe(entryKey);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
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

    private static double clamp01(double value) {
        if (!Double.isFinite(value)) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, value));
    }

    private static double clampFinite(double value, double min, double max, double fallback) {
        if (!Double.isFinite(value)) {
            return fallback;
        }
        return Math.max(min, Math.min(max, value));
    }

    private static double round4(double value) {
        return Math.round(value * 10000.0) / 10000.0;
    }
}

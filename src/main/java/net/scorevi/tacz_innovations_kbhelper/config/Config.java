package net.scorevi.tacz_innovations_kbhelper.config;

import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.scorevi.tacz_innovations_kbhelper.core.ServerConfigFileReader;
import net.scorevi.tacz_innovations_kbhelper.core.TierLabelRules;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {

    public static final String ENABLE_AMMO_CAPACITY_BONUS_KEY = "enableAmmoCapacityBonus";
    public static final String MAX_AMMO_CAPACITY_BONUS_KEY = "maxAmmoCapacityBonus";
    public static final String ENABLE_MAGAZINE_CAPACITY_BONUS_KEY = "enableMagazineCapacityBonus";
    public static final String MAX_MAGAZINE_CAPACITY_BONUS_PERCENT_KEY = "maxMagazineCapacityBonusPercent";
    public static final String ENABLE_MAGAZINE_TIER_OVERRIDE_KEY = "enableMagazineTierOverride";
    public static final String MAX_MAGAZINE_TIER_OVERRIDE_KEY = "maxMagazineTierOverride";
    public static final String ENABLE_IMMUTABLE_STAT_BONUS_KEY = "enableImmutableStatBonus";
    public static final String MAX_RELOAD_TIME_REDUCTION_KEY = "maxReloadTimeReduction";
    public static final String MAX_BOLT_TIME_REDUCTION_KEY = "maxBoltTimeReduction";
    public static final String MAX_SPRINT_TIME_REDUCTION_KEY = "maxSprintTimeReduction";
    public static final String MAX_DRAW_TIME_REDUCTION_KEY = "maxDrawTimeReduction";

    public static final String UNFUSED_ENABLED_KEY = "enabled";
    public static final String UNFUSED_MARKER_PREFIX_KEY = "markerPrefix";
    public static final String UNFUSED_NAME_SUFFIX_KEY = "nameSuffix";
    public static final String UNFUSED_BONUS_PERCENT_MIN_KEY = "bonusPercentMin";
    public static final String UNFUSED_BONUS_PERCENT_MAX_KEY = "bonusPercentMax";

    public static final String PREFUSED_ENABLED_KEY = "enabled";
    public static final String PREFUSED_CHANCE_KEY = "chance";
    public static final String PREFUSED_MARKER_PREFIX_KEY = "markerPrefix";
    public static final String PREFUSED_NAME_SUFFIX_KEY = "nameSuffix";
    public static final String PREFUSED_MAX_FUSION_CAP_KEY = "maxFusionCap";
    public static final String PREFUSED_DRAGON_HEAD_XP_COST_KEY = "dragonHeadXpCost";
    public static final String PREFUSED_BONUS_PERCENT_MIN_KEY = "bonusPercentMin";
    public static final String PREFUSED_BONUS_PERCENT_MAX_KEY = "bonusPercentMax";

    public static final ModConfigSpec.BooleanValue ENABLE_AMMO_CAPACITY_BONUS;
    public static final ModConfigSpec.IntValue MAX_AMMO_CAPACITY_BONUS;
    public static final ModConfigSpec.BooleanValue ENABLE_MAGAZINE_CAPACITY_BONUS;
    public static final ModConfigSpec.DoubleValue MAX_MAGAZINE_CAPACITY_BONUS_PERCENT;
    public static final ModConfigSpec.BooleanValue ENABLE_MAGAZINE_TIER_OVERRIDE;
    public static final ModConfigSpec.IntValue MAX_MAGAZINE_TIER_OVERRIDE;
    public static final ModConfigSpec.BooleanValue ENABLE_IMMUTABLE_STAT_BONUS;
    public static final ModConfigSpec.DoubleValue MAX_RELOAD_TIME_REDUCTION;
    public static final ModConfigSpec.DoubleValue MAX_BOLT_TIME_REDUCTION;
    public static final ModConfigSpec.DoubleValue MAX_SPRINT_TIME_REDUCTION;
    public static final ModConfigSpec.DoubleValue MAX_DRAW_TIME_REDUCTION;

    public static final ModConfigSpec.BooleanValue UNFUSED_ENABLED;
    public static final ModConfigSpec.ConfigValue<String> UNFUSED_MARKER_PREFIX;
    public static final ModConfigSpec.ConfigValue<String> UNFUSED_NAME_SUFFIX;
    public static final ModConfigSpec.DoubleValue UNFUSED_BONUS_PERCENT_MIN;
    public static final ModConfigSpec.DoubleValue UNFUSED_BONUS_PERCENT_MAX;

    public static final ModConfigSpec.BooleanValue PREFUSED_ENABLED;
    public static final ModConfigSpec.DoubleValue PREFUSED_CHANCE;
    public static final ModConfigSpec.ConfigValue<String> PREFUSED_MARKER_PREFIX;
    public static final ModConfigSpec.ConfigValue<String> PREFUSED_NAME_SUFFIX;
    public static final ModConfigSpec.IntValue PREFUSED_MAX_FUSION_CAP;
    public static final ModConfigSpec.IntValue PREFUSED_DRAGON_HEAD_XP_COST;
    public static final ModConfigSpec.DoubleValue PREFUSED_BONUS_PERCENT_MIN;
    public static final ModConfigSpec.DoubleValue PREFUSED_BONUS_PERCENT_MAX;

    public static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        ENABLE_AMMO_CAPACITY_BONUS = builder
                .comment("Enables the read-only Kitbash.Ext AmmoCapacityBonus effect on gun magazine capacity.")
                .comment("When disabled, TaCZ ammo capacity calculations pass through unchanged.")
                .define(ENABLE_AMMO_CAPACITY_BONUS_KEY, true);
        MAX_AMMO_CAPACITY_BONUS = builder
                .comment("Maximum AmmoCapacityBonus applied to a single gun. Values above this are clamped.")
                .comment("Set to 0 to disable the bonus effect. Conservative default is 100; allowed range is 0..10000.")
                .defineInRange(MAX_AMMO_CAPACITY_BONUS_KEY, 100, 0, 10000);
        ENABLE_MAGAZINE_CAPACITY_BONUS = builder
                .comment("Enables the read-only Kitbash.Ext MagazineCapacityPercent effect on compatible magazine attachments.")
                .comment("When disabled, magazine capacity scaling is not applied.")
                .define(ENABLE_MAGAZINE_CAPACITY_BONUS_KEY, true);
        MAX_MAGAZINE_CAPACITY_BONUS_PERCENT = builder
                .comment("Maximum MagazineCapacityPercent accepted from a magazine attachment (0.15 = +15%).")
                .comment("Set to 0 to disable magazine capacity scaling. Allowed range is 0.0..10.0; default is 1.0 (100%).")
                .defineInRange(MAX_MAGAZINE_CAPACITY_BONUS_PERCENT_KEY, 1.0, 0.0, 10.0);
        ENABLE_MAGAZINE_TIER_OVERRIDE = builder
                .comment("Enables the read-only Kitbash.Ext MagazineCapacityTier override on compatible magazine attachments.")
                .comment("Overrides upward only; native tiers above the override are left unchanged.")
                .define(ENABLE_MAGAZINE_TIER_OVERRIDE_KEY, true);
        MAX_MAGAZINE_TIER_OVERRIDE = builder
                .comment("Maximum MagazineCapacityTier accepted from a magazine attachment.")
                .comment("Allowed range is 1..3; default is 3.")
                .defineInRange(MAX_MAGAZINE_TIER_OVERRIDE_KEY, 3, 1, 3);
        ENABLE_IMMUTABLE_STAT_BONUS = builder
                .comment("Enables the read-only Kitbash.Ext immutable gun timing scales (reload, bolt, sprint, draw).")
                .comment("When disabled, all timing stats pass through unchanged.")
                .define(ENABLE_IMMUTABLE_STAT_BONUS_KEY, true);
        MAX_RELOAD_TIME_REDUCTION = builder
                .comment("Maximum reload time reduction accepted from Kitbash.Ext ReloadTimeScale (0.35 = 35% faster).")
                .comment("Allowed range is 0.0..0.9; default is 0.35. Set to 0 to disable reload scaling.")
                .defineInRange(MAX_RELOAD_TIME_REDUCTION_KEY, 0.35, 0.0, 0.9);
        MAX_BOLT_TIME_REDUCTION = builder
                .comment("Maximum bolt cycle time reduction accepted from Kitbash.Ext BoltTimeScale (0.30 = 30% faster).")
                .comment("Allowed range is 0.0..0.9; default is 0.30. Set to 0 to disable bolt scaling.")
                .defineInRange(MAX_BOLT_TIME_REDUCTION_KEY, 0.30, 0.0, 0.9);
        MAX_SPRINT_TIME_REDUCTION = builder
                .comment("Maximum sprint time reduction accepted from Kitbash.Ext SprintTimeScale (0.35 = 35% faster).")
                .comment("Allowed range is 0.0..0.9; default is 0.35. Set to 0 to disable sprint scaling.")
                .defineInRange(MAX_SPRINT_TIME_REDUCTION_KEY, 0.35, 0.0, 0.9);
        MAX_DRAW_TIME_REDUCTION = builder
                .comment("Maximum draw and put-away time reduction accepted from Kitbash.Ext DrawTimeScale (0.30 = 30% faster).")
                .comment("Allowed range is 0.0..0.9; default is 0.30. Set to 0 to disable draw scaling.")
                .defineInRange(MAX_DRAW_TIME_REDUCTION_KEY, 0.30, 0.0, 0.9);

        builder.push("unfusedGuns");
        UNFUSED_ENABLED = builder
                .comment("Enables the Unfused (UF) tier stamp for wildcard GLT loot guns.")
                .comment("KubeJS reads these values and stamps baked UF stats during loot generation.")
                .define(UNFUSED_ENABLED_KEY, true);
        UNFUSED_MARKER_PREFIX = builder
                .comment("Prefix for UF serials and markers. Default is \"UF-\". 1-16 characters, no spaces.")
                .comment("Applies to newly generated loot; existing UF guns keep their stamped serial.")
                .comment("Loot-table changes take effect on the next world load or datapack reload.")
                .define(UNFUSED_MARKER_PREFIX_KEY, "UF-");
        UNFUSED_NAME_SUFFIX = builder
                .comment("Short tier label for UF display. Default is \"UF\". 1-16 characters.")
                .define(UNFUSED_NAME_SUFFIX_KEY, "UF");
        UNFUSED_BONUS_PERCENT_MIN = builder
                .comment("Minimum UF pre-baked bonus as a fraction of each gun base stat (0.02 = 2%). Allowed range 0.0..1.0.")
                .defineInRange(UNFUSED_BONUS_PERCENT_MIN_KEY, 0.02, 0.0, 1.0);
        UNFUSED_BONUS_PERCENT_MAX = builder
                .comment("Maximum UF pre-baked bonus as a fraction of each gun base stat (0.05 = 5%). Allowed range 0.0..1.0.")
                .defineInRange(UNFUSED_BONUS_PERCENT_MAX_KEY, 0.05, 0.0, 1.0);
        builder.pop();

        builder.push("prefusedGuns");
        PREFUSED_ENABLED = builder
                .comment("Enables the rare Pre-Fused (PF) tier roll for wildcard GLT loot guns.")
                .define(PREFUSED_ENABLED_KEY, true);
        PREFUSED_CHANCE = builder
                .comment("Per-entry chance for a GLT gun to roll PF instead of UF (0.02 = 2%). Allowed range 0.0..1.0.")
                .defineInRange(PREFUSED_CHANCE_KEY, 0.02, 0.0, 1.0);
        PREFUSED_MARKER_PREFIX = builder
                .comment("Prefix for PF serials and markers. Default is \"PF-\". 1-16 characters, no spaces.")
                .comment("Applies to newly generated loot; existing PF guns keep their stamped serial.")
                .comment("Loot-table changes take effect on the next world load or datapack reload.")
                .define(PREFUSED_MARKER_PREFIX_KEY, "PF-");
        PREFUSED_NAME_SUFFIX = builder
                .comment("Short tier label for PF display. Default is \"PF\". 1-16 characters.")
                .define(PREFUSED_NAME_SUFFIX_KEY, "PF");
        PREFUSED_MAX_FUSION_CAP = builder
                .comment("Maximum PF fusion cap reachable with dragon heads. Base cap is 3; allowed range 3..64; default 7.")
                .defineInRange(PREFUSED_MAX_FUSION_CAP_KEY, 7, 3, 64);
        PREFUSED_DRAGON_HEAD_XP_COST = builder
                .comment("XP level cost for one PF dragon-head cap upgrade. Allowed range 1..300; default 39.")
                .defineInRange(PREFUSED_DRAGON_HEAD_XP_COST_KEY, 39, 1, 300);
        PREFUSED_BONUS_PERCENT_MIN = builder
                .comment("Minimum PF pre-baked bonus as a fraction of each gun base stat (0.08 = 8%). Allowed range 0.0..1.0.")
                .defineInRange(PREFUSED_BONUS_PERCENT_MIN_KEY, 0.08, 0.0, 1.0);
        PREFUSED_BONUS_PERCENT_MAX = builder
                .comment("Maximum PF pre-baked bonus as a fraction of each gun base stat (0.16 = 16%). Allowed range 0.0..1.0.")
                .defineInRange(PREFUSED_BONUS_PERCENT_MAX_KEY, 0.16, 0.0, 1.0);
        builder.pop();

        SPEC = builder.build();
    }

    private Config() {
    }

    private static final String SERVER_CONFIG_FILE_NAME = "tacz_innovations_kbhelper-server.toml";
    private static final String UNFUSED_SECTION = "unfusedGuns";
    private static final String PREFUSED_SECTION = "prefusedGuns";

    private static volatile ServerConfigFileReader.Snapshot fallbackSnapshot;
    private static volatile long fallbackLastModified = -1L;

    private static boolean specLoaded() {
        return SPEC != null && SPEC.isLoaded();
    }

    private static ServerConfigFileReader.Snapshot getFallbackSnapshot() {
        try {
            Path path = FMLPaths.CONFIGDIR.get().resolve(SERVER_CONFIG_FILE_NAME);
            if (!Files.isRegularFile(path)) {
                fallbackSnapshot = null;
                fallbackLastModified = -1L;
                return null;
            }
            long modified = Files.getLastModifiedTime(path).toMillis();
            ServerConfigFileReader.Snapshot snapshot = fallbackSnapshot;
            if (snapshot != null && modified == fallbackLastModified) {
                return snapshot;
            }
            snapshot = ServerConfigFileReader.parse(Files.readString(path, StandardCharsets.UTF_8));
            fallbackSnapshot = snapshot;
            fallbackLastModified = modified;
            return snapshot;
        } catch (Throwable t) {
            return null;
        }
    }

    public static boolean isAmmoCapacityBonusEnabled() {
        if (specLoaded()) {
            return ENABLE_AMMO_CAPACITY_BONUS.get();
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null && snapshot.getBoolean("", ENABLE_AMMO_CAPACITY_BONUS_KEY, false);
    }

    public static int getMaxAmmoCapacityBonus() {
        if (specLoaded()) {
            return clampInt(MAX_AMMO_CAPACITY_BONUS.get(), 0, 10000);
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null
                ? clampInt(snapshot.getInt("", MAX_AMMO_CAPACITY_BONUS_KEY, 0), 0, 10000)
                : 0;
    }

    public static boolean isMagazineCapacityBonusEnabled() {
        if (specLoaded()) {
            return ENABLE_MAGAZINE_CAPACITY_BONUS.get();
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null && snapshot.getBoolean("", ENABLE_MAGAZINE_CAPACITY_BONUS_KEY, false);
    }

    public static double getMaxMagazineCapacityBonusPercent() {
        if (specLoaded()) {
            return clampDouble(MAX_MAGAZINE_CAPACITY_BONUS_PERCENT.get(), 0.0, 10.0);
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null
                ? clampDouble(snapshot.getDouble("", MAX_MAGAZINE_CAPACITY_BONUS_PERCENT_KEY, 0.0), 0.0, 10.0)
                : 0.0;
    }

    public static boolean isMagazineTierOverrideEnabled() {
        if (specLoaded()) {
            return ENABLE_MAGAZINE_TIER_OVERRIDE.get();
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null && snapshot.getBoolean("", ENABLE_MAGAZINE_TIER_OVERRIDE_KEY, false);
    }

    public static int getMaxMagazineTierOverride() {
        if (specLoaded()) {
            return clampInt(MAX_MAGAZINE_TIER_OVERRIDE.get(), 1, 3);
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null
                ? clampInt(snapshot.getInt("", MAX_MAGAZINE_TIER_OVERRIDE_KEY, 0), 1, 3)
                : 0;
    }

    public static boolean isImmutableStatBonusEnabled() {
        if (specLoaded()) {
            return ENABLE_IMMUTABLE_STAT_BONUS.get();
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null && snapshot.getBoolean("", ENABLE_IMMUTABLE_STAT_BONUS_KEY, false);
    }

    public static double getMaxReloadTimeReduction() {
        return readReduction(MAX_RELOAD_TIME_REDUCTION, MAX_RELOAD_TIME_REDUCTION_KEY);
    }

    public static double getMaxBoltTimeReduction() {
        return readReduction(MAX_BOLT_TIME_REDUCTION, MAX_BOLT_TIME_REDUCTION_KEY);
    }

    public static double getMaxSprintTimeReduction() {
        return readReduction(MAX_SPRINT_TIME_REDUCTION, MAX_SPRINT_TIME_REDUCTION_KEY);
    }

    public static double getMaxDrawTimeReduction() {
        return readReduction(MAX_DRAW_TIME_REDUCTION, MAX_DRAW_TIME_REDUCTION_KEY);
    }

    private static double readReduction(ModConfigSpec.DoubleValue specValue, String key) {
        if (specLoaded()) {
            return clampDouble(specValue.get(), 0.0, 0.9);
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null
                ? clampDouble(snapshot.getDouble("", key, 0.0), 0.0, 0.9)
                : 0.0;
    }

    public static boolean isTierConfigLoaded() {
        return specLoaded() || getFallbackSnapshot() != null;
    }

    public static boolean isUnfusedGunsEnabled() {
        if (specLoaded()) {
            return UNFUSED_ENABLED.get();
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null && snapshot.getBoolean(UNFUSED_SECTION, UNFUSED_ENABLED_KEY, true);
    }

    public static double getUnfusedBonusPercentMin() {
        if (specLoaded()) {
            return clampDouble(UNFUSED_BONUS_PERCENT_MIN.get(), 0.0, 1.0);
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null
                ? clampDouble(snapshot.getDouble(UNFUSED_SECTION, UNFUSED_BONUS_PERCENT_MIN_KEY, 0.02), 0.0, 1.0)
                : 0.02;
    }

    public static double getUnfusedBonusPercentMax() {
        double min = getUnfusedBonusPercentMin();
        double rawMax;
        if (specLoaded()) {
            rawMax = UNFUSED_BONUS_PERCENT_MAX.get();
        } else {
            ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
            rawMax = snapshot != null
                    ? snapshot.getDouble(UNFUSED_SECTION, UNFUSED_BONUS_PERCENT_MAX_KEY, 0.05)
                    : 0.05;
        }
        return Math.max(min, clampDouble(rawMax, 0.0, 1.0));
    }

    public static String getUnfusedMarkerPrefix() {
        String raw;
        if (specLoaded()) {
            raw = UNFUSED_MARKER_PREFIX.get();
        } else {
            ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
            raw = snapshot != null
                    ? snapshot.getString(UNFUSED_SECTION, UNFUSED_MARKER_PREFIX_KEY, "UF-")
                    : "UF-";
        }
        return sanitizeMarkerPrefix(raw, "UF-");
    }

    public static String getUnfusedNameSuffix() {
        String raw;
        if (specLoaded()) {
            raw = UNFUSED_NAME_SUFFIX.get();
        } else {
            ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
            raw = snapshot != null
                    ? snapshot.getString(UNFUSED_SECTION, UNFUSED_NAME_SUFFIX_KEY, "UF")
                    : "UF";
        }
        return sanitizeSuffix(raw, "UF");
    }

    public static boolean isPrefusedGunsEnabled() {
        if (specLoaded()) {
            return PREFUSED_ENABLED.get();
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null && snapshot.getBoolean(PREFUSED_SECTION, PREFUSED_ENABLED_KEY, true);
    }

    public static double getPrefusedChance() {
        if (specLoaded()) {
            return clampDouble(PREFUSED_CHANCE.get(), 0.0, 1.0);
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null
                ? clampDouble(snapshot.getDouble(PREFUSED_SECTION, PREFUSED_CHANCE_KEY, 0.02), 0.0, 1.0)
                : 0.02;
    }

    public static String getPrefusedMarkerPrefix() {
        String raw;
        if (specLoaded()) {
            raw = PREFUSED_MARKER_PREFIX.get();
        } else {
            ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
            raw = snapshot != null
                    ? snapshot.getString(PREFUSED_SECTION, PREFUSED_MARKER_PREFIX_KEY, "PF-")
                    : "PF-";
        }
        return sanitizeMarkerPrefix(raw, "PF-");
    }

    public static String getPrefusedNameSuffix() {
        String raw;
        if (specLoaded()) {
            raw = PREFUSED_NAME_SUFFIX.get();
        } else {
            ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
            raw = snapshot != null
                    ? snapshot.getString(PREFUSED_SECTION, PREFUSED_NAME_SUFFIX_KEY, "PF")
                    : "PF";
        }
        return sanitizeSuffix(raw, "PF");
    }

    public static int getPrefusedMaxFusionCap() {
        if (specLoaded()) {
            return clampInt(PREFUSED_MAX_FUSION_CAP.get(), 3, 64);
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null
                ? clampInt(snapshot.getInt(PREFUSED_SECTION, PREFUSED_MAX_FUSION_CAP_KEY, 7), 3, 64)
                : 7;
    }

    public static int getPrefusedDragonHeadXpCost() {
        if (specLoaded()) {
            return clampInt(PREFUSED_DRAGON_HEAD_XP_COST.get(), 1, 300);
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null
                ? clampInt(snapshot.getInt(PREFUSED_SECTION, PREFUSED_DRAGON_HEAD_XP_COST_KEY, 39), 1, 300)
                : 39;
    }

    public static double getPrefusedBonusPercentMin() {
        if (specLoaded()) {
            return clampDouble(PREFUSED_BONUS_PERCENT_MIN.get(), 0.0, 1.0);
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null
                ? clampDouble(snapshot.getDouble(PREFUSED_SECTION, PREFUSED_BONUS_PERCENT_MIN_KEY, 0.08), 0.0, 1.0)
                : 0.08;
    }

    public static double getPrefusedBonusPercentMax() {
        double min = getPrefusedBonusPercentMin();
        double rawMax;
        if (specLoaded()) {
            rawMax = PREFUSED_BONUS_PERCENT_MAX.get();
        } else {
            ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
            rawMax = snapshot != null
                    ? snapshot.getDouble(PREFUSED_SECTION, PREFUSED_BONUS_PERCENT_MAX_KEY, 0.16)
                    : 0.16;
        }
        return Math.max(min, clampDouble(rawMax, 0.0, 1.0));
    }

    private static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clampDouble(double value, double min, double max) {
        if (!Double.isFinite(value)) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }

    private static String sanitizeMarkerPrefix(String value, String fallback) {
        String normalized = TierLabelRules.normalizePrefix(value);
        return normalized != null ? normalized : fallback;
    }

    private static String sanitizeSuffix(String value, String fallback) {
        String normalized = TierLabelRules.normalizeSuffix(value);
        return normalized != null ? normalized : fallback;
    }
}

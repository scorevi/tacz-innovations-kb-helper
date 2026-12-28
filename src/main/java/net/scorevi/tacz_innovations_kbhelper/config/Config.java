package net.scorevi.tacz_innovations_kbhelper.config;

import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.scorevi.tacz_innovations_kbhelper.core.ServerConfigFileReader;
import net.scorevi.tacz_innovations_kbhelper.core.TierLabelRules;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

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
    public static final String UNFUSED_BONUS_PERCENT_MIN_KEY = "bonusPercentMin";
    public static final String UNFUSED_BONUS_PERCENT_MAX_KEY = "bonusPercentMax";

    public static final String PREFUSED_ENABLED_KEY = "enabled";
    public static final String PREFUSED_CHANCE_KEY = "chance";
    public static final String PREFUSED_MARKER_PREFIX_KEY = "markerPrefix";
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
    public static final ModConfigSpec.DoubleValue UNFUSED_BONUS_PERCENT_MIN;
    public static final ModConfigSpec.DoubleValue UNFUSED_BONUS_PERCENT_MAX;

    public static final ModConfigSpec.BooleanValue PREFUSED_ENABLED;
    public static final ModConfigSpec.DoubleValue PREFUSED_CHANCE;
    public static final ModConfigSpec.ConfigValue<String> PREFUSED_MARKER_PREFIX;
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
                .comment("Set to 0 to disable the gun AmmoCapacityBonus effect only; magazine capacity/tier bonuses are independent. Conservative default is 100; allowed range is 0..10000.")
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
                .comment("Unfused (UF) tier: common wildcard loot guns with a small baked stat bonus.")
                .comment("Applied by KubeJS when generating wildcard loot. Disable to stop stamping new UF guns.")
                .define(UNFUSED_ENABLED_KEY, true);
        UNFUSED_MARKER_PREFIX = builder
                .comment("Text placed at the start of every new UF serial. Example: 'UF-' gives UF-018F4939; 'HX-' gives HX-018F4939.")
                .comment("1-16 characters, no spaces. Only affects newly generated loot; existing UF guns keep their stamped serial.")
                .comment("Applies on the next world load, or immediately via Debug > Rebuild Wildcard Loot in the config screen.")
                .define(UNFUSED_MARKER_PREFIX_KEY, "UF-");
        UNFUSED_BONUS_PERCENT_MIN = builder
                .comment("Minimum UF baked stat bonus as a fraction of the gun's base stats (0.02 = +2%). Range 0.0..1.0.")
                .comment("Folded into new UF guns' baked damage/armor-pierce/headshot/pierce/velocity during loot generation.")
                .defineInRange(UNFUSED_BONUS_PERCENT_MIN_KEY, 0.02, 0.0, 1.0);
        UNFUSED_BONUS_PERCENT_MAX = builder
                .comment("Maximum UF baked stat bonus as a fraction of the gun's base stats (0.05 = +5%). Range 0.0..1.0.")
                .defineInRange(UNFUSED_BONUS_PERCENT_MAX_KEY, 0.05, 0.0, 1.0);
        builder.pop();

        builder.push("prefusedGuns");
        PREFUSED_ENABLED = builder
                .comment("Pre-Fused (PF) tier: rare wildcard loot guns with a bigger baked bonus, guaranteed attachments, and their own fusion cap.")
                .comment("Applied by KubeJS when generating wildcard loot. Disable to stop rolling new PF guns.")
                .define(PREFUSED_ENABLED_KEY, true);
        PREFUSED_CHANCE = builder
                .comment("Chance for each generated wildcard gun to roll PF instead of UF (0.015 = 1.5%). Range 0.0..1.0. Applied by KubeJS.")
                .defineInRange(PREFUSED_CHANCE_KEY, 0.015, 0.0, 1.0);
        PREFUSED_MARKER_PREFIX = builder
                .comment("Text placed at the start of every new PF serial. Example: 'PF-' gives PF-018F4939; 'RX-' gives RX-018F4939.")
                .comment("1-16 characters, no spaces. Only affects newly generated loot; existing PF guns keep their stamped serial.")
                .comment("Applies on the next world load, or immediately via Debug > Rebuild Wildcard Loot in the config screen.")
                .define(PREFUSED_MARKER_PREFIX_KEY, "PF-");
        PREFUSED_MAX_FUSION_CAP = builder
                .comment("Maximum PF fusion level reachable with dragon heads. Base cap is 3; range 3..64; default 7. Applied by KubeJS anvil fusion.")
                .defineInRange(PREFUSED_MAX_FUSION_CAP_KEY, 7, 3, 64);
        PREFUSED_DRAGON_HEAD_XP_COST = builder
                .comment("XP level cost for one PF dragon-head cap upgrade. Range 1..300; default 39. Applied by KubeJS anvil fusion.")
                .defineInRange(PREFUSED_DRAGON_HEAD_XP_COST_KEY, 39, 1, 300);
        PREFUSED_BONUS_PERCENT_MIN = builder
                .comment("Minimum PF baked stat bonus as a fraction of the gun's base stats (0.06 = +6%). Range 0.0..1.0.")
                .comment("Folded into new PF guns' baked damage/armor-pierce/headshot/pierce/velocity during loot generation.")
                .defineInRange(PREFUSED_BONUS_PERCENT_MIN_KEY, 0.06, 0.0, 1.0);
        PREFUSED_BONUS_PERCENT_MAX = builder
                .comment("Maximum PF baked stat bonus as a fraction of the gun's base stats (0.12 = +12%). Range 0.0..1.0.")
                .defineInRange(PREFUSED_BONUS_PERCENT_MAX_KEY, 0.12, 0.0, 1.0);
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

    public static Object readSavedValue(ModConfigSpec.ConfigValue<?> configValue, Object fallback) {
        if (configValue == null) {
            return fallback;
        }
        if (specLoaded()) {
            try {
                Object value = configValue.get();
                if (value != null) {
                    return value;
                }
            } catch (Throwable ignored) {
            }
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        if (snapshot == null) {
            return fallback;
        }
        List<String> path = configValue.getPath();
        if (path == null || path.isEmpty()) {
            return fallback;
        }
        String section = path.size() > 1 ? String.join(".", path.subList(0, path.size() - 1)) : "";
        String key = path.get(path.size() - 1);
        if (fallback instanceof Boolean b) {
            return snapshot.getBoolean(section, key, b);
        }
        if (fallback instanceof Integer i) {
            return snapshot.getInt(section, key, i);
        }
        if (fallback instanceof Double d) {
            return snapshot.getDouble(section, key, d);
        }
        if (fallback instanceof String s) {
            return snapshot.getString(section, key, s);
        }
        return fallback;
    }

    public static boolean isAmmoCapacityBonusEnabled() {
        if (specLoaded()) {
            return ENABLE_AMMO_CAPACITY_BONUS.get();
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null && snapshot.getBoolean("", ENABLE_AMMO_CAPACITY_BONUS_KEY, true);
    }

    public static int getMaxAmmoCapacityBonus() {
        if (specLoaded()) {
            return clampInt(MAX_AMMO_CAPACITY_BONUS.get(), 0, 10000);
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null
                ? clampInt(snapshot.getInt("", MAX_AMMO_CAPACITY_BONUS_KEY, 100), 0, 10000)
                : 0;
    }

    public static boolean isMagazineCapacityBonusEnabled() {
        if (specLoaded()) {
            return ENABLE_MAGAZINE_CAPACITY_BONUS.get();
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null && snapshot.getBoolean("", ENABLE_MAGAZINE_CAPACITY_BONUS_KEY, true);
    }

    public static double getMaxMagazineCapacityBonusPercent() {
        if (specLoaded()) {
            return clampDouble(MAX_MAGAZINE_CAPACITY_BONUS_PERCENT.get(), 0.0, 10.0);
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null
                ? clampDouble(snapshot.getDouble("", MAX_MAGAZINE_CAPACITY_BONUS_PERCENT_KEY, 1.0), 0.0, 10.0)
                : 0.0;
    }

    public static boolean isMagazineTierOverrideEnabled() {
        if (specLoaded()) {
            return ENABLE_MAGAZINE_TIER_OVERRIDE.get();
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null && snapshot.getBoolean("", ENABLE_MAGAZINE_TIER_OVERRIDE_KEY, true);
    }

    public static int getMaxMagazineTierOverride() {
        if (specLoaded()) {
            return clampInt(MAX_MAGAZINE_TIER_OVERRIDE.get(), 1, 3);
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null
                ? clampInt(snapshot.getInt("", MAX_MAGAZINE_TIER_OVERRIDE_KEY, 3), 1, 3)
                : 0;
    }

    public static boolean isImmutableStatBonusEnabled() {
        if (specLoaded()) {
            return ENABLE_IMMUTABLE_STAT_BONUS.get();
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null && snapshot.getBoolean("", ENABLE_IMMUTABLE_STAT_BONUS_KEY, true);
    }

    public static double getMaxReloadTimeReduction() {
        return readReduction(MAX_RELOAD_TIME_REDUCTION, MAX_RELOAD_TIME_REDUCTION_KEY, 0.35);
    }

    public static double getMaxBoltTimeReduction() {
        return readReduction(MAX_BOLT_TIME_REDUCTION, MAX_BOLT_TIME_REDUCTION_KEY, 0.30);
    }

    public static double getMaxSprintTimeReduction() {
        return readReduction(MAX_SPRINT_TIME_REDUCTION, MAX_SPRINT_TIME_REDUCTION_KEY, 0.35);
    }

    public static double getMaxDrawTimeReduction() {
        return readReduction(MAX_DRAW_TIME_REDUCTION, MAX_DRAW_TIME_REDUCTION_KEY, 0.30);
    }

    private static double readReduction(ModConfigSpec.DoubleValue specValue, String key, double fallback) {
        if (specLoaded()) {
            return clampDouble(specValue.get(), 0.0, 0.9);
        }
        ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
        return snapshot != null
                ? clampDouble(snapshot.getDouble("", key, fallback), 0.0, 0.9)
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
                ? clampDouble(snapshot.getDouble(PREFUSED_SECTION, PREFUSED_CHANCE_KEY, 0.015), 0.0, 1.0)
                : 0.015;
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
                ? clampDouble(snapshot.getDouble(PREFUSED_SECTION, PREFUSED_BONUS_PERCENT_MIN_KEY, 0.06), 0.0, 1.0)
                : 0.06;
    }

    public static double getPrefusedBonusPercentMax() {
        double min = getPrefusedBonusPercentMin();
        double rawMax;
        if (specLoaded()) {
            rawMax = PREFUSED_BONUS_PERCENT_MAX.get();
        } else {
            ServerConfigFileReader.Snapshot snapshot = getFallbackSnapshot();
            rawMax = snapshot != null
                    ? snapshot.getDouble(PREFUSED_SECTION, PREFUSED_BONUS_PERCENT_MAX_KEY, 0.12)
                    : 0.12;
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
}

package net.scorevi.tacz_innovations_kbhelper.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.scorevi.tacz_innovations_kbhelper.tiers.PFStatRecord;
import net.scorevi.tacz_innovations_kbhelper.tiers.PfStatCurve;
import net.scorevi.tacz_innovations_kbhelper.tiers.UFStatRecord;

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
    public static final String UF_DAMAGE_KEY = "damage";
    public static final String UF_ARMOR_IGNORE_KEY = "armorIgnore";
    public static final String UF_HEADSHOT_KEY = "headshot";
    public static final String UF_PIERCE_KEY = "pierce";
    public static final String UF_AMMO_SPEED_KEY = "ammoSpeed";

    public static final String PREFUSED_ENABLED_KEY = "enabled";
    public static final String PREFUSED_CHANCE_KEY = "chance";
    public static final String PREFUSED_MARKER_PREFIX_KEY = "markerPrefix";
    public static final String PREFUSED_NAME_SUFFIX_KEY = "nameSuffix";
    public static final String PREFUSED_MAX_FUSION_CAP_KEY = "maxFusionCap";
    public static final String PREFUSED_DRAGON_HEAD_XP_COST_KEY = "dragonHeadXpCost";
    public static final String PF_TARGET_DAMAGE_KEY = "damage";
    public static final String PF_TARGET_ARMOR_IGNORE_KEY = "armorIgnore";
    public static final String PF_TARGET_HEADSHOT_KEY = "headshot";
    public static final String PF_TARGET_PIERCE_KEY = "pierce";
    public static final String PF_TARGET_AMMO_SPEED_KEY = "ammoSpeed";
    public static final String PF_CURVE_BASE_CAP_SHARE_KEY = "baseCapShare";
    public static final String PF_CURVE_EXPONENT_KEY = "exponent";
    public static final String PF_CURVE_GUARANTEED_SHARE_KEY = "guaranteedShare";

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
    public static final ModConfigSpec.DoubleValue UF_STAT_DAMAGE;
    public static final ModConfigSpec.DoubleValue UF_STAT_ARMOR_IGNORE;
    public static final ModConfigSpec.DoubleValue UF_STAT_HEADSHOT;
    public static final ModConfigSpec.DoubleValue UF_STAT_PIERCE;
    public static final ModConfigSpec.DoubleValue UF_STAT_AMMO_SPEED;

    public static final ModConfigSpec.BooleanValue PREFUSED_ENABLED;
    public static final ModConfigSpec.DoubleValue PREFUSED_CHANCE;
    public static final ModConfigSpec.ConfigValue<String> PREFUSED_MARKER_PREFIX;
    public static final ModConfigSpec.ConfigValue<String> PREFUSED_NAME_SUFFIX;
    public static final ModConfigSpec.IntValue PREFUSED_MAX_FUSION_CAP;
    public static final ModConfigSpec.IntValue PREFUSED_DRAGON_HEAD_XP_COST;
    public static final ModConfigSpec.DoubleValue PF_TARGET_DAMAGE;
    public static final ModConfigSpec.DoubleValue PF_TARGET_ARMOR_IGNORE;
    public static final ModConfigSpec.DoubleValue PF_TARGET_HEADSHOT;
    public static final ModConfigSpec.DoubleValue PF_TARGET_PIERCE;
    public static final ModConfigSpec.DoubleValue PF_TARGET_AMMO_SPEED;
    public static final ModConfigSpec.DoubleValue PF_CURVE_BASE_CAP_SHARE;
    public static final ModConfigSpec.DoubleValue PF_CURVE_EXPONENT;
    public static final ModConfigSpec.DoubleValue PF_CURVE_GUARANTEED_SHARE;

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
                .comment("Prefix for UF serials and markers. Default is \"UF-\".")
                .define(UNFUSED_MARKER_PREFIX_KEY, "UF-");
        UNFUSED_NAME_SUFFIX = builder
                .comment("Short tier label for UF display. Default is \"UF\".")
                .define(UNFUSED_NAME_SUFFIX_KEY, "UF");
        builder.push("statBonuses");
        UF_STAT_DAMAGE = builder
                .comment("UF baked damage bonus, per-pellet-total. Allowed range 0.0..100.0; default 2.0.")
                .defineInRange(UF_DAMAGE_KEY, 2.0, 0.0, 100.0);
        UF_STAT_ARMOR_IGNORE = builder
                .comment("UF baked armor-ignore bonus. Allowed range 0.0..1.0; default 0.05.")
                .defineInRange(UF_ARMOR_IGNORE_KEY, 0.05, 0.0, 1.0);
        UF_STAT_HEADSHOT = builder
                .comment("UF baked headshot multiplier bonus. Allowed range 0.0..10.0; default 0.1.")
                .defineInRange(UF_HEADSHOT_KEY, 0.1, 0.0, 10.0);
        UF_STAT_PIERCE = builder
                .comment("UF baked pierce bonus. Allowed range 0.0..20.0; default 0.1.")
                .defineInRange(UF_PIERCE_KEY, 0.1, 0.0, 20.0);
        UF_STAT_AMMO_SPEED = builder
                .comment("UF baked ammo velocity bonus in m/s. Allowed range 0.0..100000.0; default 20.0.")
                .defineInRange(UF_AMMO_SPEED_KEY, 20.0, 0.0, 100000.0);
        builder.pop();
        builder.pop();

        builder.push("prefusedGuns");
        PREFUSED_ENABLED = builder
                .comment("Enables the rare Pre-Fused (PF) tier roll for wildcard GLT loot guns.")
                .define(PREFUSED_ENABLED_KEY, true);
        PREFUSED_CHANCE = builder
                .comment("Per-entry chance for a GLT gun to roll PF instead of UF (0.02 = 2%). Allowed range 0.0..1.0.")
                .defineInRange(PREFUSED_CHANCE_KEY, 0.02, 0.0, 1.0);
        PREFUSED_MARKER_PREFIX = builder
                .comment("Prefix for PF serials and markers. Default is \"PF-\".")
                .define(PREFUSED_MARKER_PREFIX_KEY, "PF-");
        PREFUSED_NAME_SUFFIX = builder
                .comment("Short tier label for PF display. Default is \"PF\".")
                .define(PREFUSED_NAME_SUFFIX_KEY, "PF");
        PREFUSED_MAX_FUSION_CAP = builder
                .comment("Maximum PF fusion cap reachable with dragon heads. Base cap is 3; allowed range 3..64; default 7.")
                .defineInRange(PREFUSED_MAX_FUSION_CAP_KEY, 7, 3, 64);
        PREFUSED_DRAGON_HEAD_XP_COST = builder
                .comment("XP level cost for one PF dragon-head cap upgrade. Allowed range 1..300; default 39.")
                .defineInRange(PREFUSED_DRAGON_HEAD_XP_COST_KEY, 39, 1, 300);
        builder.push("statTargets");
        PF_TARGET_DAMAGE = builder
                .comment("PF baked damage ceiling, per-pellet-total. Allowed range 0.0..500.0; default 75.0.")
                .defineInRange(PF_TARGET_DAMAGE_KEY, 75.0, 0.0, 500.0);
        PF_TARGET_ARMOR_IGNORE = builder
                .comment("PF baked armor-ignore ceiling. Allowed range 0.0..1.0; default 0.95.")
                .defineInRange(PF_TARGET_ARMOR_IGNORE_KEY, 0.95, 0.0, 1.0);
        PF_TARGET_HEADSHOT = builder
                .comment("PF baked headshot multiplier ceiling. Allowed range 0.0..10.0; default 4.0.")
                .defineInRange(PF_TARGET_HEADSHOT_KEY, 4.0, 0.0, 10.0);
        PF_TARGET_PIERCE = builder
                .comment("PF baked pierce ceiling. Allowed range 0.0..20.0; default 5.0.")
                .defineInRange(PF_TARGET_PIERCE_KEY, 5.0, 0.0, 20.0);
        PF_TARGET_AMMO_SPEED = builder
                .comment("PF baked ammo velocity ceiling in m/s. Allowed range 0.0..100000.0; default 1200.0.")
                .defineInRange(PF_TARGET_AMMO_SPEED_KEY, 1200.0, 0.0, 100000.0);
        builder.pop();
        builder.push("pfStatCurve");
        PF_CURVE_BASE_CAP_SHARE = builder
                .comment("Blend weight between gun-type base quality and caliber/recipe value (0.65 default). Allowed range 0.0..1.0.")
                .defineInRange(PF_CURVE_BASE_CAP_SHARE_KEY, 0.65, 0.0, 1.0);
        PF_CURVE_EXPONENT = builder
                .comment("Curve attenuation exponent for PF baked stat quality. Allowed range 0.1..5.0; default 1.2.")
                .defineInRange(PF_CURVE_EXPONENT_KEY, 1.2, 0.1, 5.0);
        PF_CURVE_GUARANTEED_SHARE = builder
                .comment("Guaranteed base share applied to the PF level-one curve. Allowed range 0.0..1.0; default 0.3.")
                .defineInRange(PF_CURVE_GUARANTEED_SHARE_KEY, 0.3, 0.0, 1.0);
        builder.pop();
        builder.pop();

        SPEC = builder.build();
    }

    private Config() {
    }

    public static boolean isAmmoCapacityBonusEnabled() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return false;
        }
        return ENABLE_AMMO_CAPACITY_BONUS.get();
    }

    public static int getMaxAmmoCapacityBonus() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return 0;
        }
        return MAX_AMMO_CAPACITY_BONUS.get();
    }

    public static boolean isMagazineCapacityBonusEnabled() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return false;
        }
        return ENABLE_MAGAZINE_CAPACITY_BONUS.get();
    }

    public static double getMaxMagazineCapacityBonusPercent() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return 0.0;
        }
        return MAX_MAGAZINE_CAPACITY_BONUS_PERCENT.get();
    }

    public static boolean isMagazineTierOverrideEnabled() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return false;
        }
        return ENABLE_MAGAZINE_TIER_OVERRIDE.get();
    }

    public static int getMaxMagazineTierOverride() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return 0;
        }
        return MAX_MAGAZINE_TIER_OVERRIDE.get();
    }

    public static boolean isImmutableStatBonusEnabled() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return false;
        }
        return ENABLE_IMMUTABLE_STAT_BONUS.get();
    }

    public static double getMaxReloadTimeReduction() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return 0.0;
        }
        return MAX_RELOAD_TIME_REDUCTION.get();
    }

    public static double getMaxBoltTimeReduction() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return 0.0;
        }
        return MAX_BOLT_TIME_REDUCTION.get();
    }

    public static double getMaxSprintTimeReduction() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return 0.0;
        }
        return MAX_SPRINT_TIME_REDUCTION.get();
    }

    public static double getMaxDrawTimeReduction() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return 0.0;
        }
        return MAX_DRAW_TIME_REDUCTION.get();
    }

    public static boolean isTierConfigLoaded() {
        return SPEC != null && SPEC.isLoaded();
    }

    public static boolean isUnfusedGunsEnabled() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return false;
        }
        return UNFUSED_ENABLED.get();
    }

    public static UFStatRecord getUnfusedStatBonuses() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return UFStatRecord.DEFAULTS;
        }
        return new UFStatRecord(
                UF_STAT_DAMAGE.get(),
                UF_STAT_ARMOR_IGNORE.get(),
                UF_STAT_HEADSHOT.get(),
                UF_STAT_PIERCE.get(),
                UF_STAT_AMMO_SPEED.get()
        );
    }

    public static String getUnfusedMarkerPrefix() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return "UF-";
        }
        return sanitizeLabel(UNFUSED_MARKER_PREFIX.get(), "UF-");
    }

    public static String getUnfusedNameSuffix() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return "UF";
        }
        return sanitizeLabel(UNFUSED_NAME_SUFFIX.get(), "UF");
    }

    public static boolean isPrefusedGunsEnabled() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return false;
        }
        return PREFUSED_ENABLED.get();
    }

    public static double getPrefusedChance() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return 0.0;
        }
        return PREFUSED_CHANCE.get();
    }

    public static String getPrefusedMarkerPrefix() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return "PF-";
        }
        return sanitizeLabel(PREFUSED_MARKER_PREFIX.get(), "PF-");
    }

    public static String getPrefusedNameSuffix() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return "PF";
        }
        return sanitizeLabel(PREFUSED_NAME_SUFFIX.get(), "PF");
    }

    public static int getPrefusedMaxFusionCap() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return 7;
        }
        return PREFUSED_MAX_FUSION_CAP.get();
    }

    public static int getPrefusedDragonHeadXpCost() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return 39;
        }
        return PREFUSED_DRAGON_HEAD_XP_COST.get();
    }

    public static PFStatRecord getPrefusedStatTargets() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return PFStatRecord.DEFAULTS;
        }
        return new PFStatRecord(
                PF_TARGET_DAMAGE.get(),
                PF_TARGET_ARMOR_IGNORE.get(),
                PF_TARGET_HEADSHOT.get(),
                PF_TARGET_PIERCE.get(),
                PF_TARGET_AMMO_SPEED.get()
        );
    }

    public static PfStatCurve getPfStatCurve() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return PfStatCurve.DEFAULTS;
        }
        return new PfStatCurve(
                PF_CURVE_BASE_CAP_SHARE.get(),
                PF_CURVE_EXPONENT.get(),
                PF_CURVE_GUARANTEED_SHARE.get()
        );
    }

    private static String sanitizeLabel(String value, String fallback) {
        if (value == null || value.isEmpty() || value.length() > 16) {
            return fallback;
        }
        return value;
    }
}

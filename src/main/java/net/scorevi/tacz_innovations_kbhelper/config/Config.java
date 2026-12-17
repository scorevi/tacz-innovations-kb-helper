package net.scorevi.tacz_innovations_kbhelper.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {

    public static final String ENABLE_AMMO_CAPACITY_BONUS_KEY = "enableAmmoCapacityBonus";
    public static final String MAX_AMMO_CAPACITY_BONUS_KEY = "maxAmmoCapacityBonus";
    public static final String ENABLE_MAGAZINE_CAPACITY_BONUS_KEY = "enableMagazineCapacityBonus";
    public static final String MAX_MAGAZINE_CAPACITY_BONUS_PERCENT_KEY = "maxMagazineCapacityBonusPercent";
    public static final String ENABLE_MAGAZINE_TIER_OVERRIDE_KEY = "enableMagazineTierOverride";
    public static final String MAX_MAGAZINE_TIER_OVERRIDE_KEY = "maxMagazineTierOverride";

    public static final ModConfigSpec.BooleanValue ENABLE_AMMO_CAPACITY_BONUS;
    public static final ModConfigSpec.IntValue MAX_AMMO_CAPACITY_BONUS;
    public static final ModConfigSpec.BooleanValue ENABLE_MAGAZINE_CAPACITY_BONUS;
    public static final ModConfigSpec.DoubleValue MAX_MAGAZINE_CAPACITY_BONUS_PERCENT;
    public static final ModConfigSpec.BooleanValue ENABLE_MAGAZINE_TIER_OVERRIDE;
    public static final ModConfigSpec.IntValue MAX_MAGAZINE_TIER_OVERRIDE;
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
}

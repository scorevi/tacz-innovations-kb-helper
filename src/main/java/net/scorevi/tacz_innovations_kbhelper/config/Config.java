package net.scorevi.tacz_innovations_kbhelper.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {

    public static final String ENABLE_AMMO_CAPACITY_BONUS_KEY = "enableAmmoCapacityBonus";
    public static final String MAX_AMMO_CAPACITY_BONUS_KEY = "maxAmmoCapacityBonus";

    public static final ModConfigSpec.BooleanValue ENABLE_AMMO_CAPACITY_BONUS;
    public static final ModConfigSpec.IntValue MAX_AMMO_CAPACITY_BONUS;
    public static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        ENABLE_AMMO_CAPACITY_BONUS = builder
                .comment("Enables the read-only Kitbash.Ext AmmoCapacityBonus effect on gun magazine capacity.")
                .comment("When disabled, TaCZ ammo capacity calculations pass through unchanged.")
                .define(ENABLE_AMMO_CAPACITY_BONUS_KEY, true);
        MAX_AMMO_CAPACITY_BONUS = builder
                .comment("Maximum AmmoCapacityBonus applied to a single gun. Values above this are clamped.")
                .comment("Set to 0 to disable the bonus effect. Conservative default is 64; allowed range is 0..10000.")
                .defineInRange(MAX_AMMO_CAPACITY_BONUS_KEY, 64, 0, 10000);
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
}

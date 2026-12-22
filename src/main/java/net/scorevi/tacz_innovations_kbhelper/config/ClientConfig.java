package net.scorevi.tacz_innovations_kbhelper.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.scorevi.tacz_innovations_kbhelper.core.HudPalette;

public final class ClientConfig {

    public static final String ENABLE_HUD_READABILITY_TWEAKS_KEY = "enableReadabilityTweaks";
    public static final String HUD_FORCE_TEXT_SHADOW_KEY = "forceTextShadow";
    public static final String HUD_DRAW_BACKDROP_KEY = "drawBackdrop";
    public static final String HUD_BACKDROP_COLOR_KEY = "backdropColor";
    public static final String HUD_CURRENT_AMMO_COLOR_KEY = "currentAmmoColor";
    public static final String HUD_LOW_AMMO_COLOR_KEY = "lowAmmoColor";
    public static final String HUD_INVENTORY_AMMO_COLOR_KEY = "inventoryAmmoColor";
    public static final String HUD_DUMMY_AMMO_COLOR_KEY = "dummyAmmoColor";
    public static final String HUD_RESERVE_AMMO_COLOR_KEY = "reserveAmmoColor";
    public static final String HUD_SEPARATOR_COLOR_KEY = "separatorColor";

    public static final ModConfigSpec.BooleanValue ENABLE_HUD_READABILITY_TWEAKS;
    public static final ModConfigSpec.BooleanValue HUD_FORCE_TEXT_SHADOW;
    public static final ModConfigSpec.BooleanValue HUD_DRAW_BACKDROP;
    public static final ModConfigSpec.ConfigValue<String> HUD_BACKDROP_COLOR;
    public static final ModConfigSpec.ConfigValue<String> HUD_CURRENT_AMMO_COLOR;
    public static final ModConfigSpec.ConfigValue<String> HUD_LOW_AMMO_COLOR;
    public static final ModConfigSpec.ConfigValue<String> HUD_INVENTORY_AMMO_COLOR;
    public static final ModConfigSpec.ConfigValue<String> HUD_DUMMY_AMMO_COLOR;
    public static final ModConfigSpec.ConfigValue<String> HUD_RESERVE_AMMO_COLOR;
    public static final ModConfigSpec.ConfigValue<String> HUD_SEPARATOR_COLOR;

    public static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("hud");
        ENABLE_HUD_READABILITY_TWEAKS = builder
                .comment("Enables client-side readability tweaks for TaCZ's gun ammo HUD (text shadow, optional backdrop, and color overrides).")
                .comment("Client-only visual change; does not alter game data or TaCZ config. Default is false.")
                .comment("Restart the game after editing this client config for changes to take effect.")
                .define(ENABLE_HUD_READABILITY_TWEAKS_KEY, false);
        HUD_FORCE_TEXT_SHADOW = builder
                .comment("Forces a drop shadow behind the current-ammo and reserve-ammo numbers.")
                .comment("TaCZ draws these numbers without a shadow, which makes them hard to read on bright backgrounds.")
                .comment("Restart the game after editing this client config for changes to take effect.")
                .define(HUD_FORCE_TEXT_SHADOW_KEY, true);
        HUD_DRAW_BACKDROP = builder
                .comment("Draws a translucent dark panel behind the bottom-right gun HUD for contrast.")
                .comment("Restart the game after editing this client config for changes to take effect.")
                .define(HUD_DRAW_BACKDROP_KEY, true);
        HUD_BACKDROP_COLOR = builder
                .comment("Color of the HUD backdrop panel. Format: #RRGGBB (opaque) or #AARRGGBB (with alpha).")
                .comment("Default is #80000000 (50% black).")
                .comment("Restart the game after editing this client config for changes to take effect.")
                .define(HUD_BACKDROP_COLOR_KEY, "#80000000");
        HUD_CURRENT_AMMO_COLOR = builder
                .comment("Color override for the normal current-ammo number. Format: #RRGGBB or #AARRGGBB.")
                .comment("Default is #FFFFFF. Empty or invalid values fall back to the default.")
                .comment("Restart the game after editing this client config for changes to take effect.")
                .define(HUD_CURRENT_AMMO_COLOR_KEY, "#FFFFFF");
        HUD_LOW_AMMO_COLOR = builder
                .comment("Color override for the low-ammo / overheated current-ammo number. Format: #RRGGBB or #AARRGGBB.")
                .comment("Default is #FF5555. Empty or invalid values fall back to the default.")
                .comment("Restart the game after editing this client config for changes to take effect.")
                .define(HUD_LOW_AMMO_COLOR_KEY, "#FF5555");
        HUD_INVENTORY_AMMO_COLOR = builder
                .comment("Color override for the current-ammo number of inventory-ammo guns. Format: #RRGGBB or #AARRGGBB.")
                .comment("Default is #FFFF55. Empty or invalid values fall back to the default.")
                .comment("Restart the game after editing this client config for changes to take effect.")
                .define(HUD_INVENTORY_AMMO_COLOR_KEY, "#FFFF55");
        HUD_DUMMY_AMMO_COLOR = builder
                .comment("Color override for the dummy-ammo indicator color used by TaCZ. Format: #RRGGBB or #AARRGGBB.")
                .comment("Default is #55FFFF. Empty or invalid values fall back to the default.")
                .comment("Restart the game after editing this client config for changes to take effect.")
                .define(HUD_DUMMY_AMMO_COLOR_KEY, "#55FFFF");
        HUD_RESERVE_AMMO_COLOR = builder
                .comment("Color override for the reserve-ammo number. Format: #RRGGBB or #AARRGGBB.")
                .comment("Default is #AAAAAA. Empty or invalid values fall back to the default.")
                .comment("Restart the game after editing this client config for changes to take effect.")
                .define(HUD_RESERVE_AMMO_COLOR_KEY, "#AAAAAA");
        HUD_SEPARATOR_COLOR = builder
                .comment("Color override for the vertical separator line between the gun icon and ammo numbers. Format: #RRGGBB or #AARRGGBB.")
                .comment("Default is #FFFFFF. Empty or invalid values fall back to the default.")
                .comment("Restart the game after editing this client config for changes to take effect.")
                .define(HUD_SEPARATOR_COLOR_KEY, "#FFFFFF");
        builder.pop();
        SPEC = builder.build();
    }

    private ClientConfig() {
    }

    public static boolean isHudReadabilityTweaksEnabled() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return false;
        }
        return ENABLE_HUD_READABILITY_TWEAKS.get();
    }

    public static boolean isHudForceTextShadowEnabled() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return false;
        }
        return HUD_FORCE_TEXT_SHADOW.get();
    }

    public static boolean isHudBackdropEnabled() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return false;
        }
        return HUD_DRAW_BACKDROP.get();
    }

    public static int getHudBackdropColor() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return HudPalette.DEFAULT_BACKDROP_COLOR;
        }
        return HudPalette.parseColorOrDefault(HUD_BACKDROP_COLOR.get(), HudPalette.DEFAULT_BACKDROP_COLOR);
    }

    public static int getHudCurrentAmmoColor() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return HudPalette.DEFAULT_CURRENT_AMMO_COLOR;
        }
        return HudPalette.parseColorOrDefault(HUD_CURRENT_AMMO_COLOR.get(), HudPalette.DEFAULT_CURRENT_AMMO_COLOR);
    }

    public static int getHudLowAmmoColor() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return HudPalette.DEFAULT_LOW_AMMO_COLOR;
        }
        return HudPalette.parseColorOrDefault(HUD_LOW_AMMO_COLOR.get(), HudPalette.DEFAULT_LOW_AMMO_COLOR);
    }

    public static int getHudInventoryAmmoColor() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return HudPalette.DEFAULT_INVENTORY_AMMO_COLOR;
        }
        return HudPalette.parseColorOrDefault(HUD_INVENTORY_AMMO_COLOR.get(), HudPalette.DEFAULT_INVENTORY_AMMO_COLOR);
    }

    public static int getHudDummyAmmoColor() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return HudPalette.DEFAULT_DUMMY_AMMO_COLOR;
        }
        return HudPalette.parseColorOrDefault(HUD_DUMMY_AMMO_COLOR.get(), HudPalette.DEFAULT_DUMMY_AMMO_COLOR);
    }

    public static int getHudReserveAmmoColor() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return HudPalette.DEFAULT_RESERVE_AMMO_COLOR;
        }
        return HudPalette.parseColorOrDefault(HUD_RESERVE_AMMO_COLOR.get(), HudPalette.DEFAULT_RESERVE_AMMO_COLOR);
    }

    public static int getHudSeparatorColor() {
        if (SPEC == null || !SPEC.isLoaded()) {
            return HudPalette.DEFAULT_SEPARATOR_COLOR;
        }
        return HudPalette.parseColorOrDefault(HUD_SEPARATOR_COLOR.get(), HudPalette.DEFAULT_SEPARATOR_COLOR);
    }
}

package net.scorevi.tacz_innovations_kbhelper.config;

import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.scorevi.tacz_innovations_kbhelper.core.HudClientConfigParser;
import net.scorevi.tacz_innovations_kbhelper.core.HudPalette;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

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

    private static final String CLIENT_CONFIG_FILE_NAME = "tacz_innovations_kbhelper-client.toml";
    private static final String LIVE_RELOAD_NOTE =
            "Changes take effect live while the game is running (picked up within about a second of saving this file).";
    private static final long CONFIG_CHECK_INTERVAL_MS = 500L;

    private static volatile HudClientConfigParser.Values liveValues;
    private static volatile long lastCheckedAtMs;
    private static volatile long lastObservedModifiedAtMs = -1L;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        ENABLE_HUD_READABILITY_TWEAKS = builder
                .comment("HUD readability tweaks: enables client-side readability tweaks for TaCZ's gun ammo HUD (text shadow, optional backdrop, and color overrides).")
                .comment("Client-only visual change; does not alter game data or TaCZ config. Default is false.")
                .comment(LIVE_RELOAD_NOTE)
                .define(ENABLE_HUD_READABILITY_TWEAKS_KEY, false);
        HUD_FORCE_TEXT_SHADOW = builder
                .comment("HUD tweak: forces a drop shadow behind the current-ammo and reserve-ammo numbers.")
                .comment("TaCZ draws these numbers without a shadow, which makes them hard to read on bright backgrounds.")
                .comment(LIVE_RELOAD_NOTE)
                .define(HUD_FORCE_TEXT_SHADOW_KEY, true);
        HUD_DRAW_BACKDROP = builder
                .comment("HUD tweak: draws a translucent dark panel behind the bottom-right gun HUD for contrast.")
                .comment(LIVE_RELOAD_NOTE)
                .define(HUD_DRAW_BACKDROP_KEY, true);
        HUD_BACKDROP_COLOR = builder
                .comment("HUD tweak: color of the HUD backdrop panel. Format: #RRGGBB (opaque) or #AARRGGBB (with alpha).")
                .comment("Default is #80000000 (50% black).")
                .comment(LIVE_RELOAD_NOTE)
                .define(HUD_BACKDROP_COLOR_KEY, "#80000000");
        HUD_CURRENT_AMMO_COLOR = builder
                .comment("HUD tweak: color override for the normal current-ammo number. Format: #RRGGBB or #AARRGGBB.")
                .comment("Default is #FFFFFF. Empty or invalid values fall back to the default.")
                .comment(LIVE_RELOAD_NOTE)
                .define(HUD_CURRENT_AMMO_COLOR_KEY, "#FFFFFF");
        HUD_LOW_AMMO_COLOR = builder
                .comment("HUD tweak: color override for the low-ammo / overheated current-ammo number. Format: #RRGGBB or #AARRGGBB.")
                .comment("Default is #FF5555. Empty or invalid values fall back to the default.")
                .comment(LIVE_RELOAD_NOTE)
                .define(HUD_LOW_AMMO_COLOR_KEY, "#FF5555");
        HUD_INVENTORY_AMMO_COLOR = builder
                .comment("HUD tweak: color override for the current-ammo number of inventory-ammo guns. Format: #RRGGBB or #AARRGGBB.")
                .comment("Default is #FFFF55. Empty or invalid values fall back to the default.")
                .comment(LIVE_RELOAD_NOTE)
                .define(HUD_INVENTORY_AMMO_COLOR_KEY, "#FFFF55");
        HUD_DUMMY_AMMO_COLOR = builder
                .comment("HUD tweak: color override for the dummy-ammo indicator color used by TaCZ. Format: #RRGGBB or #AARRGGBB.")
                .comment("Default is #55FFFF. Empty or invalid values fall back to the default.")
                .comment(LIVE_RELOAD_NOTE)
                .define(HUD_DUMMY_AMMO_COLOR_KEY, "#55FFFF");
        HUD_RESERVE_AMMO_COLOR = builder
                .comment("HUD tweak: color override for the reserve-ammo number. Format: #RRGGBB or #AARRGGBB.")
                .comment("Default is #AAAAAA. Empty or invalid values fall back to the default.")
                .comment(LIVE_RELOAD_NOTE)
                .define(HUD_RESERVE_AMMO_COLOR_KEY, "#AAAAAA");
        HUD_SEPARATOR_COLOR = builder
                .comment("HUD tweak: color override for the vertical separator line between the gun icon and ammo numbers. Format: #RRGGBB or #AARRGGBB.")
                .comment("Default is #FFFFFF. Empty or invalid values fall back to the default.")
                .comment(LIVE_RELOAD_NOTE)
                .define(HUD_SEPARATOR_COLOR_KEY, "#FFFFFF");
        SPEC = builder.build();
    }

    private ClientConfig() {
    }

    private static void refreshLiveValuesIfNeeded() {
        long now = System.currentTimeMillis();
        if (now - lastCheckedAtMs < CONFIG_CHECK_INTERVAL_MS) {
            return;
        }
        lastCheckedAtMs = now;
        try {
            Path path = FMLPaths.CONFIGDIR.get().resolve(CLIENT_CONFIG_FILE_NAME);
            if (!Files.isRegularFile(path)) {
                liveValues = null;
                lastObservedModifiedAtMs = -1L;
                return;
            }
            long modified = Files.getLastModifiedTime(path).toMillis();
            if (modified == lastObservedModifiedAtMs && liveValues != null) {
                return;
            }
            HudClientConfigParser.Values parsed = HudClientConfigParser.parse(
                    Files.readString(path, StandardCharsets.UTF_8));
            if (parsed != null) {
                liveValues = parsed;
                lastObservedModifiedAtMs = modified;
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean isHudReadabilityTweaksEnabled() {
        refreshLiveValuesIfNeeded();
        HudClientConfigParser.Values live = liveValues;
        if (live != null) {
            Boolean value = live.enableReadabilityTweaks();
            return value != null ? value : false;
        }
        if (SPEC == null || !SPEC.isLoaded()) {
            return false;
        }
        return ENABLE_HUD_READABILITY_TWEAKS.get();
    }

    public static boolean isHudForceTextShadowEnabled() {
        refreshLiveValuesIfNeeded();
        HudClientConfigParser.Values live = liveValues;
        if (live != null) {
            Boolean value = live.forceTextShadow();
            return value != null ? value : true;
        }
        if (SPEC == null || !SPEC.isLoaded()) {
            return false;
        }
        return HUD_FORCE_TEXT_SHADOW.get();
    }

    public static boolean isHudBackdropEnabled() {
        refreshLiveValuesIfNeeded();
        HudClientConfigParser.Values live = liveValues;
        if (live != null) {
            Boolean value = live.drawBackdrop();
            return value != null ? value : true;
        }
        if (SPEC == null || !SPEC.isLoaded()) {
            return false;
        }
        return HUD_DRAW_BACKDROP.get();
    }

    public static int getHudBackdropColor() {
        return getLiveColor(HUD_BACKDROP_COLOR, HudPalette.DEFAULT_BACKDROP_COLOR, live -> live.backdropColor());
    }

    public static int getHudCurrentAmmoColor() {
        return getLiveColor(HUD_CURRENT_AMMO_COLOR, HudPalette.DEFAULT_CURRENT_AMMO_COLOR,
                HudClientConfigParser.Values::currentAmmoColor);
    }

    public static int getHudLowAmmoColor() {
        return getLiveColor(HUD_LOW_AMMO_COLOR, HudPalette.DEFAULT_LOW_AMMO_COLOR,
                HudClientConfigParser.Values::lowAmmoColor);
    }

    public static int getHudInventoryAmmoColor() {
        return getLiveColor(HUD_INVENTORY_AMMO_COLOR, HudPalette.DEFAULT_INVENTORY_AMMO_COLOR,
                HudClientConfigParser.Values::inventoryAmmoColor);
    }

    public static int getHudDummyAmmoColor() {
        return getLiveColor(HUD_DUMMY_AMMO_COLOR, HudPalette.DEFAULT_DUMMY_AMMO_COLOR,
                HudClientConfigParser.Values::dummyAmmoColor);
    }

    public static int getHudReserveAmmoColor() {
        return getLiveColor(HUD_RESERVE_AMMO_COLOR, HudPalette.DEFAULT_RESERVE_AMMO_COLOR,
                HudClientConfigParser.Values::reserveAmmoColor);
    }

    public static int getHudSeparatorColor() {
        return getLiveColor(HUD_SEPARATOR_COLOR, HudPalette.DEFAULT_SEPARATOR_COLOR,
                HudClientConfigParser.Values::separatorColor);
    }

    private static int getLiveColor(ModConfigSpec.ConfigValue<String> specValue, int defaultColor,
                                    java.util.function.Function<HudClientConfigParser.Values, String> extractor) {
        refreshLiveValuesIfNeeded();
        HudClientConfigParser.Values live = liveValues;
        if (live != null) {
            String raw = extractor.apply(live);
            return raw != null ? HudPalette.parseColorOrDefault(raw, defaultColor) : defaultColor;
        }
        if (SPEC == null || !SPEC.isLoaded()) {
            return defaultColor;
        }
        return HudPalette.parseColorOrDefault(specValue.get(), defaultColor);
    }
}

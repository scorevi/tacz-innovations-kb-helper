package net.scorevi.tacz_innovations_kbhelper.config;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.scorevi.tacz_innovations_kbhelper.core.GltSlotBorderStyle;
import net.scorevi.tacz_innovations_kbhelper.core.HudClientConfigParser;
import net.scorevi.tacz_innovations_kbhelper.core.HudConfigTomlUpdater;
import net.scorevi.tacz_innovations_kbhelper.core.HudPalette;
import org.slf4j.Logger;

import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.atomic.AtomicBoolean;

public final class ClientConfig {

    public static final String ENABLE_HUD_READABILITY_TWEAKS_KEY = "enableReadabilityTweaks";
    public static final String REBASE_REFIT_DIAGRAM_DELTAS_KEY = "rebaseRefitDiagramDeltas";
    public static final String HUD_FORCE_TEXT_SHADOW_KEY = "forceTextShadow";
    public static final String HUD_DRAW_BACKDROP_KEY = "drawBackdrop";
    public static final String HUD_BACKDROP_COLOR_KEY = "backdropColor";
    public static final String HUD_CURRENT_AMMO_COLOR_KEY = "currentAmmoColor";
    public static final String HUD_LOW_AMMO_COLOR_KEY = "lowAmmoColor";
    public static final String HUD_INVENTORY_AMMO_COLOR_KEY = "inventoryAmmoColor";
    public static final String HUD_DUMMY_AMMO_COLOR_KEY = "dummyAmmoColor";
    public static final String HUD_RESERVE_AMMO_COLOR_KEY = "reserveAmmoColor";
    public static final String HUD_SEPARATOR_COLOR_KEY = "separatorColor";
    public static final String GLT_SLOT_BORDER_ENABLED_KEY = "gltSlotBorderEnabled";
    public static final String GLT_UF_GUN_BORDER_COLOR_KEY = "gltUfGunBorderColor";
    public static final String GLT_PF_GUN_BORDER_COLOR_KEY = "gltPfGunBorderColor";
    public static final String GLT_UF_ATTACHMENT_BORDER_COLOR_KEY = "gltUfAttachmentBorderColor";
    public static final String GLT_PF_ATTACHMENT_BORDER_COLOR_KEY = "gltPfAttachmentBorderColor";
    public static final String GLT_SLOT_BORDER_THICKNESS_KEY = "gltSlotBorderThickness";

    public static final ModConfigSpec.BooleanValue ENABLE_HUD_READABILITY_TWEAKS;
    public static final ModConfigSpec.BooleanValue REBASE_REFIT_DIAGRAM_DELTAS;
    public static final ModConfigSpec.BooleanValue HUD_FORCE_TEXT_SHADOW;
    public static final ModConfigSpec.BooleanValue HUD_DRAW_BACKDROP;
    public static final ModConfigSpec.ConfigValue<String> HUD_BACKDROP_COLOR;
    public static final ModConfigSpec.ConfigValue<String> HUD_CURRENT_AMMO_COLOR;
    public static final ModConfigSpec.ConfigValue<String> HUD_LOW_AMMO_COLOR;
    public static final ModConfigSpec.ConfigValue<String> HUD_INVENTORY_AMMO_COLOR;
    public static final ModConfigSpec.ConfigValue<String> HUD_DUMMY_AMMO_COLOR;
    public static final ModConfigSpec.ConfigValue<String> HUD_RESERVE_AMMO_COLOR;
    public static final ModConfigSpec.ConfigValue<String> HUD_SEPARATOR_COLOR;
    public static final ModConfigSpec.BooleanValue GLT_SLOT_BORDER_ENABLED;
    public static final ModConfigSpec.ConfigValue<String> GLT_UF_GUN_BORDER_COLOR;
    public static final ModConfigSpec.ConfigValue<String> GLT_PF_GUN_BORDER_COLOR;
    public static final ModConfigSpec.ConfigValue<String> GLT_UF_ATTACHMENT_BORDER_COLOR;
    public static final ModConfigSpec.ConfigValue<String> GLT_PF_ATTACHMENT_BORDER_COLOR;
    public static final ModConfigSpec.IntValue GLT_SLOT_BORDER_THICKNESS;

    public static final ModConfigSpec SPEC;

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final AtomicBoolean LIVE_READ_WARNED = new AtomicBoolean();
    private static final AtomicBoolean LIVE_WRITE_WARNED = new AtomicBoolean();

    private static final String CLIENT_CONFIG_FILE_NAME = "tacz_innovations_kbhelper-client.toml";
    private static final String LIVE_RELOAD_NOTE =
            "Changes take effect live while the game is running (picked up within about a second of saving this file).";
    private static final long CONFIG_CHECK_INTERVAL_MS = 500L;

    private static volatile HudClientConfigParser.Values liveValues;
    private static volatile long lastCheckedAtMs;
    private static volatile long lastObservedModifiedAtMs = -1L;
    private static volatile long lastObservedSize = -1L;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        ENABLE_HUD_READABILITY_TWEAKS = builder
                .comment("HUD readability tweaks: enables client-side readability tweaks for TaCZ's gun ammo HUD (text shadow, optional backdrop, and color overrides).")
                .comment("Client-only visual change; does not alter game data or TaCZ config. Default is false.")
                .comment(LIVE_RELOAD_NOTE)
                .define(ENABLE_HUD_READABILITY_TWEAKS_KEY, false);
        REBASE_REFIT_DIAGRAM_DELTAS = builder
                .comment("Refit diagram: shows the gun total without Kitbash bonuses as the base bar, and shows only the Kitbash fusion/tier change as the delta.")
                .comment("Client-only display change; does not alter gun stats or game data. Default is false.")
                .comment(LIVE_RELOAD_NOTE)
                .define(REBASE_REFIT_DIAGRAM_DELTAS_KEY, false);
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
        GLT_SLOT_BORDER_ENABLED = builder
                .comment("Slot borders: draws a colored border around container/inventory slots and the HUD hotbar for tiered loot guns or attachments.")
                .comment("Client-only visual change; does not alter game data. Default is false.")
                .comment(LIVE_RELOAD_NOTE)
                .define(GLT_SLOT_BORDER_ENABLED_KEY, false);
        GLT_UF_GUN_BORDER_COLOR = builder
                .comment("Slot borders: color for UF gun slots. Format: #RRGGBB or #AARRGGBB. Default is #FF55FFFF (aqua).")
                .comment(LIVE_RELOAD_NOTE)
                .define(GLT_UF_GUN_BORDER_COLOR_KEY, "#FF55FFFF");
        GLT_PF_GUN_BORDER_COLOR = builder
                .comment("Slot borders: color for PF gun slots. Format: #RRGGBB or #AARRGGBB. Default is #FFFF55FF (light purple).")
                .comment(LIVE_RELOAD_NOTE)
                .define(GLT_PF_GUN_BORDER_COLOR_KEY, "#FFFF55FF");
        GLT_UF_ATTACHMENT_BORDER_COLOR = builder
                .comment("Slot borders: color for A-UF attachment slots. Format: #RRGGBB or #AARRGGBB. Default is #FF00AAAA (dark aqua).")
                .comment(LIVE_RELOAD_NOTE)
                .define(GLT_UF_ATTACHMENT_BORDER_COLOR_KEY, "#FF00AAAA");
        GLT_PF_ATTACHMENT_BORDER_COLOR = builder
                .comment("Slot borders: color for A-PF attachment slots. Format: #RRGGBB or #AARRGGBB. Default is #FFAA00AA (dark purple).")
                .comment(LIVE_RELOAD_NOTE)
                .define(GLT_PF_ATTACHMENT_BORDER_COLOR_KEY, "#FFAA00AA");
        GLT_SLOT_BORDER_THICKNESS = builder
                .comment("Slot borders: border thickness in pixels, clamped to 1..4. Default is 1.")
                .comment(LIVE_RELOAD_NOTE)
                .defineInRange(GLT_SLOT_BORDER_THICKNESS_KEY,
                        GltSlotBorderStyle.DEFAULT_THICKNESS,
                        GltSlotBorderStyle.MIN_THICKNESS,
                        GltSlotBorderStyle.MAX_THICKNESS);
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
                lastObservedModifiedAtMs = -1L;
                lastObservedSize = -1L;
                return;
            }
            long modified = Files.getLastModifiedTime(path).toMillis();
            long size = Files.size(path);
            if (modified == lastObservedModifiedAtMs
                    && size == lastObservedSize
                    && liveValues != null) {
                return;
            }
            HudClientConfigParser.Values parsed = HudClientConfigParser.parse(
                    Files.readString(path, StandardCharsets.UTF_8));
            if (parsed != null) {
                liveValues = parsed.mergeWith(liveValues);
                lastObservedModifiedAtMs = modified;
                lastObservedSize = size;
            }
        } catch (Throwable error) {
            if (LIVE_READ_WARNED.compareAndSet(false, true)) {
                LOGGER.warn("KB Helper client config live reload failed; keeping the last valid values.", error);
            }
        }
    }

    public static boolean isHudReadabilityTweaksEnabled() {
        refreshLiveValuesIfNeeded();
        HudClientConfigParser.Values live = liveValues;
        if (live != null) {
            Boolean value = live.enableReadabilityTweaks();
            if (value != null) {
                return value;
            }
        }
        if (SPEC == null || !SPEC.isLoaded()) {
            return false;
        }
        return ENABLE_HUD_READABILITY_TWEAKS.get();
    }

    public static boolean isRebaseRefitDiagramDeltasEnabled() {
        refreshLiveValuesIfNeeded();
        HudClientConfigParser.Values live = liveValues;
        if (live != null) {
            Boolean value = live.rebaseRefitDiagramDeltas();
            if (value != null) {
                return value;
            }
        }
        if (SPEC == null || !SPEC.isLoaded()) {
            return false;
        }
        return REBASE_REFIT_DIAGRAM_DELTAS.get();
    }

    public static boolean isHudForceTextShadowEnabled() {
        refreshLiveValuesIfNeeded();
        HudClientConfigParser.Values live = liveValues;
        if (live != null) {
            Boolean value = live.forceTextShadow();
            if (value != null) {
                return value;
            }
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
            if (value != null) {
                return value;
            }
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

    public static boolean isGltSlotBorderEnabled() {
        refreshLiveValuesIfNeeded();
        HudClientConfigParser.Values live = liveValues;
        if (live != null) {
            Boolean value = live.gltSlotBorderEnabled();
            if (value != null) {
                return value;
            }
        }
        if (SPEC == null || !SPEC.isLoaded()) {
            return false;
        }
        return GLT_SLOT_BORDER_ENABLED.get();
    }

    public static int getGltUfGunBorderColor() {
        return getLiveColor(GLT_UF_GUN_BORDER_COLOR, HudPalette.DEFAULT_GLT_UF_GUN_BORDER_COLOR,
                HudClientConfigParser.Values::gltUfGunBorderColor);
    }

    public static int getGltPfGunBorderColor() {
        return getLiveColor(GLT_PF_GUN_BORDER_COLOR, HudPalette.DEFAULT_GLT_PF_GUN_BORDER_COLOR,
                HudClientConfigParser.Values::gltPfGunBorderColor);
    }

    public static int getGltUfAttachmentBorderColor() {
        return getLiveColor(GLT_UF_ATTACHMENT_BORDER_COLOR, HudPalette.DEFAULT_GLT_UF_ATTACHMENT_BORDER_COLOR,
                HudClientConfigParser.Values::gltUfAttachmentBorderColor);
    }

    public static int getGltPfAttachmentBorderColor() {
        return getLiveColor(GLT_PF_ATTACHMENT_BORDER_COLOR, HudPalette.DEFAULT_GLT_PF_ATTACHMENT_BORDER_COLOR,
                HudClientConfigParser.Values::gltPfAttachmentBorderColor);
    }

    public static int getGltSlotBorderThickness() {
        refreshLiveValuesIfNeeded();
        HudClientConfigParser.Values live = liveValues;
        if (live != null) {
            Integer value = live.gltSlotBorderThickness();
            if (value != null) {
                return GltSlotBorderStyle.clampThickness(value);
            }
        }
        if (SPEC == null || !SPEC.isLoaded()) {
            return GltSlotBorderStyle.DEFAULT_THICKNESS;
        }
        return GltSlotBorderStyle.clampThickness(GLT_SLOT_BORDER_THICKNESS.get());
    }

    private static int getLiveColor(ModConfigSpec.ConfigValue<String> specValue, int defaultColor,
                                    java.util.function.Function<HudClientConfigParser.Values, String> extractor) {
        refreshLiveValuesIfNeeded();
        HudClientConfigParser.Values live = liveValues;
        if (live != null) {
            String raw = extractor.apply(live);
            if (raw != null) {
                return HudPalette.parseColorOrDefault(raw, defaultColor);
            }
        }
        if (SPEC == null || !SPEC.isLoaded()) {
            return defaultColor;
        }
        return HudPalette.parseColorOrDefault(specValue.get(), defaultColor);
    }

    public static void setHudReadabilityTweaks(boolean enabled) {
        if (writeHudValue(ENABLE_HUD_READABILITY_TWEAKS_KEY, Boolean.toString(enabled))) {
            syncSpecBoolean(ENABLE_HUD_READABILITY_TWEAKS, enabled);
        }
    }

    public static void setRebaseRefitDiagramDeltas(boolean enabled) {
        if (writeHudValue(REBASE_REFIT_DIAGRAM_DELTAS_KEY, Boolean.toString(enabled))) {
            syncSpecBoolean(REBASE_REFIT_DIAGRAM_DELTAS, enabled);
        }
    }

    public static void setHudForceTextShadow(boolean enabled) {
        if (writeHudValue(HUD_FORCE_TEXT_SHADOW_KEY, Boolean.toString(enabled))) {
            syncSpecBoolean(HUD_FORCE_TEXT_SHADOW, enabled);
        }
    }

    public static void setHudDrawBackdrop(boolean enabled) {
        if (writeHudValue(HUD_DRAW_BACKDROP_KEY, Boolean.toString(enabled))) {
            syncSpecBoolean(HUD_DRAW_BACKDROP, enabled);
        }
    }

    public static void setHudBackdropColor(int argb) {
        String hex = String.format("#%08X", argb);
        if (writeHudValue(HUD_BACKDROP_COLOR_KEY, "\"" + hex + "\"")) {
            syncSpecString(HUD_BACKDROP_COLOR, hex);
        }
    }

    public static void setHudCurrentAmmoColor(int rgb) {
        setHudRgbColor(HUD_CURRENT_AMMO_COLOR_KEY, HUD_CURRENT_AMMO_COLOR, rgb);
    }

    public static void setHudLowAmmoColor(int rgb) {
        setHudRgbColor(HUD_LOW_AMMO_COLOR_KEY, HUD_LOW_AMMO_COLOR, rgb);
    }

    public static void setHudInventoryAmmoColor(int rgb) {
        setHudRgbColor(HUD_INVENTORY_AMMO_COLOR_KEY, HUD_INVENTORY_AMMO_COLOR, rgb);
    }

    public static void setHudDummyAmmoColor(int rgb) {
        setHudRgbColor(HUD_DUMMY_AMMO_COLOR_KEY, HUD_DUMMY_AMMO_COLOR, rgb);
    }

    public static void setHudReserveAmmoColor(int rgb) {
        setHudRgbColor(HUD_RESERVE_AMMO_COLOR_KEY, HUD_RESERVE_AMMO_COLOR, rgb);
    }

    public static void setHudSeparatorColor(int rgb) {
        setHudRgbColor(HUD_SEPARATOR_COLOR_KEY, HUD_SEPARATOR_COLOR, rgb);
    }

    public static void setGltSlotBorderEnabled(boolean enabled) {
        if (writeHudValue(GLT_SLOT_BORDER_ENABLED_KEY, Boolean.toString(enabled))) {
            syncSpecBoolean(GLT_SLOT_BORDER_ENABLED, enabled);
        }
    }

    public static void setGltUfGunBorderColor(int argb) {
        setGltArgbColor(GLT_UF_GUN_BORDER_COLOR_KEY, GLT_UF_GUN_BORDER_COLOR, argb);
    }

    public static void setGltPfGunBorderColor(int argb) {
        setGltArgbColor(GLT_PF_GUN_BORDER_COLOR_KEY, GLT_PF_GUN_BORDER_COLOR, argb);
    }

    public static void setGltUfAttachmentBorderColor(int argb) {
        setGltArgbColor(GLT_UF_ATTACHMENT_BORDER_COLOR_KEY, GLT_UF_ATTACHMENT_BORDER_COLOR, argb);
    }

    public static void setGltPfAttachmentBorderColor(int argb) {
        setGltArgbColor(GLT_PF_ATTACHMENT_BORDER_COLOR_KEY, GLT_PF_ATTACHMENT_BORDER_COLOR, argb);
    }

    public static void setGltSlotBorderThickness(int thickness) {
        int clamped = GltSlotBorderStyle.clampThickness(thickness);
        if (writeHudValue(GLT_SLOT_BORDER_THICKNESS_KEY, Integer.toString(clamped))) {
            syncSpecInt(GLT_SLOT_BORDER_THICKNESS, clamped);
        }
    }

    public static void resetHudDefaults() {
        setHudReadabilityTweaks(false);
        setRebaseRefitDiagramDeltas(false);
        setHudForceTextShadow(true);
        setHudDrawBackdrop(true);
        setHudBackdropColor(HudPalette.DEFAULT_BACKDROP_COLOR);
        setHudCurrentAmmoColor(HudPalette.DEFAULT_CURRENT_AMMO_COLOR);
        setHudLowAmmoColor(HudPalette.DEFAULT_LOW_AMMO_COLOR);
        setHudInventoryAmmoColor(HudPalette.DEFAULT_INVENTORY_AMMO_COLOR);
        setHudDummyAmmoColor(HudPalette.DEFAULT_DUMMY_AMMO_COLOR);
        setHudReserveAmmoColor(HudPalette.DEFAULT_RESERVE_AMMO_COLOR);
        setHudSeparatorColor(HudPalette.DEFAULT_SEPARATOR_COLOR);
        setGltSlotBorderEnabled(false);
        setGltUfGunBorderColor(HudPalette.DEFAULT_GLT_UF_GUN_BORDER_COLOR);
        setGltPfGunBorderColor(HudPalette.DEFAULT_GLT_PF_GUN_BORDER_COLOR);
        setGltUfAttachmentBorderColor(HudPalette.DEFAULT_GLT_UF_ATTACHMENT_BORDER_COLOR);
        setGltPfAttachmentBorderColor(HudPalette.DEFAULT_GLT_PF_ATTACHMENT_BORDER_COLOR);
        setGltSlotBorderThickness(GltSlotBorderStyle.DEFAULT_THICKNESS);
    }

    private static void setHudRgbColor(String key, ModConfigSpec.ConfigValue<String> specValue, int rgb) {
        String hex = String.format("#%06X", rgb & 0xFFFFFF);
        if (writeHudValue(key, "\"" + hex + "\"")) {
            syncSpecString(specValue, hex);
        }
    }

    private static void setGltArgbColor(String key, ModConfigSpec.ConfigValue<String> specValue, int argb) {
        String hex = String.format("#%08X", argb);
        if (writeHudValue(key, "\"" + hex + "\"")) {
            syncSpecString(specValue, hex);
        }
    }

    private static boolean writeHudValue(String key, String tomlLiteral) {
        Path tempPath = null;
        try {
            Path path = FMLPaths.CONFIGDIR.get().resolve(CLIENT_CONFIG_FILE_NAME);
            String existing = "";
            if (Files.isRegularFile(path)) {
                existing = Files.readString(path, StandardCharsets.UTF_8);
            }
            if (existing.isEmpty()) {
                existing = buildConfigSnapshot();
            }
            String updated = HudConfigTomlUpdater.setTopLevelValue(existing, key, tomlLiteral);
            // Write to a sibling temp file and move atomically so a crash mid-write cannot
            // truncate the live client config into all-default values.
            tempPath = path.resolveSibling(CLIENT_CONFIG_FILE_NAME + ".tmp");
            Files.writeString(tempPath, updated, StandardCharsets.UTF_8);
            try {
                Files.move(tempPath, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException eAtomic) {
                Files.move(tempPath, path, StandardCopyOption.REPLACE_EXISTING);
            }
            tempPath = null;
            HudClientConfigParser.Values parsed = HudClientConfigParser.parse(updated);
            if (parsed != null) {
                liveValues = parsed.mergeWith(liveValues);
            }
            lastObservedModifiedAtMs = Files.getLastModifiedTime(path).toMillis();
            lastObservedSize = Files.size(path);
            lastCheckedAtMs = System.currentTimeMillis();
            return true;
        } catch (Throwable error) {
            if (LIVE_WRITE_WARNED.compareAndSet(false, true)) {
                LOGGER.warn("KB Helper client config save failed; keeping the last valid values.", error);
            }
            if (tempPath != null) {
                try { Files.deleteIfExists(tempPath); } catch (Throwable ignoredDelete) {
                }
            }
            return false;
        }
    }

    private static void syncSpecBoolean(ModConfigSpec.BooleanValue value, boolean raw) {
        try {
            if (SPEC != null && SPEC.isLoaded()) {
                value.set(raw);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void syncSpecString(ModConfigSpec.ConfigValue<String> value, String raw) {
        try {
            if (SPEC != null && SPEC.isLoaded()) {
                value.set(raw);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void syncSpecInt(ModConfigSpec.IntValue value, int raw) {
        try {
            if (SPEC != null && SPEC.isLoaded()) {
                value.set(raw);
            }
        } catch (Throwable ignored) {
        }
    }

    private static String buildConfigSnapshot() {
        StringBuilder toml = new StringBuilder();
        appendConfigValue(toml, ENABLE_HUD_READABILITY_TWEAKS_KEY, Boolean.toString(isHudReadabilityTweaksEnabled()));
        appendConfigValue(toml, REBASE_REFIT_DIAGRAM_DELTAS_KEY, Boolean.toString(isRebaseRefitDiagramDeltasEnabled()));
        appendConfigValue(toml, HUD_FORCE_TEXT_SHADOW_KEY, Boolean.toString(isHudForceTextShadowEnabled()));
        appendConfigValue(toml, HUD_DRAW_BACKDROP_KEY, Boolean.toString(isHudBackdropEnabled()));
        appendConfigValue(toml, HUD_BACKDROP_COLOR_KEY, quoteHex(getHudBackdropColor()));
        appendConfigValue(toml, HUD_CURRENT_AMMO_COLOR_KEY, quoteHex(getHudCurrentAmmoColor()));
        appendConfigValue(toml, HUD_LOW_AMMO_COLOR_KEY, quoteHex(getHudLowAmmoColor()));
        appendConfigValue(toml, HUD_INVENTORY_AMMO_COLOR_KEY, quoteHex(getHudInventoryAmmoColor()));
        appendConfigValue(toml, HUD_DUMMY_AMMO_COLOR_KEY, quoteHex(getHudDummyAmmoColor()));
        appendConfigValue(toml, HUD_RESERVE_AMMO_COLOR_KEY, quoteHex(getHudReserveAmmoColor()));
        appendConfigValue(toml, HUD_SEPARATOR_COLOR_KEY, quoteHex(getHudSeparatorColor()));
        appendConfigValue(toml, GLT_SLOT_BORDER_ENABLED_KEY, Boolean.toString(isGltSlotBorderEnabled()));
        appendConfigValue(toml, GLT_UF_GUN_BORDER_COLOR_KEY, quoteHex(getGltUfGunBorderColor()));
        appendConfigValue(toml, GLT_PF_GUN_BORDER_COLOR_KEY, quoteHex(getGltPfGunBorderColor()));
        appendConfigValue(toml, GLT_UF_ATTACHMENT_BORDER_COLOR_KEY, quoteHex(getGltUfAttachmentBorderColor()));
        appendConfigValue(toml, GLT_PF_ATTACHMENT_BORDER_COLOR_KEY, quoteHex(getGltPfAttachmentBorderColor()));
        appendConfigValue(toml, GLT_SLOT_BORDER_THICKNESS_KEY, Integer.toString(getGltSlotBorderThickness()));
        return toml.toString();
    }

    private static void appendConfigValue(StringBuilder toml, String key, String literal) {
        toml.append(key).append(" = ").append(literal).append('\n');
    }

    private static String quoteHex(int argb) {
        return "\"" + String.format("#%08X", argb) + "\"";
    }
}

package net.scorevi.tacz_innovations_kbhelper.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public final class ServerConfigEditing {

    private ServerConfigEditing() {
    }

    public static boolean isLoaded() {
        return Config.SPEC != null && Config.SPEC.isLoaded();
    }

    @SuppressWarnings("unchecked")
    public static void setValue(ModConfigSpec.ConfigValue<?> value, Object newValue) {
        if (!isLoaded() || value == null) {
            return;
        }
        Object normalized = ServerConfigValidation.validateAndNormalize(value, newValue);
        try {
            ((ModConfigSpec.ConfigValue<Object>) value).set(normalized);
            value.clearCache();
            value.save();
        } catch (Throwable t) {
            throw new IllegalArgumentException("Could not save config value: " + t.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static void resetAllToDefaults(List<ModConfigSpec.ConfigValue<?>> values) {
        if (!isLoaded() || values == null) {
            return;
        }
        try {
            for (ModConfigSpec.ConfigValue<?> value : values) {
                if (value == null) {
                    continue;
                }
                Object defaultValue = value.getSpec().getDefault();
                ((ModConfigSpec.ConfigValue<Object>) value).set(defaultValue);
                value.clearCache();
            }
            Config.SPEC.save();
        } catch (Throwable ignored) {
        }
    }
}

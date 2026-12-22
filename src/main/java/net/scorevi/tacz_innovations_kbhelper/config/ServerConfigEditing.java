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
        if (!isLoaded()) {
            return;
        }
        Object normalized = ServerConfigValidation.validateAndNormalize(value, newValue);
        ((ModConfigSpec.ConfigValue<Object>) value).set(normalized);
        value.clearCache();
        value.save();
    }

    @SuppressWarnings("unchecked")
    public static void resetAllToDefaults(List<ModConfigSpec.ConfigValue<?>> values) {
        if (!isLoaded()) {
            return;
        }
        for (ModConfigSpec.ConfigValue<?> value : values) {
            Object defaultValue = value.getSpec().getDefault();
            ((ModConfigSpec.ConfigValue<Object>) value).set(defaultValue);
            value.clearCache();
        }
        Config.SPEC.save();
    }
}

package net.scorevi.tacz_innovations_kbhelper.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public final class ServerConfigEditing {

    private static final Logger LOGGER = LoggerFactory.getLogger("tacz_innovations_kbhelper");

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
    public static boolean resetAllToDefaults(List<ModConfigSpec.ConfigValue<?>> values) {
        if (!isLoaded() || values == null) {
            return false;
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
            return true;
        } catch (Throwable t) {
            LOGGER.warn("[tacz_kitbash] Resetting server config defaults failed: {}", t.toString());
            return false;
        }
    }
}

package net.scorevi.tacz_innovations_kbhelper.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.scorevi.tacz_innovations_kbhelper.core.TierLabelRules;

import java.util.List;

public final class ServerConfigValidation {

    private ServerConfigValidation() {
    }

    public static boolean isMarkerPrefixPath(List<String> path) {
        return path != null && !path.isEmpty() && "markerPrefix".equals(path.get(path.size() - 1));
    }

    public static boolean isNameSuffixPath(List<String> path) {
        return path != null && !path.isEmpty() && "nameSuffix".equals(path.get(path.size() - 1));
    }

    public static boolean isTierLabelPath(List<String> path) {
        return isMarkerPrefixPath(path) || isNameSuffixPath(path);
    }

    public static String labelConstraintHint(List<String> path) {
        if (isMarkerPrefixPath(path)) {
            return "1-16 characters, no spaces";
        }
        if (isNameSuffixPath(path)) {
            return "1-16 characters";
        }
        return "";
    }

    public static Object validateAndNormalize(ModConfigSpec.ConfigValue<?> configValue, Object candidate) {
        if (configValue == null) {
            throw new IllegalArgumentException("Unknown config option.");
        }
        ModConfigSpec.ValueSpec spec = configValue.getSpec();
        Object defaultValue = spec.getDefault();
        Class<?> type = defaultValue != null ? defaultValue.getClass() : spec.getClazz();
        Object normalized = candidate;

        if (type == Boolean.class || type == boolean.class) {
            if (!(candidate instanceof Boolean)) {
                throw new IllegalArgumentException("Value must be true or false.");
            }
        } else if (type == Integer.class || type == int.class) {
            if (!(candidate instanceof Integer)) {
                throw new IllegalArgumentException("Value must be a whole number.");
            }
        } else if (type == Long.class || type == long.class) {
            if (!(candidate instanceof Long)) {
                throw new IllegalArgumentException("Value must be a whole number.");
            }
        } else if (type == Double.class || type == double.class) {
            if (!(candidate instanceof Double)) {
                throw new IllegalArgumentException("Value must be a number.");
            }
            if (!Double.isFinite((Double) candidate)) {
                throw new IllegalArgumentException("Number must be finite.");
            }
        } else if (type == Float.class || type == float.class) {
            if (!(candidate instanceof Float)) {
                throw new IllegalArgumentException("Value must be a number.");
            }
            if (!Float.isFinite((Float) candidate)) {
                throw new IllegalArgumentException("Number must be finite.");
            }
        } else if (type == String.class || type == CharSequence.class) {
            if (!(candidate instanceof String)) {
                throw new IllegalArgumentException("Value must be text.");
            }
            List<String> path = configValue.getPath();
            if (isTierLabelPath(path)) {
                String raw = (String) candidate;
                if (!raw.equals(raw.trim())) {
                    throw new IllegalArgumentException("Remove leading or trailing spaces.");
                }
                String normalizedLabel = isMarkerPrefixPath(path)
                        ? TierLabelRules.normalizePrefix(raw)
                        : TierLabelRules.normalizeSuffix(raw);
                if (normalizedLabel == null) {
                    throw new IllegalArgumentException(isMarkerPrefixPath(path)
                            ? "Use 1-16 characters with no spaces or control characters."
                            : "Use 1-16 characters with no control characters.");
                }
                normalized = normalizedLabel;
            }
        }

        boolean valid;
        try {
            valid = spec.test(normalized);
        } catch (Throwable t) {
            valid = true;
        }
        if (!valid) {
            throw new IllegalArgumentException(rangeErrorMessage(spec));
        }
        return normalized;
    }

    public static String rangeErrorMessage(ModConfigSpec.ValueSpec spec) {
        if (spec == null) {
            return "Invalid value.";
        }
        try {
            ModConfigSpec.Range<?> range = spec.getRange();
            if (range != null && range.getMin() != null && range.getMax() != null) {
                return "Value must be between " + range.getMin() + " and " + range.getMax() + ".";
            }
        } catch (Throwable ignored) {
        }
        return "Invalid value.";
    }
}

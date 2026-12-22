package net.scorevi.tacz_innovations_kbhelper.core;

public final class TierLabelRules {

    public static final int MAX_LABEL_LENGTH = 16;

    private TierLabelRules() {
    }

    public static String normalizeLabel(String raw, boolean allowInternalSpaces) {
        if (raw == null) {
            return null;
        }
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (Character.isISOControl(c) || c == '\u00A7') {
                return null;
            }
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_LABEL_LENGTH) {
            return null;
        }
        if (!allowInternalSpaces) {
            for (int i = 0; i < trimmed.length(); i++) {
                if (Character.isWhitespace(trimmed.charAt(i))) {
                    return null;
                }
            }
        }
        return trimmed;
    }

    public static String normalizePrefix(String raw) {
        return normalizeLabel(raw, false);
    }

    public static String normalizeSuffix(String raw) {
        return normalizeLabel(raw, true);
    }
}

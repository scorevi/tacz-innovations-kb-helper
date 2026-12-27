package net.scorevi.tacz_innovations_kbhelper.core;

public final class ConfigDisplayNames {

    private ConfigDisplayNames() {
    }

    public static String prettifyKey(String key) {
        if (key == null || key.isEmpty()) {
            return "";
        }
        StringBuilder spaced = new StringBuilder();
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            if (c == '_' || c == '-' || c == '.') {
                spaced.append(' ');
                continue;
            }
            if (i > 0 && Character.isUpperCase(c)) {
                char prev = key.charAt(i - 1);
                boolean prevLower = Character.isLowerCase(prev);
                boolean acronymBoundary = Character.isUpperCase(prev)
                        && i + 1 < key.length() && Character.isLowerCase(key.charAt(i + 1));
                if (prevLower || acronymBoundary) {
                    spaced.append(' ');
                }
            }
            spaced.append(c);
        }
        String[] parts = spaced.toString().trim().split("\\s+");
        StringBuilder result = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (result.length() > 0) {
                result.append(' ');
            }
            String lower = part.toLowerCase();
            if ("xp".equals(lower) || "pct".equals(lower) || "hp".equals(lower)) {
                result.append(lower.toUpperCase());
            } else {
                result.append(Character.toUpperCase(part.charAt(0)));
                if (part.length() > 1) {
                    result.append(part.substring(1));
                }
            }
        }
        return result.toString();
    }
}

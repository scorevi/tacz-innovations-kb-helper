package net.scorevi.tacz_innovations_kbhelper.core;

import java.util.List;

/**
 * Pure parser for the compiled KubeJS addon bundle header and dependency guard constants.
 *
 * <p>Used by the companion's title-screen filesystem fallback so a present-but-outdated
 * script file (contract API mismatch) is treated as not active, matching the addon's own
 * fail-closed startup guard.</p>
 */
public final class ScriptContractHeader {

    public static final String ADDON_HEADER_PREFIX = "// [TaCZ Innovations]";
    public static final String API_VERSION_CONSTANT = "KB_COMPANION_API_VERSION";
    public static final int MAX_SCAN_LINES = 64;

    private ScriptContractHeader() {
    }

    public static boolean matches(List<String> lines, int companionApiVersion) {
        if (lines == null || lines.isEmpty() || companionApiVersion <= 0) {
            return false;
        }
        String first = lines.get(0);
        if (first == null || !first.startsWith(ADDON_HEADER_PREFIX)) {
            return false;
        }
        int parsed = findApiVersion(lines);
        return parsed > 0 && parsed == companionApiVersion;
    }

    public static int findApiVersion(List<String> lines) {
        if (lines == null) {
            return -1;
        }
        int limit = Math.min(lines.size(), MAX_SCAN_LINES);
        for (int i = 0; i < limit; i++) {
            String line = lines.get(i);
            if (line == null) {
                continue;
            }
            String trimmed = line.trim();
            if (!trimmed.startsWith("const " + API_VERSION_CONSTANT)) {
                continue;
            }
            int eq = trimmed.indexOf('=');
            if (eq < 0) {
                continue;
            }
            String rhs = trimmed.substring(eq + 1).trim();
            int end = 0;
            while (end < rhs.length() && Character.isDigit(rhs.charAt(end))) {
                end++;
            }
            if (end == 0) {
                continue;
            }
            try {
                return Integer.parseInt(rhs.substring(0, end));
            } catch (NumberFormatException ignored) {
                return -1;
            }
        }
        return -1;
    }
}

package net.scorevi.tacz_innovations_kbhelper.core;

import java.util.ArrayList;
import java.util.List;

public final class HudConfigTomlUpdater {

    private HudConfigTomlUpdater() {
    }

    public static String setTopLevelValue(String tomlText, String key, String valueLiteral) {
        List<String> lines = new ArrayList<>();
        if (tomlText != null) {
            String normalized = tomlText.replace("\r\n", "\n").replace('\r', '\n');
            if (!normalized.isEmpty()) {
                String[] split = normalized.split("\n", -1);
                for (String line : split) {
                    lines.add(line);
                }
                if (!lines.isEmpty() && lines.get(lines.size() - 1).isEmpty()) {
                    lines.remove(lines.size() - 1);
                }
            }
        }
        int sectionIndex = lines.size();
        for (int i = 0; i < lines.size(); i++) {
            String trimmed = stripComment(lines.get(i)).trim();
            if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
                sectionIndex = i;
                break;
            }
        }
        int keyIndex = -1;
        for (int i = 0; i < sectionIndex; i++) {
            String line = lines.get(i);
            String trimmedLine = line.trim();
            if (trimmedLine.startsWith("#")) {
                continue;
            }
            int eq = line.indexOf('=');
            if (eq > 0 && line.substring(0, eq).trim().equals(key)) {
                keyIndex = i;
            }
        }
        String newLine = key + " = " + valueLiteral;
        if (keyIndex >= 0) {
            lines.set(keyIndex, newLine);
        } else {
            lines.add(sectionIndex, newLine);
        }
        return String.join("\n", lines) + "\n";
    }

    private static String stripComment(String line) {
        boolean inDoubleQuotes = false;
        boolean inSingleQuotes = false;
        boolean escaped = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (escaped) {
                escaped = false;
                continue;
            }
            if (c == '\\' && inDoubleQuotes) {
                escaped = true;
                continue;
            }
            if (c == '"' && !inSingleQuotes) {
                inDoubleQuotes = !inDoubleQuotes;
                continue;
            }
            if (c == '\'' && !inDoubleQuotes) {
                inSingleQuotes = !inSingleQuotes;
                continue;
            }
            if (c == '#' && !inDoubleQuotes && !inSingleQuotes) {
                return line.substring(0, i);
            }
        }
        return line;
    }
}

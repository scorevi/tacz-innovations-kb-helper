package net.scorevi.tacz_innovations_kbhelper.core;

import java.util.HashMap;
import java.util.Map;

public final class ServerConfigFileReader {

    public static final class Snapshot {
        private final Map<String, Map<String, Object>> sections;

        Snapshot(Map<String, Map<String, Object>> sections) {
            this.sections = sections;
        }

        public boolean getBoolean(String section, String key, boolean fallback) {
            Object value = get(section, key);
            if (value instanceof Boolean b) {
                return b;
            }
            if (value instanceof String s) {
                if ("true".equalsIgnoreCase(s)) {
                    return true;
                }
                if ("false".equalsIgnoreCase(s)) {
                    return false;
                }
            }
            return fallback;
        }

        public int getInt(String section, String key, int fallback) {
            Object value = get(section, key);
            if (value instanceof Number n) {
                int i = n.intValue();
                return i;
            }
            if (value instanceof String s) {
                try {
                    return Integer.parseInt(s.trim());
                } catch (NumberFormatException ignored) {
                }
            }
            return fallback;
        }

        public double getDouble(String section, String key, double fallback) {
            Object value = get(section, key);
            if (value instanceof Number n) {
                return n.doubleValue();
            }
            if (value instanceof String s) {
                try {
                    double d = Double.parseDouble(s.trim());
                    if (Double.isFinite(d)) {
                        return d;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            return fallback;
        }

        public String getString(String section, String key, String fallback) {
            Object value = get(section, key);
            return value instanceof String s ? s : fallback;
        }

        private Object get(String section, String key) {
            Map<String, Object> map = sections.get(section == null ? "" : section);
            return map != null ? map.get(key) : null;
        }
    }

    private ServerConfigFileReader() {
    }

    public static Snapshot parse(String tomlText) {
        Map<String, Map<String, Object>> sections = new HashMap<>();
        if (tomlText == null) {
            return new Snapshot(sections);
        }
        String section = "";
        for (String rawLine : tomlText.split("\\r?\\n", -1)) {
            String line = stripComment(rawLine).trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("[") && line.endsWith("]")) {
                section = line.substring(1, line.length() - 1).trim();
                continue;
            }
            int eq = line.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String key = line.substring(0, eq).trim();
            String rawValue = line.substring(eq + 1).trim();
            if (key.isEmpty()) {
                continue;
            }
            sections.computeIfAbsent(section, ignored -> new HashMap<>()).put(key, parseValue(rawValue));
        }
        return new Snapshot(sections);
    }

    private static Object parseValue(String raw) {
        if (raw.length() >= 2) {
            char first = raw.charAt(0);
            char last = raw.charAt(raw.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                String inner = raw.substring(1, raw.length() - 1);
                return first == '"' ? unescape(inner) : inner;
            }
        }
        if ("true".equalsIgnoreCase(raw)) {
            return Boolean.TRUE;
        }
        if ("false".equalsIgnoreCase(raw)) {
            return Boolean.FALSE;
        }
        String numeric = raw;
        if (numeric.endsWith("L") || numeric.endsWith("l")) {
            numeric = numeric.substring(0, numeric.length() - 1);
        }
        try {
            return Long.parseLong(numeric);
        } catch (NumberFormatException ignored) {
        }
        try {
            double d = Double.parseDouble(numeric);
            if (Double.isFinite(d)) {
                return d;
            }
        } catch (NumberFormatException ignored) {
        }
        return raw;
    }

    private static String stripComment(String line) {
        boolean inDouble = false;
        boolean inSingle = false;
        boolean escaped = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (escaped) {
                escaped = false;
                continue;
            }
            if (c == '\\' && inDouble) {
                escaped = true;
                continue;
            }
            if (c == '"' && !inSingle) {
                inDouble = !inDouble;
                continue;
            }
            if (c == '\'' && !inDouble) {
                inSingle = !inSingle;
                continue;
            }
            if (c == '#' && !inDouble && !inSingle) {
                return line.substring(0, i);
            }
        }
        return line;
    }

    private static String unescape(String text) {
        if (text.indexOf('\\') < 0) {
            return text;
        }
        StringBuilder out = new StringBuilder(text.length());
        boolean escaped = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (escaped) {
                switch (c) {
                    case 'n' -> out.append('\n');
                    case 't' -> out.append('\t');
                    case '"' -> out.append('"');
                    case '\\' -> out.append('\\');
                    default -> {
                        out.append('\\');
                        out.append(c);
                    }
                }
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else {
                out.append(c);
            }
        }
        if (escaped) {
            out.append('\\');
        }
        return out.toString();
    }
}

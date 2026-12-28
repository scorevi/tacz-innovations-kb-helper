package net.scorevi.tacz_innovations_kbhelper.core;

public final class HudClientConfigParser {

    public static final class Values {
        private final Boolean enableReadabilityTweaks;
        private final Boolean rebaseRefitDiagramDeltas;
        private final Boolean forceTextShadow;
        private final Boolean drawBackdrop;
        private final String backdropColor;
        private final String currentAmmoColor;
        private final String lowAmmoColor;
        private final String inventoryAmmoColor;
        private final String dummyAmmoColor;
        private final String reserveAmmoColor;
        private final String separatorColor;
        private final Boolean gltSlotBorderEnabled;
        private final String gltUfGunBorderColor;
        private final String gltPfGunBorderColor;
        private final String gltUfAttachmentBorderColor;
        private final String gltPfAttachmentBorderColor;
        private final Integer gltSlotBorderThickness;

        Values(Boolean enableReadabilityTweaks, Boolean rebaseRefitDiagramDeltas, Boolean forceTextShadow, Boolean drawBackdrop,
               String backdropColor, String currentAmmoColor, String lowAmmoColor,
               String inventoryAmmoColor, String dummyAmmoColor, String reserveAmmoColor,
               String separatorColor, Boolean gltSlotBorderEnabled, String gltUfGunBorderColor,
               String gltPfGunBorderColor, String gltUfAttachmentBorderColor,
               String gltPfAttachmentBorderColor, Integer gltSlotBorderThickness) {
            this.enableReadabilityTweaks = enableReadabilityTweaks;
            this.rebaseRefitDiagramDeltas = rebaseRefitDiagramDeltas;
            this.forceTextShadow = forceTextShadow;
            this.drawBackdrop = drawBackdrop;
            this.backdropColor = backdropColor;
            this.currentAmmoColor = currentAmmoColor;
            this.lowAmmoColor = lowAmmoColor;
            this.inventoryAmmoColor = inventoryAmmoColor;
            this.dummyAmmoColor = dummyAmmoColor;
            this.reserveAmmoColor = reserveAmmoColor;
            this.separatorColor = separatorColor;
            this.gltSlotBorderEnabled = gltSlotBorderEnabled;
            this.gltUfGunBorderColor = gltUfGunBorderColor;
            this.gltPfGunBorderColor = gltPfGunBorderColor;
            this.gltUfAttachmentBorderColor = gltUfAttachmentBorderColor;
            this.gltPfAttachmentBorderColor = gltPfAttachmentBorderColor;
            this.gltSlotBorderThickness = gltSlotBorderThickness;
        }

        public Values mergeWith(Values fallback) {
            if (fallback == null) {
                return this;
            }
            return new Values(
                    pick(enableReadabilityTweaks, fallback.enableReadabilityTweaks),
                    pick(rebaseRefitDiagramDeltas, fallback.rebaseRefitDiagramDeltas),
                    pick(forceTextShadow, fallback.forceTextShadow),
                    pick(drawBackdrop, fallback.drawBackdrop),
                    pickColor(backdropColor, fallback.backdropColor),
                    pickColor(currentAmmoColor, fallback.currentAmmoColor),
                    pickColor(lowAmmoColor, fallback.lowAmmoColor),
                    pickColor(inventoryAmmoColor, fallback.inventoryAmmoColor),
                    pickColor(dummyAmmoColor, fallback.dummyAmmoColor),
                    pickColor(reserveAmmoColor, fallback.reserveAmmoColor),
                    pickColor(separatorColor, fallback.separatorColor),
                    pick(gltSlotBorderEnabled, fallback.gltSlotBorderEnabled),
                    pickColor(gltUfGunBorderColor, fallback.gltUfGunBorderColor),
                    pickColor(gltPfGunBorderColor, fallback.gltPfGunBorderColor),
                    pickColor(gltUfAttachmentBorderColor, fallback.gltUfAttachmentBorderColor),
                    pickColor(gltPfAttachmentBorderColor, fallback.gltPfAttachmentBorderColor),
                    pickThickness(gltSlotBorderThickness, fallback.gltSlotBorderThickness));
        }

        private static <T> T pick(T preferred, T fallback) {
            return preferred != null ? preferred : fallback;
        }

        private static String pickColor(String preferred, String fallback) {
            if (preferred == null) {
                return fallback;
            }
            if (HudPalette.parseColor(preferred) != null) {
                return preferred;
            }
            return fallback != null && HudPalette.parseColor(fallback) != null ? fallback : preferred;
        }

        private static Integer pickThickness(Integer preferred, Integer fallback) {
            if (isValidThickness(preferred)) {
                return preferred;
            }
            if (isValidThickness(fallback)) {
                return fallback;
            }
            return preferred != null ? preferred : fallback;
        }

        private static boolean isValidThickness(Integer value) {
            return value != null
                    && value >= GltSlotBorderStyle.MIN_THICKNESS
                    && value <= GltSlotBorderStyle.MAX_THICKNESS;
        }

        public Boolean enableReadabilityTweaks() {
            return enableReadabilityTweaks;
        }

        public Boolean rebaseRefitDiagramDeltas() {
            return rebaseRefitDiagramDeltas;
        }

        public Boolean forceTextShadow() {
            return forceTextShadow;
        }

        public Boolean drawBackdrop() {
            return drawBackdrop;
        }

        public String backdropColor() {
            return backdropColor;
        }

        public String currentAmmoColor() {
            return currentAmmoColor;
        }

        public String lowAmmoColor() {
            return lowAmmoColor;
        }

        public String inventoryAmmoColor() {
            return inventoryAmmoColor;
        }

        public String dummyAmmoColor() {
            return dummyAmmoColor;
        }

        public String reserveAmmoColor() {
            return reserveAmmoColor;
        }

        public String separatorColor() {
            return separatorColor;
        }

        public Boolean gltSlotBorderEnabled() {
            return gltSlotBorderEnabled;
        }

        public String gltUfGunBorderColor() {
            return gltUfGunBorderColor;
        }

        public String gltPfGunBorderColor() {
            return gltPfGunBorderColor;
        }

        public String gltUfAttachmentBorderColor() {
            return gltUfAttachmentBorderColor;
        }

        public String gltPfAttachmentBorderColor() {
            return gltPfAttachmentBorderColor;
        }

        public Integer gltSlotBorderThickness() {
            return gltSlotBorderThickness;
        }
    }

    private HudClientConfigParser() {
    }

    public static Values parse(String tomlText) {
        if (tomlText == null) {
            return null;
        }
        Boolean enableReadabilityTweaks = null;
        Boolean rebaseRefitDiagramDeltas = null;
        Boolean forceTextShadow = null;
        Boolean drawBackdrop = null;
        String backdropColor = null;
        String currentAmmoColor = null;
        String lowAmmoColor = null;
        String inventoryAmmoColor = null;
        String dummyAmmoColor = null;
        String reserveAmmoColor = null;
        String separatorColor = null;
        Boolean gltSlotBorderEnabled = null;
        String gltUfGunBorderColor = null;
        String gltPfGunBorderColor = null;
        String gltUfAttachmentBorderColor = null;
        String gltPfAttachmentBorderColor = null;
        Integer gltSlotBorderThickness = null;
        String section = "";
        String[] lines = tomlText.split("\\r?\\n", -1);
        for (String rawLine : lines) {
            String line = stripComment(rawLine).trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("[") && line.endsWith("]")) {
                section = line.substring(1, line.length() - 1).trim();
                continue;
            }
            if (!section.isEmpty()) {
                continue;
            }
            int eq = line.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String key = line.substring(0, eq).trim();
            String value = line.substring(eq + 1).trim();
            switch (key) {
                case "enableReadabilityTweaks" -> enableReadabilityTweaks = parseBoolean(value);
                case "rebaseRefitDiagramDeltas" -> rebaseRefitDiagramDeltas = parseBoolean(value);
                case "forceTextShadow" -> forceTextShadow = parseBoolean(value);
                case "drawBackdrop" -> drawBackdrop = parseBoolean(value);
                case "backdropColor" -> backdropColor = parseString(value);
                case "currentAmmoColor" -> currentAmmoColor = parseString(value);
                case "lowAmmoColor" -> lowAmmoColor = parseString(value);
                case "inventoryAmmoColor" -> inventoryAmmoColor = parseString(value);
                case "dummyAmmoColor" -> dummyAmmoColor = parseString(value);
                case "reserveAmmoColor" -> reserveAmmoColor = parseString(value);
                case "separatorColor" -> separatorColor = parseString(value);
                case "gltSlotBorderEnabled" -> gltSlotBorderEnabled = parseBoolean(value);
                case "gltUfGunBorderColor" -> gltUfGunBorderColor = parseString(value);
                case "gltPfGunBorderColor" -> gltPfGunBorderColor = parseString(value);
                case "gltUfAttachmentBorderColor" -> gltUfAttachmentBorderColor = parseString(value);
                case "gltPfAttachmentBorderColor" -> gltPfAttachmentBorderColor = parseString(value);
                case "gltSlotBorderThickness" -> gltSlotBorderThickness = parseInteger(value);
                default -> {
                }
            }
        }
        return new Values(enableReadabilityTweaks, rebaseRefitDiagramDeltas, forceTextShadow, drawBackdrop,
                backdropColor, currentAmmoColor, lowAmmoColor, inventoryAmmoColor,
                dummyAmmoColor, reserveAmmoColor, separatorColor, gltSlotBorderEnabled,
                gltUfGunBorderColor, gltPfGunBorderColor, gltUfAttachmentBorderColor,
                gltPfAttachmentBorderColor, gltSlotBorderThickness);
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

    private static Boolean parseBoolean(String raw) {
        String value = raw == null ? "" : raw.trim();
        if (value.length() >= 2) {
            char first = value.charAt(0);
            char last = value.charAt(value.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                value = value.substring(1, value.length() - 1).trim();
            }
        }
        if ("true".equalsIgnoreCase(value)) {
            return Boolean.TRUE;
        }
        if ("false".equalsIgnoreCase(value)) {
            return Boolean.FALSE;
        }
        return null;
    }

    private static Integer parseInteger(String raw) {
        String value = raw == null ? "" : raw.trim();
        if (value.length() >= 2) {
            char first = value.charAt(0);
            char last = value.charAt(value.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                value = value.substring(1, value.length() - 1).trim();
            }
        }
        if (value.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String parseString(String raw) {
        if (raw == null || raw.isEmpty()) {
            return raw;
        }
        char first = raw.charAt(0);
        if (raw.length() >= 2) {
            char last = raw.charAt(raw.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                String inner = raw.substring(1, raw.length() - 1);
                if (first == '"') {
                    return unescapeDoubleQuoted(inner);
                }
                return inner;
            }
        }
        if (first == '"' || first == '\'') {
            return null;
        }
        return raw;
    }

    private static String unescapeDoubleQuoted(String text) {
        if (text.indexOf('\\') < 0) {
            return text;
        }
        StringBuilder result = new StringBuilder(text.length());
        boolean escaped = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (escaped) {
                switch (c) {
                    case 'n' -> result.append('\n');
                    case 't' -> result.append('\t');
                    case '"' -> result.append('"');
                    case '\\' -> result.append('\\');
                    default -> {
                        result.append('\\');
                        result.append(c);
                    }
                }
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else {
                result.append(c);
            }
        }
        if (escaped) {
            result.append('\\');
        }
        return result.toString();
    }
}

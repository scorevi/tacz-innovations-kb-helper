package net.scorevi.tacz_innovations_kbhelper.core;

public final class HudPalette {

    public static final int TACZ_CURRENT_AMMO_RGB = 0xFFFFFF;
    public static final int TACZ_LOW_AMMO_RGB = 0xFF5555;
    public static final int TACZ_INVENTORY_AMMO_RGB = 0xFFFF55;
    public static final int TACZ_DUMMY_AMMO_RGB = 0x55FFFF;
    public static final int TACZ_RESERVE_AMMO_RGB = 0xAAAAAA;
    public static final int TACZ_SEPARATOR_RGB = 0xFFFFFF;

    public static final int DEFAULT_CURRENT_AMMO_COLOR = 0xFFFFFFFF;
    public static final int DEFAULT_LOW_AMMO_COLOR = 0xFFFF5555;
    public static final int DEFAULT_INVENTORY_AMMO_COLOR = 0xFFFFFF55;
    public static final int DEFAULT_DUMMY_AMMO_COLOR = 0xFF55FFFF;
    public static final int DEFAULT_RESERVE_AMMO_COLOR = 0xFFAAAAAA;
    public static final int DEFAULT_SEPARATOR_COLOR = 0xFFFFFFFF;
    public static final int DEFAULT_BACKDROP_COLOR = 0x80000000;
    public static final int DEFAULT_GLT_UF_GUN_BORDER_COLOR = 0xFF55FFFF;
    public static final int DEFAULT_GLT_PF_GUN_BORDER_COLOR = 0xFFFF55FF;
    public static final int DEFAULT_GLT_UF_ATTACHMENT_BORDER_COLOR = 0xFF00AAAA;
    public static final int DEFAULT_GLT_PF_ATTACHMENT_BORDER_COLOR = 0xFFAA00AA;

    private final int currentAmmoColor;
    private final int lowAmmoColor;
    private final int inventoryAmmoColor;
    private final int dummyAmmoColor;
    private final int reserveAmmoColor;
    private final int separatorColor;

    public HudPalette(int currentAmmoColor, int lowAmmoColor, int inventoryAmmoColor,
                      int dummyAmmoColor, int reserveAmmoColor, int separatorColor) {
        this.currentAmmoColor = currentAmmoColor;
        this.lowAmmoColor = lowAmmoColor;
        this.inventoryAmmoColor = inventoryAmmoColor;
        this.dummyAmmoColor = dummyAmmoColor;
        this.reserveAmmoColor = reserveAmmoColor;
        this.separatorColor = separatorColor;
    }

    public static HudPalette defaults() {
        return new HudPalette(
                DEFAULT_CURRENT_AMMO_COLOR,
                DEFAULT_LOW_AMMO_COLOR,
                DEFAULT_INVENTORY_AMMO_COLOR,
                DEFAULT_DUMMY_AMMO_COLOR,
                DEFAULT_RESERVE_AMMO_COLOR,
                DEFAULT_SEPARATOR_COLOR);
    }

    public static Integer parseColor(String raw) {
        if (raw == null) {
            return null;
        }
        String text = raw.trim();
        if (text.isEmpty()) {
            return null;
        }
        if (text.charAt(0) == '#') {
            text = text.substring(1);
        }
        if (text.length() != 6 && text.length() != 8) {
            return null;
        }
        int value;
        try {
            value = Integer.parseUnsignedInt(text, 16);
        } catch (NumberFormatException e) {
            return null;
        }
        if (text.length() == 6) {
            return 0xFF000000 | value;
        }
        return value;
    }

    public static int parseColorOrDefault(String raw, int fallback) {
        Integer parsed = parseColor(raw);
        return parsed != null ? parsed : fallback;
    }

    public int mapCurrentAmmoColor(int originalColor) {
        return switch (originalColor & 0xFFFFFF) {
            case TACZ_CURRENT_AMMO_RGB -> currentAmmoColor;
            case TACZ_LOW_AMMO_RGB -> lowAmmoColor;
            case TACZ_INVENTORY_AMMO_RGB -> inventoryAmmoColor;
            case TACZ_DUMMY_AMMO_RGB -> dummyAmmoColor;
            default -> originalColor;
        };
    }

    public int mapReserveAmmoColor(int originalColor) {
        return switch (originalColor & 0xFFFFFF) {
            case TACZ_DUMMY_AMMO_RGB -> dummyAmmoColor;
            case TACZ_RESERVE_AMMO_RGB -> reserveAmmoColor;
            default -> originalColor;
        };
    }

    public int mapSeparatorColor(int originalColor) {
        return (originalColor & 0xFFFFFF) == TACZ_SEPARATOR_RGB ? separatorColor : originalColor;
    }
}

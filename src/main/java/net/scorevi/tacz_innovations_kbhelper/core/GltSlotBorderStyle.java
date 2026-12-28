package net.scorevi.tacz_innovations_kbhelper.core;

public final class GltSlotBorderStyle {

    public static final int MIN_THICKNESS = 1;
    public static final int MAX_THICKNESS = 4;
    public static final int DEFAULT_THICKNESS = 1;

    private GltSlotBorderStyle() {
    }

    public static int clampThickness(int thickness) {
        return Math.max(MIN_THICKNESS, Math.min(MAX_THICKNESS, thickness));
    }
}

package net.scorevi.tacz_innovations_kbhelper.core;

public final class ImmutableStatExtParser {

    public static final int SUPPORTED_VERSION = 1;

    public static final double MIN_SCALE = 0.10;

    public static final double MAX_REDUCTION = 0.90;

    private ImmutableStatExtParser() {
    }

    public static ImmutableStatExt parse(Integer version, Double reloadTimeScale, Double boltTimeScale,
                                         Double sprintTimeScale, Double drawTimeScale) {
        if (version == null || version != SUPPORTED_VERSION) {
            return ImmutableStatExt.NONE;
        }
        double reload = normalize(reloadTimeScale);
        double bolt = normalize(boltTimeScale);
        double sprint = normalize(sprintTimeScale);
        double draw = normalize(drawTimeScale);
        if (reload >= 1.0 && bolt >= 1.0 && sprint >= 1.0 && draw >= 1.0) {
            return ImmutableStatExt.NONE;
        }
        return new ImmutableStatExt(SUPPORTED_VERSION, reload, bolt, sprint, draw);
    }

    private static double normalize(Double raw) {
        if (raw == null || !Double.isFinite(raw) || raw <= 0.0 || raw >= 1.0) {
            return ImmutableStatExt.PASS_THROUGH_SCALE;
        }
        return Math.max(raw, MIN_SCALE);
    }
}

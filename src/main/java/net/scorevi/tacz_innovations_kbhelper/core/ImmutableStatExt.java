package net.scorevi.tacz_innovations_kbhelper.core;

public record ImmutableStatExt(int version, double reloadTimeScale, double boltTimeScale,
                               double sprintTimeScale, double drawTimeScale) {

    public static final int NO_VERSION = 0;

    public static final double PASS_THROUGH_SCALE = 1.0;

    public static final ImmutableStatExt NONE = new ImmutableStatExt(
            NO_VERSION, PASS_THROUGH_SCALE, PASS_THROUGH_SCALE, PASS_THROUGH_SCALE, PASS_THROUGH_SCALE);

    public boolean isPassThrough() {
        return reloadTimeScale >= PASS_THROUGH_SCALE
                && boltTimeScale >= PASS_THROUGH_SCALE
                && sprintTimeScale >= PASS_THROUGH_SCALE
                && drawTimeScale >= PASS_THROUGH_SCALE;
    }

    public double scaleFor(ImmutableStatKind kind) {
        if (kind == null) {
            return PASS_THROUGH_SCALE;
        }
        return switch (kind) {
            case RELOAD_TIME -> reloadTimeScale;
            case BOLT_TIME -> boltTimeScale;
            case SPRINT_TIME -> sprintTimeScale;
            case DRAW_TIME -> drawTimeScale;
        };
    }
}

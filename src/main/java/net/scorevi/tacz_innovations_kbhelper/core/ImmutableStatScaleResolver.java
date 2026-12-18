package net.scorevi.tacz_innovations_kbhelper.core;

public final class ImmutableStatScaleResolver {

    public static final long MIN_DURATION_MS = 50L;

    public static final float MIN_DURATION_SECONDS = MIN_DURATION_MS / 1000.0f;

    private ImmutableStatScaleResolver() {
    }

    public static double effectiveScale(double parsedScale, boolean enabled, double maxReduction) {
        if (!enabled) {
            return ImmutableStatExt.PASS_THROUGH_SCALE;
        }
        if (!Double.isFinite(maxReduction) || maxReduction <= 0.0) {
            return ImmutableStatExt.PASS_THROUGH_SCALE;
        }
        if (!Double.isFinite(parsedScale) || parsedScale <= 0.0 || parsedScale >= 1.0) {
            return ImmutableStatExt.PASS_THROUGH_SCALE;
        }
        double cappedReduction = Math.min(maxReduction, ImmutableStatExtParser.MAX_REDUCTION);
        double minAllowedScale = Math.max(ImmutableStatExtParser.MIN_SCALE, 1.0 - cappedReduction);
        double result = Math.max(parsedScale, minAllowedScale);
        if (!Double.isFinite(result) || result >= 1.0) {
            return ImmutableStatExt.PASS_THROUGH_SCALE;
        }
        return result;
    }

    public static float scaleSeconds(float originalSeconds, double scale) {
        if (!(scale > 0.0) || !(scale < 1.0)) {
            return originalSeconds;
        }
        if (!Float.isFinite(originalSeconds) || originalSeconds <= 0.0f) {
            return originalSeconds;
        }
        float scaled = (float) (originalSeconds * scale);
        if (!Float.isFinite(scaled)) {
            return originalSeconds;
        }
        return Math.max(scaled, Math.min(originalSeconds, MIN_DURATION_SECONDS));
    }

    public static long scaleMillis(long originalMillis, double scale) {
        if (!(scale > 0.0) || !(scale < 1.0)) {
            return originalMillis;
        }
        if (originalMillis <= 0L) {
            return originalMillis;
        }
        double scaled = originalMillis * scale;
        if (!Double.isFinite(scaled)) {
            return originalMillis;
        }
        if (scaled >= (double) Long.MAX_VALUE) {
            return Long.MAX_VALUE;
        }
        long rounded = Math.round(scaled);
        return Math.max(rounded, Math.min(originalMillis, MIN_DURATION_MS));
    }
}

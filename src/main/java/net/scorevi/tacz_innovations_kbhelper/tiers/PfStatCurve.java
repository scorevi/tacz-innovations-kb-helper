package net.scorevi.tacz_innovations_kbhelper.tiers;

public record PfStatCurve(double baseCapShare, double exponent, double guaranteedShare) {

    public static final PfStatCurve DEFAULTS = new PfStatCurve(0.65, 1.2, 0.3);

    public double getBaseCapShare() {
        return baseCapShare;
    }

    public double getExponent() {
        return exponent;
    }

    public double getGuaranteedShare() {
        return guaranteedShare;
    }
}

package net.scorevi.tacz_innovations_kbhelper.tiers;

public record PFStatRecord(double damage, double armorIgnore, double headshot, double pierce, double ammoSpeed) {

    public static final PFStatRecord ZERO = new PFStatRecord(0.0, 0.0, 0.0, 0.0, 0.0);

    public static final PFStatRecord DEFAULTS = new PFStatRecord(75.0, 0.95, 4.0, 5.0, 1200.0);

    public double getDamage() {
        return damage;
    }

    public double getArmorIgnore() {
        return armorIgnore;
    }

    public double getHeadshot() {
        return headshot;
    }

    public double getPierce() {
        return pierce;
    }

    public double getAmmoSpeed() {
        return ammoSpeed;
    }
}

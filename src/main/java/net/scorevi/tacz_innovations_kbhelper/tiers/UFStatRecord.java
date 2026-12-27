package net.scorevi.tacz_innovations_kbhelper.tiers;

public record UFStatRecord(double damage, double armorIgnore, double headshot, double pierce, double ammoSpeed) {

    public static final UFStatRecord ZERO = new UFStatRecord(0.0, 0.0, 0.0, 0.0, 0.0);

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

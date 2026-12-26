package net.scorevi.tacz_innovations_kbhelper.core;

/**
 * Strict gun tier donor rules, mirrored by the KubeJS addon's NBT fallback.
 *
 * <p>PF donors and legacy pre-v2 donors are blocked for every chassis. A UF chassis accepts UF
 * donors only; a PF chassis accepts UF or unmarked donors; an unmarked chassis accepts unmarked
 * donors only. Returns "" when the donor is allowed, otherwise the donor block reason code.</p>
 */
public final class GunTierRules {

    public static final String REASON_PF_DONOR = "pf_donor";
    public static final String REASON_UF_DONOR = "uf_donor";
    public static final String REASON_TIER_MISMATCH = "tier_donor_blocked";
    public static final String REASON_LEGACY_DONOR = "legacy_donor";

    private GunTierRules() {
    }

    public static String getStrictDonorBlockReason(boolean chassisPf, boolean chassisUf,
                                                   boolean donorPf, boolean donorUf, boolean donorLegacy) {
        if (donorPf) {
            return REASON_PF_DONOR;
        }
        if (chassisPf) {
            return donorLegacy ? REASON_LEGACY_DONOR : "";
        }
        if (chassisUf) {
            if (donorUf) {
                return "";
            }
            return donorLegacy ? REASON_LEGACY_DONOR : REASON_TIER_MISMATCH;
        }
        if (donorUf) {
            return REASON_UF_DONOR;
        }
        if (donorLegacy) {
            return REASON_LEGACY_DONOR;
        }
        return "";
    }
}

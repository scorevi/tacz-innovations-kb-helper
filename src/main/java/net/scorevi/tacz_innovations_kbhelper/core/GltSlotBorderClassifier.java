package net.scorevi.tacz_innovations_kbhelper.core;

public final class GltSlotBorderClassifier {

    public static final long SUPPORTED_TIER_VERSION = 1L;

    private GltSlotBorderClassifier() {
    }

    public static boolean isSupportedVersion(long version) {
        return version == SUPPORTED_TIER_VERSION;
    }

    public static boolean isSupportedVersionTag(boolean integerTagType, long version) {
        return integerTagType && isSupportedVersion(version);
    }

    public static GltSlotBorderTier classify(boolean hasPfGun, boolean hasUfGun,
                                             boolean hasPfAttachment, boolean hasUfAttachment) {
        if (hasPfGun) {
            return GltSlotBorderTier.PF_GUN;
        }
        if (hasUfGun) {
            return GltSlotBorderTier.UF_GUN;
        }
        if (hasPfAttachment) {
            return GltSlotBorderTier.PF_ATTACHMENT;
        }
        if (hasUfAttachment) {
            return GltSlotBorderTier.UF_ATTACHMENT;
        }
        return GltSlotBorderTier.NONE;
    }
}

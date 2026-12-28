package net.scorevi.tacz_innovations_kbhelper.core;

public final class GltSlotBorderPalette {

    private final int ufGunColor;
    private final int pfGunColor;
    private final int ufAttachmentColor;
    private final int pfAttachmentColor;

    public GltSlotBorderPalette(int ufGunColor, int pfGunColor,
                                int ufAttachmentColor, int pfAttachmentColor) {
        this.ufGunColor = ufGunColor;
        this.pfGunColor = pfGunColor;
        this.ufAttachmentColor = ufAttachmentColor;
        this.pfAttachmentColor = pfAttachmentColor;
    }

    public int colorFor(GltSlotBorderTier tier) {
        if (tier == null) {
            return 0;
        }
        return switch (tier) {
            case UF_GUN -> ufGunColor;
            case PF_GUN -> pfGunColor;
            case UF_ATTACHMENT -> ufAttachmentColor;
            case PF_ATTACHMENT -> pfAttachmentColor;
            default -> 0;
        };
    }

    public boolean hasVisibleColor() {
        return (ufGunColor >>> 24) != 0
                || (pfGunColor >>> 24) != 0
                || (ufAttachmentColor >>> 24) != 0
                || (pfAttachmentColor >>> 24) != 0;
    }
}

package net.scorevi.tacz_innovations_kbhelper.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.client.gui.overlay.GunHudOverlay;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.fml.ModList;
import net.scorevi.tacz_innovations_kbhelper.config.ClientConfig;
import net.scorevi.tacz_innovations_kbhelper.core.HudPalette;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GunHudOverlay.class, remap = false)
public abstract class HudOverlayMixin {

    private static final String GUNSMITHLIB_MOD_ID = "gunsmithlib";
    private static final String GUNSMITHLIB_AMMO_HUD_CLASS = "mod.chloeprime.gunsmithlib.client.gui.AmmoTypeHud";
    private static final int HUD_BACKDROP_LEFT_OFFSET = -120;
    private static final int HUD_BACKDROP_TOP_OFFSET = -46;
    private static final int HUD_BACKDROP_GUNSMITHLIB_TOP_OFFSET = -48;
    private static final int HUD_BACKDROP_DEFAULT_RIGHT_OFFSET = -4;
    private static final int HUD_BACKDROP_GUNSMITHLIB_RIGHT_OFFSET = 14;
    private static final int HUD_BACKDROP_ICON_RIGHT_PADDING = 3;
    private static final int HUD_BACKDROP_BOTTOM_OFFSET = -21;

    @Inject(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V",
                    remap = true,
                    ordinal = 0,
                    shift = At.Shift.BEFORE
            ),
            remap = false,
            require = 0,
            expect = 1
    )
    private static void taczInnovationsKbHelper$drawHudBackdrop(GuiGraphics graphics, DeltaTracker tracker, CallbackInfo ci) {
        try {
            if (!safeHudTweaksEnabled() || !ClientConfig.isHudBackdropEnabled()) {
                return;
            }
            int width = graphics.guiWidth();
            int height = graphics.guiHeight();
            boolean gunsmithLibLoaded = isGunsmithLibLoaded();
            int rightOffset = gunsmithLibLoaded
                    ? gunsmithLibRightOffset()
                    : HUD_BACKDROP_DEFAULT_RIGHT_OFFSET;
            int topOffset = gunsmithLibLoaded
                    ? HUD_BACKDROP_GUNSMITHLIB_TOP_OFFSET
                    : HUD_BACKDROP_TOP_OFFSET;
            graphics.fill(
                    width + HUD_BACKDROP_LEFT_OFFSET,
                    height + topOffset,
                    width + rightOffset,
                    height + HUD_BACKDROP_BOTTOM_OFFSET,
                    ClientConfig.getHudBackdropColor());
        } catch (Throwable ignored) {
        }
    }

    @WrapOperation(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;FFIZ)I",
                    remap = true,
                    ordinal = 0
            ),
            remap = false,
            require = 0,
            expect = 1
    )
    private static int taczInnovationsKbHelper$styleCurrentAmmo(
            GuiGraphics graphics, Font font, String text, float x, float y, int color, boolean shadow,
            Operation<Integer> original) {
        if (!safeHudTweaksEnabled()) {
            return original.call(graphics, font, text, x, y, color, shadow);
        }
        int styledColor;
        boolean styledShadow;
        try {
            styledColor = currentPalette().mapCurrentAmmoColor(color);
            styledShadow = shadow || ClientConfig.isHudForceTextShadowEnabled();
        } catch (Throwable t) {
            return original.call(graphics, font, text, x, y, color, shadow);
        }
        return original.call(graphics, font, text, x, y, styledColor, styledShadow);
    }

    @WrapOperation(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;FFIZ)I",
                    remap = true,
                    ordinal = 1
            ),
            remap = false,
            require = 0,
            expect = 1
    )
    private static int taczInnovationsKbHelper$styleReserveAmmo(
            GuiGraphics graphics, Font font, String text, float x, float y, int color, boolean shadow,
            Operation<Integer> original) {
        if (!safeHudTweaksEnabled()) {
            return original.call(graphics, font, text, x, y, color, shadow);
        }
        int styledColor;
        boolean styledShadow;
        try {
            styledColor = currentPalette().mapReserveAmmoColor(color);
            styledShadow = shadow || ClientConfig.isHudForceTextShadowEnabled();
        } catch (Throwable t) {
            return original.call(graphics, font, text, x, y, color, shadow);
        }
        return original.call(graphics, font, text, x, y, styledColor, styledShadow);
    }

    @WrapOperation(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V",
                    remap = true,
                    ordinal = 0
            ),
            remap = false,
            require = 0,
            expect = 1
    )
    private static void taczInnovationsKbHelper$styleSeparator(
            GuiGraphics graphics, int x1, int y1, int x2, int y2, int color, Operation<Void> original) {
        if (!safeHudTweaksEnabled()) {
            original.call(graphics, x1, y1, x2, y2, color);
            return;
        }
        int styledColor;
        try {
            styledColor = currentPalette().mapSeparatorColor(color);
        } catch (Throwable t) {
            original.call(graphics, x1, y1, x2, y2, color);
            return;
        }
        original.call(graphics, x1, y1, x2, y2, styledColor);
    }

    private static boolean safeHudTweaksEnabled() {
        try {
            return ClientConfig.isHudReadabilityTweaksEnabled();
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean isGunsmithLibLoaded() {
        try {
            return ModList.get().isLoaded(GUNSMITHLIB_MOD_ID);
        } catch (Throwable t) {
            return false;
        }
    }

    private static int gunsmithLibRightOffset() {
        try {
            Font font = Minecraft.getInstance().font;
            float iconOffset = 1.5F * font.width("%");
            try {
                Class<?> ammoHud = Class.forName(GUNSMITHLIB_AMMO_HUD_CLASS, false, HudOverlayMixin.class.getClassLoader());
                Object iconEnabled = ammoHud.getMethod("isIconEnabled").invoke(null);
                if (Boolean.FALSE.equals(iconEnabled)) {
                    return HUD_BACKDROP_GUNSMITHLIB_RIGHT_OFFSET;
                }
                Object offset = ammoHud.getMethod("iconXOffset").invoke(null);
                if (offset instanceof Number) {
                    iconOffset = ((Number) offset).floatValue();
                }
            } catch (Throwable ignored) {
            }
            if (!Float.isFinite(iconOffset) || iconOffset < 0F) {
                iconOffset = 0F;
            }
            int iconRight = (int) Math.ceil(font.width("\u00d7") + iconOffset) - 2;
            int needed = iconRight + HUD_BACKDROP_ICON_RIGHT_PADDING;
            return Math.max(HUD_BACKDROP_GUNSMITHLIB_RIGHT_OFFSET, needed);
        } catch (Throwable t) {
            return HUD_BACKDROP_GUNSMITHLIB_RIGHT_OFFSET;
        }
    }

    private static HudPalette currentPalette() {
        return new HudPalette(
                ClientConfig.getHudCurrentAmmoColor(),
                ClientConfig.getHudLowAmmoColor(),
                ClientConfig.getHudInventoryAmmoColor(),
                ClientConfig.getHudDummyAmmoColor(),
                ClientConfig.getHudReserveAmmoColor(),
                ClientConfig.getHudSeparatorColor());
    }
}

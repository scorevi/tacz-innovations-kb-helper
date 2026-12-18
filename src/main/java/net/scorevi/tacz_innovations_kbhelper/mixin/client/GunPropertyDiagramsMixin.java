package net.scorevi.tacz_innovations_kbhelper.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.tacz.guns.client.gui.components.refit.GunPropertyDiagrams;
import net.minecraft.world.item.ItemStack;
import net.scorevi.tacz_innovations_kbhelper.core.ImmutableStatKind;
import net.scorevi.tacz_innovations_kbhelper.stat.ImmutableStatBonuses;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = GunPropertyDiagrams.class, remap = false)
public abstract class GunPropertyDiagramsMixin {

    @ModifyExpressionValue(
            method = "lambda$draw$3(Lcom/tacz/guns/api/item/IGun;Lnet/minecraft/world/item/ItemStack;IILnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;Lcom/tacz/guns/resource/modifier/AttachmentCacheProperty;Lcom/tacz/guns/resource/index/CommonGunIndex;)V",
            at = @At(value = "INVOKE", target = "Lcom/tacz/guns/resource/pojo/data/gun/GunData;getSprintTime()F"),
            remap = false,
            require = 0,
            expect = 1
    )
    private static float taczInnovationsKbHelper$scaleSprintTime(
            float original, @Local(argsOnly = true) ItemStack stack) {
        try {
            return ImmutableStatBonuses.scaleSeconds(stack, ImmutableStatKind.SPRINT_TIME, original);
        } catch (Throwable t) {
            return original;
        }
    }
}

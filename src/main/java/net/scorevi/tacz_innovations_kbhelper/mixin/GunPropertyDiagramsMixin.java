package net.scorevi.tacz_innovations_kbhelper.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.tacz.guns.client.gui.components.refit.GunPropertyDiagrams;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.util.AttachmentDataUtils;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = GunPropertyDiagrams.class, remap = false)
public abstract class GunPropertyDiagramsMixin {

    @ModifyExpressionValue(
            method = "lambda$draw$3(Lcom/tacz/guns/api/item/IGun;Lnet/minecraft/world/item/ItemStack;IILnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;Lcom/tacz/guns/resource/modifier/AttachmentCacheProperty;Lcom/tacz/guns/resource/index/CommonGunIndex;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/tacz/guns/resource/pojo/data/gun/GunData;getAmmoAmount()I"
            ),
            remap = false,
            require = 0,
            expect = 1
    )
    private static int taczInnovationsKbHelper$useEffectiveCapacity(int original,
                                                                    @Local(argsOnly = true) ItemStack stack,
                                                                    @Local(argsOnly = true) CommonGunIndex gunIndex) {
        if (stack == null || gunIndex == null || gunIndex.getGunData() == null) {
            return original;
        }
        return AttachmentDataUtils.getAmmoCountWithAttachment(stack, gunIndex.getGunData());
    }
}

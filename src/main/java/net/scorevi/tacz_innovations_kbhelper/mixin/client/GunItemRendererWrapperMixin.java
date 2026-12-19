package net.scorevi.tacz_innovations_kbhelper.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.tacz.guns.client.renderer.item.GunItemRendererWrapper;
import net.minecraft.world.item.ItemStack;
import net.scorevi.tacz_innovations_kbhelper.core.ImmutableStatKind;
import net.scorevi.tacz_innovations_kbhelper.stat.ImmutableStatBonuses;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = GunItemRendererWrapper.class, remap = false)
public abstract class GunItemRendererWrapperMixin {

    @ModifyReturnValue(
            method = "getPutAwayTime(Lnet/minecraft/world/item/ItemStack;)J",
            at = @At("RETURN"),
            remap = false,
            require = 0,
            expect = 1
    )
    private static long taczInnovationsKbHelper$scalePutAwayTime(long original, ItemStack stack) {
        try {
            return ImmutableStatBonuses.scaleMillis(stack, ImmutableStatKind.DRAW_TIME, original);
        } catch (Throwable t) {
            return original;
        }
    }
}

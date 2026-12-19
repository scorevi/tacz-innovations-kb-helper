package net.scorevi.tacz_innovations_kbhelper.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.tacz.guns.entity.shooter.LivingEntityDrawGun;
import com.tacz.guns.entity.shooter.ShooterDataHolder;
import net.minecraft.world.item.ItemStack;
import net.scorevi.tacz_innovations_kbhelper.core.ImmutableStatKind;
import net.scorevi.tacz_innovations_kbhelper.stat.ImmutableStatBonuses;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LivingEntityDrawGun.class, remap = false)
public abstract class LivingEntityDrawGunMixin {

    @Shadow
    @Final
    private ShooterDataHolder data;

    @ModifyExpressionValue(
            method = "lambda$getDrawCoolDown$0(Lcom/tacz/guns/resource/index/CommonGunIndex;)Ljava/lang/Long;",
            at = @At(value = "INVOKE", target = "Lcom/tacz/guns/resource/pojo/data/gun/GunData;getDrawTime()F"),
            remap = false,
            require = 0,
            expect = 1
    )
    private float taczInnovationsKbHelper$scaleDrawTime(float original) {
        try {
            ItemStack stack = data.currentGunItem != null ? data.currentGunItem.get() : ItemStack.EMPTY;
            return ImmutableStatBonuses.scaleSeconds(stack, ImmutableStatKind.DRAW_TIME, original);
        } catch (Throwable t) {
            return original;
        }
    }

    @Inject(
            method = "updatePutAwayTime()V",
            at = @At("RETURN"),
            remap = false,
            require = 0,
            expect = 1
    )
    private void taczInnovationsKbHelper$scalePutAwayTime(CallbackInfo ci) {
        try {
            if (data == null || data.currentPutAwayTimeS <= 0.0f) {
                return;
            }
            ItemStack stack = data.currentGunItem != null ? data.currentGunItem.get() : ItemStack.EMPTY;
            data.currentPutAwayTimeS = ImmutableStatBonuses.scaleSeconds(
                    stack, ImmutableStatKind.DRAW_TIME, data.currentPutAwayTimeS);
        } catch (Throwable ignored) {
        }
    }
}

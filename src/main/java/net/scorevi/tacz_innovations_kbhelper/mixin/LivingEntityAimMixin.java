package net.scorevi.tacz_innovations_kbhelper.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.tacz.guns.entity.shooter.LivingEntityAim;
import com.tacz.guns.entity.shooter.ShooterDataHolder;
import net.minecraft.world.item.ItemStack;
import net.scorevi.tacz_innovations_kbhelper.core.ImmutableStatKind;
import net.scorevi.tacz_innovations_kbhelper.stat.ImmutableStatBonuses;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = LivingEntityAim.class, remap = false)
public abstract class LivingEntityAimMixin {

    @Shadow
    @Final
    private ShooterDataHolder data;

    @ModifyExpressionValue(
            method = "lambda$tickSprint$1(Lcom/tacz/guns/resource/index/CommonGunIndex;)V",
            at = @At(value = "INVOKE", target = "Lcom/tacz/guns/resource/pojo/data/gun/GunData;getSprintTime()F"),
            remap = false,
            require = 0,
            expect = 1
    )
    private float taczInnovationsKbHelper$scaleSprintTime(float original) {
        try {
            ItemStack stack = data.currentGunItem != null ? data.currentGunItem.get() : ItemStack.EMPTY;
            return ImmutableStatBonuses.scaleSeconds(stack, ImmutableStatKind.SPRINT_TIME, original);
        } catch (Throwable t) {
            return original;
        }
    }
}

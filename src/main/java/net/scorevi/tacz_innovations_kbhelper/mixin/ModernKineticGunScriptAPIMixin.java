package net.scorevi.tacz_innovations_kbhelper.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.tacz.guns.item.ModernKineticGunScriptAPI;
import com.tacz.guns.util.AttachmentDataUtils;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ModernKineticGunScriptAPI.class, remap = false)
public abstract class ModernKineticGunScriptAPIMixin {

    @ModifyReturnValue(
            method = "getNeededAmmoAmount()I",
            at = @At("RETURN"),
            remap = false,
            require = 0,
            expect = 1
    )
    private int taczInnovationsKbHelper$clampNeededAmmo(int original) {
        return Math.max(0, original);
    }

    @Inject(
            method = "putAmmoInMagazine(I)I",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0,
            expect = 1
    )
    private void taczInnovationsKbHelper$putAmmoInMagazine(int amount, CallbackInfoReturnable<Integer> cir) {
        if (amount < 0) {
            cir.setReturnValue(0);
            return;
        }
        try {
            ModernKineticGunScriptAPI self = (ModernKineticGunScriptAPI) (Object) this;
            ItemStack stack = self.getItemStack();
            if (stack == null || stack.isEmpty()) {
                return;
            }
            if (self.getGunIndex() == null || self.getGunIndex().getGunData() == null
                    || self.getAbstractGunItem() == null) {
                return;
            }
            int effectiveMax = AttachmentDataUtils.getAmmoCountWithAttachment(stack, self.getGunIndex().getGunData());
            int currentAmmoCount = self.getAbstractGunItem().getCurrentAmmoCount(stack);
            if (currentAmmoCount >= effectiveMax) {
                cir.setReturnValue(amount);
            }
        } catch (Throwable ignored) {
        }
    }
}

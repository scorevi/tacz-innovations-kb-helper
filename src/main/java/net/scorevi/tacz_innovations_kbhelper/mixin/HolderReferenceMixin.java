package net.scorevi.tacz_innovations_kbhelper.mixin;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderOwner;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Holder.Reference.class)
public abstract class HolderReferenceMixin {

    @Shadow
    @Final
    private ResourceKey<?> key;

    @Inject(
            method = "canSerializeIn",
            at = @At("HEAD"),
            cancellable = true,
            require = 0,
            expect = 1
    )
    @SuppressWarnings({"rawtypes", "unchecked"})
    private void taczInnovationsKbHelper$allowStaleReference(
            HolderOwner<?> owner, CallbackInfoReturnable<Boolean> cir) {
        if (!(owner instanceof HolderGetter<?> getter) || this.key == null) {
            return;
        }
        try {
            if (((HolderGetter) getter).get(this.key).isPresent()) {
                cir.setReturnValue(true);
            }
        } catch (Throwable ignored) {
        }
    }
}

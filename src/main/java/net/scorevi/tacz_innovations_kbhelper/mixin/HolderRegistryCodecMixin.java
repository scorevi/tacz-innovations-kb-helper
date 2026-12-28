package net.scorevi.tacz_innovations_kbhelper.mixin;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.scorevi.tacz_innovations_kbhelper.network.StaleHolderRepairCodec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ByteBufCodecs.class)
public abstract class HolderRegistryCodecMixin {

    @Inject(
            method = "holderRegistry(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/network/codec/StreamCodec;",
            at = @At("RETURN"),
            cancellable = true,
            require = 0,
            expect = 1
    )
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T> void taczInnovationsKbHelper$wrapHolderRegistry(
            ResourceKey<? extends Registry<T>> registryKey,
            CallbackInfoReturnable<StreamCodec<RegistryFriendlyByteBuf, Holder<T>>> cir) {
        try {
            StreamCodec<RegistryFriendlyByteBuf, Holder<T>> original = cir.getReturnValue();
            if (original == null) {
                return;
            }
            cir.setReturnValue(new StaleHolderRepairCodec<>(registryKey, original));
        } catch (Throwable ignored) {
        }
    }
}

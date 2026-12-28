package net.scorevi.tacz_innovations_kbhelper.mixin;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.scorevi.tacz_innovations_kbhelper.network.StaleHolderRepairCodec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Enchantment.class)
public abstract class EnchantmentHolderCodecMixin {

    @Redirect(
            method = "<clinit>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/codec/ByteBufCodecs;holderRegistry(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/network/codec/StreamCodec;"
            ),
            require = 0,
            expect = 1
    )
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static StreamCodec<RegistryFriendlyByteBuf, Holder<Enchantment>> taczInnovationsKbHelper$wrapEnchantmentHolderCodec(
            ResourceKey<? extends Registry<Enchantment>> registryKey) {
        StreamCodec<RegistryFriendlyByteBuf, Holder<Enchantment>> original =
                (StreamCodec) ByteBufCodecs.holderRegistry(registryKey);
        try {
            return new StaleHolderRepairCodec<>(registryKey, original);
        } catch (Throwable ignored) {
            return original;
        }
    }
}

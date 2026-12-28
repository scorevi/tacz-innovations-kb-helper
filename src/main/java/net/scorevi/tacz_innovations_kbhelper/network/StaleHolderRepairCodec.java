package net.scorevi.tacz_innovations_kbhelper.network;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;

import java.util.Optional;

public final class StaleHolderRepairCodec<T> implements StreamCodec<RegistryFriendlyByteBuf, Holder<T>> {

    private final ResourceKey<? extends Registry<T>> registryKey;
    private final StreamCodec<RegistryFriendlyByteBuf, Holder<T>> delegate;

    public StaleHolderRepairCodec(ResourceKey<? extends Registry<T>> registryKey,
                                  StreamCodec<RegistryFriendlyByteBuf, Holder<T>> delegate) {
        this.registryKey = registryKey;
        this.delegate = delegate;
    }

    @Override
    public Holder<T> decode(RegistryFriendlyByteBuf buf) {
        return delegate.decode(buf);
    }

    @Override
    public void encode(RegistryFriendlyByteBuf buf, Holder<T> holder) {
        delegate.encode(buf, repair(buf, registryKey, holder));
    }

    public static <T> Holder<T> repair(RegistryFriendlyByteBuf buf, ResourceKey<? extends Registry<T>> registryKey,
                                       Holder<T> holder) {
        if (buf == null || registryKey == null || holder == null || holder.kind() != Holder.Kind.REFERENCE) {
            return holder;
        }
        try {
            Optional<ResourceKey<T>> key = holder.unwrapKey();
            if (key.isEmpty()) {
                return holder;
            }
            Registry<T> registry = buf.registryAccess().registryOrThrow(registryKey);
            Holder.Reference<T> canonical = registry.getHolder(key.get()).orElse(null);
            return canonical != null ? canonical : holder;
        } catch (Throwable ignored) {
            return holder;
        }
    }
}

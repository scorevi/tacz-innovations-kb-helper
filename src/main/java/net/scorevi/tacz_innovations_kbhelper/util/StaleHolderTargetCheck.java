package net.scorevi.tacz_innovations_kbhelper.util;

import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public final class StaleHolderTargetCheck {

    private static final String BYTEBUF_CODECS = "net.minecraft.network.codec.ByteBufCodecs";
    private static final String HOLDER_REFERENCE = "net.minecraft.core.Holder$Reference";

    private StaleHolderTargetCheck() {
    }

    public static void verifyTargets(Logger logger) {
        try {
            Class<?> codecs = Class.forName(BYTEBUF_CODECS);
            Class<?> resourceKey = Class.forName("net.minecraft.resources.ResourceKey");
            Class<?> streamCodec = Class.forName("net.minecraft.network.codec.StreamCodec");
            Method holderRegistry = codecs.getMethod("holderRegistry", resourceKey);
            if (!Modifier.isStatic(holderRegistry.getModifiers())) {
                logger.warn("Stale holder target check failed: {}.holderRegistry is not static; network holder repair Mixin target no longer matches.",
                        BYTEBUF_CODECS);
            } else if (!streamCodec.isAssignableFrom(holderRegistry.getReturnType())) {
                logger.warn("Stale holder target check failed: {}.holderRegistry returns {} instead of StreamCodec; network holder repair Mixin target no longer matches.",
                        BYTEBUF_CODECS, holderRegistry.getReturnType().getName());
            } else {
                logger.info("Stale holder target check: verified {}.holderRegistry(ResourceKey) exists and returns StreamCodec. This verifies the target signature only, not Mixin injection.",
                        BYTEBUF_CODECS);
            }
        } catch (NoSuchMethodException e) {
            logger.warn("Stale holder target check failed: {}.holderRegistry(ResourceKey) was not found; network holder repair Mixin target no longer matches.",
                    BYTEBUF_CODECS, e);
        } catch (Throwable t) {
            logger.warn("Stale holder target check failed for {}.holderRegistry; network holder repair Mixin may not apply.",
                    BYTEBUF_CODECS, t);
        }

        try {
            Class<?> reference = Class.forName(HOLDER_REFERENCE);
            Class<?> holderOwner = Class.forName("net.minecraft.core.HolderOwner");
            Method canSerializeIn = reference.getMethod("canSerializeIn", holderOwner);
            if (Modifier.isStatic(canSerializeIn.getModifiers())) {
                logger.warn("Stale holder target check failed: {}.canSerializeIn is static; save holder repair Mixin target no longer matches.",
                        HOLDER_REFERENCE);
            } else if (canSerializeIn.getReturnType() != boolean.class) {
                logger.warn("Stale holder target check failed: {}.canSerializeIn returns {} instead of boolean; save holder repair Mixin target no longer matches.",
                        HOLDER_REFERENCE, canSerializeIn.getReturnType().getName());
            } else {
                logger.info("Stale holder target check: verified {}.canSerializeIn(HolderOwner) exists on an instance and returns boolean. This verifies the target signature only, not Mixin injection.",
                        HOLDER_REFERENCE);
            }
        } catch (NoSuchMethodException e) {
            logger.warn("Stale holder target check failed: {}.canSerializeIn(HolderOwner) was not found; save holder repair Mixin target no longer matches.",
                    HOLDER_REFERENCE, e);
        } catch (Throwable t) {
            logger.warn("Stale holder target check failed for {}.canSerializeIn; save holder repair Mixin may not apply.",
                    HOLDER_REFERENCE, t);
        }
    }
}

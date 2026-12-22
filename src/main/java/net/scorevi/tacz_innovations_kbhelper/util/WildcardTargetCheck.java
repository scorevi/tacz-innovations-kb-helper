package net.scorevi.tacz_innovations_kbhelper.util;

import org.slf4j.Logger;

import java.lang.reflect.Method;

public final class WildcardTargetCheck {

    private WildcardTargetCheck() {
    }

    public static void verifyTargets(Logger logger) {
        verifyMethod(logger, "net.minecraft.commands.arguments.ResourceOrIdArgument", "getLootTable",
                "com.mojang.brigadier.context.CommandContext", "java.lang.String");
        verifyMethod(logger, "net.minecraft.server.ReloadableServerRegistries$Holder", "getLootTable",
                "net.minecraft.resources.ResourceKey");
        verifyMethod(logger, "net.minecraft.world.level.storage.loot.LootTable", "fill",
                "net.minecraft.world.Container",
                "net.minecraft.world.level.storage.loot.LootParams",
                "long");
        verifyMethod(logger, "com.tacz.guns.util.block.BlockRayTrace", "rayTraceBlocks",
                "net.minecraft.world.level.Level",
                "net.minecraft.world.level.ClipContext");
        verifyMethod(logger, "net.minecraft.world.entity.projectile.ProjectileUtil", "getHitResult",
                "net.minecraft.world.phys.Vec3",
                "net.minecraft.world.entity.Entity",
                "java.util.function.Predicate",
                "net.minecraft.world.phys.Vec3",
                "net.minecraft.world.level.Level",
                "float",
                "net.minecraft.world.level.ClipContext$Block");
    }

    private static void verifyMethod(Logger logger, String className, String methodName, String... parameterClassNames) {
        try {
            Class<?> targetClass = Class.forName(className);
            Class<?>[] parameterTypes = new Class<?>[parameterClassNames.length];
            for (int i = 0; i < parameterClassNames.length; i++) {
                parameterTypes[i] = resolveClass(parameterClassNames[i]);
            }
            Method method = targetClass.getDeclaredMethod(methodName, parameterTypes);
            if ("fill".equals(methodName) && !method.getReturnType().equals(Void.TYPE)) {
                logger.warn("Wildcard mixin target check failed: {}.{} no longer returns void; container injection mixin may not apply.",
                        className, methodName);
            } else {
                logger.info("Wildcard mixin target check: verified {}.{}({}) exists.",
                        className, methodName, parameterClassNames.length);
            }
        } catch (ClassNotFoundException e) {
            logger.warn("Wildcard mixin target check failed: class or parameter for {}.{} was not found; related wildcard mixin will be skipped.",
                    className, methodName, e);
        } catch (NoSuchMethodException e) {
            logger.warn("Wildcard mixin target check failed: {}.{}({}) signature not found; related wildcard mixin will be skipped.",
                    className, methodName, String.join(", ", parameterClassNames), e);
        } catch (Throwable t) {
            logger.warn("Wildcard mixin target check failed unexpectedly for {}.{}.",
                    className, methodName, t);
        }
    }

    private static Class<?> resolveClass(String name) throws ClassNotFoundException {
        return switch (name) {
            case "long" -> long.class;
            case "int" -> int.class;
            case "boolean" -> boolean.class;
            case "double" -> double.class;
            case "float" -> float.class;
            default -> Class.forName(name);
        };
    }
}

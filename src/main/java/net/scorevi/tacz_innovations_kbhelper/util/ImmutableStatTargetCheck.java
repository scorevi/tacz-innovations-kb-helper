package net.scorevi.tacz_innovations_kbhelper.util;

import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

public final class ImmutableStatTargetCheck {

    private static final Map<String, Class<?>> PRIMITIVES = new HashMap<>();

    static {
        PRIMITIVES.put("void", void.class);
        PRIMITIVES.put("boolean", boolean.class);
        PRIMITIVES.put("int", int.class);
        PRIMITIVES.put("long", long.class);
        PRIMITIVES.put("float", float.class);
        PRIMITIVES.put("double", double.class);
    }

    private ImmutableStatTargetCheck() {
    }

    public static void verifyTargets(Logger logger) {
        verify(logger, "LivingEntityAim", "lambda$tickSprint$1", false,
                new String[]{"com.tacz.guns.resource.index.CommonGunIndex"}, "void");
        verify(logger, "LivingEntityDrawGun", "lambda$getDrawCoolDown$0", false,
                new String[]{"com.tacz.guns.resource.index.CommonGunIndex"}, "java.lang.Long");
        verify(logger, "LivingEntityDrawGun", "updatePutAwayTime", false,
                new String[]{}, "void");
        verify(logger, "ModernKineticGunItem", "defaultTickBolt", false,
                new String[]{"com.tacz.guns.item.ModernKineticGunScriptAPI"}, "boolean");
        verify(logger, "ModernKineticGunItem", "defaultTickReload", false,
                new String[]{"com.tacz.guns.item.ModernKineticGunScriptAPI"},
                "com.tacz.guns.api.entity.ReloadState");

        if (FMLEnvironment.dist.isClient()) {
            verify(logger, "GunPropertyDiagrams", "lambda$draw$3", true,
                    new String[]{
                            "com.tacz.guns.api.item.IGun",
                            "net.minecraft.world.item.ItemStack",
                            "int",
                            "int",
                            "net.minecraft.client.gui.GuiGraphics",
                            "net.minecraft.client.gui.Font",
                            "com.tacz.guns.resource.modifier.AttachmentCacheProperty",
                            "com.tacz.guns.resource.index.CommonGunIndex"
                    }, "void");
            verify(logger, "GunPropertyDiagrams", "lambda$draw$2", true,
                    new String[]{
                            "net.minecraft.world.item.ItemStack",
                            "com.tacz.guns.resource.pojo.data.gun.GunData",
                            "com.tacz.guns.resource.modifier.AttachmentCacheProperty",
                            "int",
                            "int",
                            "int",
                            "net.minecraft.client.gui.GuiGraphics",
                            "net.minecraft.client.gui.Font",
                            "int",
                            "int[]",
                            "int",
                            "int",
                            "int",
                            "int",
                            "int",
                            "int",
                            "java.lang.String",
                            "com.tacz.guns.api.modifier.IAttachmentModifier"
                    }, "void");
            verify(logger, "GunItemRendererWrapper", "getPutAwayTime", false,
                    new String[]{"net.minecraft.world.item.ItemStack"}, "long");
        }
    }

    private static void verify(Logger logger, String simpleClassName, String methodName, boolean expectedStatic,
                               String[] parameterTypeNames, String expectedReturnTypeName) {
        String className = resolveClassName(simpleClassName);
        try {
            Class<?> targetClass = Class.forName(className);
            Class<?>[] parameterTypes = new Class<?>[parameterTypeNames.length];
            for (int i = 0; i < parameterTypeNames.length; i++) {
                parameterTypes[i] = resolveType(parameterTypeNames[i]);
            }
            Method method = targetClass.getDeclaredMethod(methodName, parameterTypes);
            if (Modifier.isStatic(method.getModifiers()) != expectedStatic) {
                logger.warn("TaCZ immutable stat target check failed: {}.{} static modifier changed; immutable stat Mixin target no longer matches.",
                        className, methodName);
                return;
            }
            String actualReturnTypeName = method.getReturnType().getName();
            if (!actualReturnTypeName.equals(expectedReturnTypeName)) {
                logger.warn("TaCZ immutable stat target check failed: {}.{} returns {} instead of {}; immutable stat Mixin target no longer matches.",
                        className, methodName, actualReturnTypeName, expectedReturnTypeName);
                return;
            }
            logger.info("TaCZ immutable stat target check: verified {}.{} exists with the expected signature. This verifies the target signature only, not Mixin injection.",
                    className, methodName);
        } catch (ClassNotFoundException e) {
            logger.warn("TaCZ immutable stat target check failed: class {} was not found; related immutable stat Mixin cannot apply.",
                    className, e);
        } catch (NoSuchMethodException e) {
            logger.warn("TaCZ immutable stat target check failed: method {} with the expected parameters was not found in {}; related immutable stat Mixin cannot apply.",
                    methodName, className, e);
        } catch (Throwable t) {
            logger.warn("TaCZ immutable stat target check failed unexpectedly; related immutable stat Mixin may not apply.",
                    t);
        }
    }

    private static Class<?> resolveType(String name) throws ClassNotFoundException {
        Class<?> primitive = PRIMITIVES.get(name);
        if (primitive != null) {
            return primitive;
        }
        if (name.endsWith("[]")) {
            Class<?> component = resolveType(name.substring(0, name.length() - 2));
            return java.lang.reflect.Array.newInstance(component, 0).getClass();
        }
        return Class.forName(name);
    }

    private static String resolveClassName(String simpleClassName) {
        return switch (simpleClassName) {
            case "LivingEntityAim" -> "com.tacz.guns.entity.shooter.LivingEntityAim";
            case "LivingEntityDrawGun" -> "com.tacz.guns.entity.shooter.LivingEntityDrawGun";
            case "ModernKineticGunItem" -> "com.tacz.guns.item.ModernKineticGunItem";
            case "GunPropertyDiagrams" -> "com.tacz.guns.client.gui.components.refit.GunPropertyDiagrams";
            case "GunItemRendererWrapper" -> "com.tacz.guns.client.renderer.item.GunItemRendererWrapper";
            default -> simpleClassName;
        };
    }
}

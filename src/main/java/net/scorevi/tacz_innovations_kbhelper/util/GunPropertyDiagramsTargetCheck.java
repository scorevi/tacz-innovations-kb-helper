package net.scorevi.tacz_innovations_kbhelper.util;

import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public final class GunPropertyDiagramsTargetCheck {

    private static final String TARGET_CLASS = "com.tacz.guns.client.gui.components.refit.GunPropertyDiagrams";
    private static final String LAMBDA_METHOD = "lambda$draw$3";
    private static final String[] LAMBDA_PARAMETER_TYPES = {
            "com.tacz.guns.api.item.IGun",
            "net.minecraft.world.item.ItemStack",
            "int",
            "int",
            "net.minecraft.client.gui.GuiGraphics",
            "net.minecraft.client.gui.Font",
            "com.tacz.guns.resource.modifier.AttachmentCacheProperty",
            "com.tacz.guns.resource.index.CommonGunIndex"
    };

    private GunPropertyDiagramsTargetCheck() {
    }

    public static void verifyTarget(Logger logger) {
        if (!FMLEnvironment.dist.isClient()) {
            return;
        }
        try {
            Class<?> targetClass = Class.forName(TARGET_CLASS);
            Method matching = null;
            for (Method method : targetClass.getDeclaredMethods()) {
                if (LAMBDA_METHOD.equals(method.getName())
                        && Modifier.isStatic(method.getModifiers())
                        && method.getReturnType() == void.class
                        && matchesParameterTypes(method)) {
                    matching = method;
                    break;
                }
            }
            if (matching == null) {
                logger.warn("TaCZ target check failed: {}.{} with the expected parameters was not found; GunPropertyDiagrams Mixin cannot apply.",
                        TARGET_CLASS, LAMBDA_METHOD);
                return;
            }
            logger.info("TaCZ target check: verified {}.{} exists. This verifies the target signature only, not Mixin injection.",
                    TARGET_CLASS, LAMBDA_METHOD);
        } catch (ClassNotFoundException e) {
            logger.warn("TaCZ target check failed: class {} was not found; GunPropertyDiagrams Mixin cannot apply.",
                    TARGET_CLASS, e);
        } catch (Throwable t) {
            logger.warn("TaCZ target check failed unexpectedly; GunPropertyDiagrams Mixin may not apply.", t);
        }
    }

    private static boolean matchesParameterTypes(Method method) {
        Class<?>[] actual = method.getParameterTypes();
        if (actual.length != LAMBDA_PARAMETER_TYPES.length) {
            return false;
        }
        for (int i = 0; i < actual.length; i++) {
            if (!LAMBDA_PARAMETER_TYPES[i].equals(actual[i].getName())) {
                return false;
            }
        }
        return true;
    }
}

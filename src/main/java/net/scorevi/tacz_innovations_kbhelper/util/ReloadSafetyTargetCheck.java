package net.scorevi.tacz_innovations_kbhelper.util;

import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public final class ReloadSafetyTargetCheck {

    private static final String TARGET_CLASS = "com.tacz.guns.item.ModernKineticGunScriptAPI";
    private static final String GET_NEEDED_AMMO = "getNeededAmmoAmount";
    private static final String PUT_AMMO_IN_MAGAZINE = "putAmmoInMagazine";

    private ReloadSafetyTargetCheck() {
    }

    public static void verifyTarget(Logger logger) {
        try {
            Class<?> targetClass = Class.forName(TARGET_CLASS);
            verifyIntMethod(targetClass, GET_NEEDED_AMMO, new Class<?>[0], logger);
            verifyIntMethod(targetClass, PUT_AMMO_IN_MAGAZINE, new Class<?>[]{int.class}, logger);
        } catch (ClassNotFoundException e) {
            logger.warn("TaCZ target check failed: class {} was not found; reload safety Mixins cannot apply.",
                    TARGET_CLASS, e);
        } catch (Throwable t) {
            logger.warn("TaCZ target check failed unexpectedly; reload safety Mixins may not apply.", t);
        }
    }

    private static void verifyIntMethod(Class<?> targetClass, String name, Class<?>[] parameterTypes, Logger logger) {
        try {
            Method method = targetClass.getMethod(name, parameterTypes);
            if (Modifier.isStatic(method.getModifiers())) {
                logger.warn("TaCZ target check failed: {}.{} is static; reload safety Mixin target no longer matches.",
                        TARGET_CLASS, name);
                return;
            }
            if (method.getReturnType() != int.class) {
                logger.warn("TaCZ target check failed: {}.{} returns {} instead of int; reload safety Mixin target no longer matches.",
                        TARGET_CLASS, name, method.getReturnType().getName());
                return;
            }
            logger.info("TaCZ target check: verified {}.{} exists on an instance and returns int. This verifies the target signature only, not Mixin injection.",
                    TARGET_CLASS, name);
        } catch (NoSuchMethodException e) {
            logger.warn("TaCZ target check failed: method {} was not found in {}; reload safety Mixin target no longer matches.",
                    name, TARGET_CLASS, e);
        }
    }
}

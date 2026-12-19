package net.scorevi.tacz_innovations_kbhelper.util;

import com.tacz.guns.resource.pojo.data.gun.GunData;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public final class AttachmentDataUtilsTargetCheck {

    private static final String TARGET_CLASS = "com.tacz.guns.util.AttachmentDataUtils";
    private static final String TARGET_METHOD = "getAmmoCountWithAttachment";
    private static final String TIER_TARGET_METHOD = "getMagExtendLevel";

    private AttachmentDataUtilsTargetCheck() {
    }

    public static void verifyTarget(Logger logger) {
        verifyStaticIntMethod(logger, TARGET_METHOD, "AmmoCapacityBonus Mixin");
        verifyStaticIntMethod(logger, TIER_TARGET_METHOD, "MagazineTierOverride Mixin");
    }

    private static void verifyStaticIntMethod(Logger logger, String methodName, String mixinName) {
        try {
            Class<?> targetClass = Class.forName(TARGET_CLASS);
            Method method = targetClass.getMethod(methodName, ItemStack.class, GunData.class);
            if (!Modifier.isStatic(method.getModifiers())) {
                logger.warn("TaCZ target check failed: {}.{}(ItemStack, GunData) is not static; {} target no longer matches.",
                        TARGET_CLASS, methodName, mixinName);
                return;
            }
            if (method.getReturnType() != int.class) {
                logger.warn("TaCZ target check failed: {}.{}(ItemStack, GunData) returns {} instead of int; {} target no longer matches.",
                        TARGET_CLASS, methodName, method.getReturnType().getName(), mixinName);
                return;
            }
            logger.info("TaCZ target check: verified {}.{}(ItemStack, GunData) exists and returns int. This verifies the target signature only, not Mixin injection.",
                    TARGET_CLASS, methodName);
        } catch (ClassNotFoundException e) {
            logger.warn("TaCZ target check failed: class {} was not found; {} cannot apply.", TARGET_CLASS, mixinName, e);
        } catch (NoSuchMethodException e) {
            logger.warn("TaCZ target check failed: method {}(ItemStack, GunData) was not found in {}; {} cannot apply.",
                    methodName, TARGET_CLASS, mixinName, e);
        } catch (Throwable t) {
            logger.warn("TaCZ target check failed unexpectedly; {} may not apply.", mixinName, t);
        }
    }
}

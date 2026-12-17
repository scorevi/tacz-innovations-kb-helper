package net.scorevi.tacz_innovations_kbhelper.util;

import com.tacz.guns.resource.pojo.data.gun.GunData;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public final class AttachmentDataUtilsTargetCheck {

    private static final String TARGET_CLASS = "com.tacz.guns.util.AttachmentDataUtils";
    private static final String TARGET_METHOD = "getAmmoCountWithAttachment";

    private AttachmentDataUtilsTargetCheck() {
    }

    public static void verifyTarget(Logger logger) {
        try {
            Class<?> targetClass = Class.forName(TARGET_CLASS);
            Method method = targetClass.getMethod(TARGET_METHOD, ItemStack.class, GunData.class);
            if (!Modifier.isStatic(method.getModifiers())) {
                logger.warn("TaCZ target check failed: {}.{}(ItemStack, GunData) is not static; AmmoCapacityBonus Mixin target no longer matches.",
                        TARGET_CLASS, TARGET_METHOD);
                return;
            }
            if (method.getReturnType() != int.class) {
                logger.warn("TaCZ target check failed: {}.{}(ItemStack, GunData) returns {} instead of int; AmmoCapacityBonus Mixin target no longer matches.",
                        TARGET_CLASS, TARGET_METHOD, method.getReturnType().getName());
                return;
            }
            logger.info("TaCZ target check: verified {}.{}(ItemStack, GunData) exists and returns int. This verifies the target signature only, not Mixin injection.",
                    TARGET_CLASS, TARGET_METHOD);
        } catch (ClassNotFoundException e) {
            logger.warn("TaCZ target check failed: class {} was not found; AmmoCapacityBonus Mixin cannot apply.", TARGET_CLASS, e);
        } catch (NoSuchMethodException e) {
            logger.warn("TaCZ target check failed: method {}(ItemStack, GunData) was not found in {}; AmmoCapacityBonus Mixin cannot apply.",
                    TARGET_METHOD, TARGET_CLASS, e);
        } catch (Throwable t) {
            logger.warn("TaCZ target check failed unexpectedly; AmmoCapacityBonus Mixin may not apply.", t);
        }
    }
}

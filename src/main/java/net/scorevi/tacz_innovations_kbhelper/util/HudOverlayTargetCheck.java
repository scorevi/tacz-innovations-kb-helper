package net.scorevi.tacz_innovations_kbhelper.util;

import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public final class HudOverlayTargetCheck {

    private static final String TARGET_CLASS = "com.tacz.guns.client.gui.overlay.GunHudOverlay";
    private static final String TARGET_METHOD = "render";

    private HudOverlayTargetCheck() {
    }

    public static void verifyTarget(Logger logger) {
        if (!FMLEnvironment.dist.isClient()) {
            return;
        }
        try {
            Class<?> targetClass = Class.forName(TARGET_CLASS);
            Method method = targetClass.getDeclaredMethod(
                    TARGET_METHOD,
                    Class.forName("net.minecraft.client.gui.GuiGraphics"),
                    Class.forName("net.minecraft.client.DeltaTracker"));
            if (Modifier.isStatic(method.getModifiers())) {
                logger.warn("TaCZ HUD tweak target check failed: {}.{} static modifier changed; HUD color Mixin target no longer matches.",
                        TARGET_CLASS, TARGET_METHOD);
                return;
            }
            if (!method.getReturnType().getName().equals("void")) {
                logger.warn("TaCZ HUD tweak target check failed: {}.{} returns {} instead of void; HUD color Mixin target no longer matches.",
                        TARGET_CLASS, TARGET_METHOD, method.getReturnType().getName());
                return;
            }
            logger.info("TaCZ HUD tweak target check: verified {}.{} exists with the expected signature. This verifies the target signature only, not Mixin injection.",
                    TARGET_CLASS, TARGET_METHOD);
        } catch (ClassNotFoundException e) {
            logger.warn("TaCZ HUD tweak target check failed: class {} was not found; related HUD color Mixin cannot apply.",
                    TARGET_CLASS, e);
        } catch (NoSuchMethodException e) {
            logger.warn("TaCZ HUD tweak target check failed: method {} with the expected parameters was not found in {}; related HUD color Mixin cannot apply.",
                    TARGET_METHOD, TARGET_CLASS, e);
        } catch (Throwable t) {
            logger.warn("TaCZ HUD tweak target check failed unexpectedly; related HUD color Mixin may not apply.",
                    t);
        }
    }
}

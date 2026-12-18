package net.scorevi.tacz_innovations_kbhelper.stat;

import net.minecraft.world.item.ItemStack;
import net.scorevi.tacz_innovations_kbhelper.config.Config;
import net.scorevi.tacz_innovations_kbhelper.core.ImmutableStatExt;
import net.scorevi.tacz_innovations_kbhelper.core.ImmutableStatKind;
import net.scorevi.tacz_innovations_kbhelper.core.ImmutableStatScaleResolver;
import net.scorevi.tacz_innovations_kbhelper.nbt.ImmutableStatExtNbtReader;

public final class ImmutableStatBonuses {

    private ImmutableStatBonuses() {
    }

    public static double getScale(ItemStack stack, ImmutableStatKind kind) {
        try {
            if (stack == null || stack.isEmpty() || kind == null) {
                return 1.0;
            }
            if (!Config.isImmutableStatBonusEnabled()) {
                return 1.0;
            }
            double maxReduction = switch (kind) {
                case RELOAD_TIME -> Config.getMaxReloadTimeReduction();
                case BOLT_TIME -> Config.getMaxBoltTimeReduction();
                case SPRINT_TIME -> Config.getMaxSprintTimeReduction();
                case DRAW_TIME -> Config.getMaxDrawTimeReduction();
            };
            if (!Double.isFinite(maxReduction) || maxReduction <= 0.0) {
                return 1.0;
            }
            ImmutableStatExt ext = ImmutableStatExtNbtReader.read(stack);
            double parsedScale = ext.scaleFor(kind);
            return ImmutableStatScaleResolver.effectiveScale(parsedScale, true, maxReduction);
        } catch (Throwable t) {
            return 1.0;
        }
    }

    public static float scaleSeconds(ItemStack stack, ImmutableStatKind kind, float originalSeconds) {
        try {
            double scale = getScale(stack, kind);
            return ImmutableStatScaleResolver.scaleSeconds(originalSeconds, scale);
        } catch (Throwable t) {
            return originalSeconds;
        }
    }

    public static long scaleMillis(ItemStack stack, ImmutableStatKind kind, long originalMillis) {
        try {
            double scale = getScale(stack, kind);
            return ImmutableStatScaleResolver.scaleMillis(originalMillis, scale);
        } catch (Throwable t) {
            return originalMillis;
        }
    }
}

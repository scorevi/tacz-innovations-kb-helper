package net.scorevi.tacz_innovations_kbhelper.mixin;

import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.scorevi.tacz_innovations_kbhelper.collision.ProjectileWallVisualClipContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ProjectileUtil.class)
public abstract class ProjectileUtilMixin {

    @Redirect(
            method = "getHitResult",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"
            ),
            require = 0,
            expect = 1
    )
    private static BlockHitResult taczInnovationsKbHelper$clipWithVisualWalls(Level level, ClipContext context) {
        try {
            if (context != null && !(context instanceof ProjectileWallVisualClipContext)) {
                ClipContextAccessor accessor = (ClipContextAccessor) (Object) context;
                if (accessor.taczInnovationsKbHelper$getBlock() == ClipContext.Block.COLLIDER) {
                    ClipContext visual = new ProjectileWallVisualClipContext(context.getFrom(), context.getTo(),
                            accessor.taczInnovationsKbHelper$getFluid(),
                            accessor.taczInnovationsKbHelper$getCollisionContext());
                    return level.clip(visual);
                }
            }
        } catch (Throwable ignored) {
        }
        return level.clip(context);
    }
}

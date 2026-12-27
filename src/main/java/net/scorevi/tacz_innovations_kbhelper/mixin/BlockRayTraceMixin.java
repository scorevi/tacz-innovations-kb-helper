package net.scorevi.tacz_innovations_kbhelper.mixin;

import net.minecraft.world.level.ClipContext;
import net.scorevi.tacz_innovations_kbhelper.collision.ProjectileWallVisualClipContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets = "com.tacz.guns.util.block.BlockRayTrace", remap = false)
public abstract class BlockRayTraceMixin {

    @ModifyVariable(method = "rayTraceBlocks", at = @At("HEAD"), argsOnly = true, index = 1, require = 0, expect = 1)
    private static ClipContext taczInnovationsKbHelper$useVisualWallClip(ClipContext original) {
        try {
            if (original == null || original instanceof ProjectileWallVisualClipContext) {
                return original;
            }
            ClipContextAccessor accessor = (ClipContextAccessor) (Object) original;
            if (accessor.taczInnovationsKbHelper$getBlock() != ClipContext.Block.COLLIDER) {
                return original;
            }
            return new ProjectileWallVisualClipContext(original.getFrom(), original.getTo(),
                    accessor.taczInnovationsKbHelper$getFluid(),
                    accessor.taczInnovationsKbHelper$getCollisionContext());
        } catch (Throwable t) {
            return original;
        }
    }
}

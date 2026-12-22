package net.scorevi.tacz_innovations_kbhelper.mixin;

import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClipContext.class)
public interface ClipContextAccessor {

    @Accessor("block")
    ClipContext.Block taczInnovationsKbHelper$getBlock();

    @Accessor("fluid")
    ClipContext.Fluid taczInnovationsKbHelper$getFluid();

    @Accessor("collisionContext")
    CollisionContext taczInnovationsKbHelper$getCollisionContext();
}

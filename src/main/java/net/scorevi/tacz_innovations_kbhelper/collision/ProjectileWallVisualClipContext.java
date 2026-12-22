package net.scorevi.tacz_innovations_kbhelper.collision;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.entity.Entity;

public final class ProjectileWallVisualClipContext extends ClipContext {

    private static final double WALL_VISUAL_HEIGHT = 1.0d;

    private final CollisionContext collisionContext;

    public ProjectileWallVisualClipContext(Vec3 from, Vec3 to, Fluid fluid, Entity entity) {
        super(from, to, Block.VISUAL, fluid, entity);
        this.collisionContext = entity != null ? CollisionContext.of(entity) : CollisionContext.empty();
    }

    public ProjectileWallVisualClipContext(Vec3 from, Vec3 to, Fluid fluid, CollisionContext collisionContext) {
        super(from, to, Block.VISUAL, fluid, collisionContext == null ? CollisionContext.empty() : collisionContext);
        this.collisionContext = collisionContext == null ? CollisionContext.empty() : collisionContext;
    }

    @Override
    public VoxelShape getBlockShape(BlockState state, BlockGetter level, BlockPos pos) {
        try {
            if (state.getBlock() instanceof WallBlock) {
                return capWallHeight(state.getCollisionShape(level, pos, collisionContext));
            }
            return state.getCollisionShape(level, pos, collisionContext);
        } catch (Throwable t) {
            try {
                return state.getCollisionShape(level, pos, collisionContext);
            } catch (Throwable ignored) {
                return Shapes.empty();
            }
        }
    }

    private static VoxelShape capWallHeight(VoxelShape original) {
        if (original == null || original.isEmpty()) {
            return Shapes.empty();
        }
        VoxelShape capped = Shapes.empty();
        for (AABB box : original.toAabbs()) {
            if (box == null || box.minY >= WALL_VISUAL_HEIGHT) {
                continue;
            }
            double maxY = Math.min(box.maxY, WALL_VISUAL_HEIGHT);
            if (maxY <= box.minY + 1.0E-7d) {
                continue;
            }
            AABB clipped = new AABB(box.minX, box.minY, box.minZ, box.maxX, maxY, box.maxZ);
            capped = Shapes.joinUnoptimized(capped, Shapes.create(clipped), BooleanOp.OR);
        }
        return capped.optimize();
    }
}

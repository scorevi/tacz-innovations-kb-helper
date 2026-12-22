package net.scorevi.tacz_innovations_kbhelper.collision;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ProjectileWallVisualClipContext extends ClipContext {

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
            if (state.getBlock() instanceof WallBlock || state.getBlock() instanceof CrossCollisionBlock) {
                // WallBlock/CrossCollisionBlock (walls, fences, panes, iron bars) outline shapes match
                // their visible models (post 16px, low wall arms 14px, tall arms 16px); their collision
                // shapes are inflated to 24px (1.5 blocks) for player/mob movement.
                VoxelShape outline = state.getShape(level, pos, collisionContext);
                if (outline != null) {
                    return outline;
                }
            }
            if (state.getBlock() instanceof FenceGateBlock) {
                if (state.hasProperty(FenceGateBlock.OPEN) && state.getValue(FenceGateBlock.OPEN)) {
                    return state.getCollisionShape(level, pos, collisionContext);
                }
                VoxelShape outline = state.getShape(level, pos, collisionContext);
                if (outline != null) {
                    return outline;
                }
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
}

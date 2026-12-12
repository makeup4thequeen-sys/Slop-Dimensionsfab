package com.slopdims;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Right-click the ground (or a wall) to summon a 3x3 portal in front of you.
 * No frame needed, and the key is not used up.
 */
public class PortalKeyItem extends Item {
    private final Block portal;

    public PortalKeyItem(final Properties properties, final Block portal) {
        super(properties);
        this.portal = portal;
    }

    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final Level level = context.getLevel();
        final BlockPos base = context.getClickedPos().relative(context.getClickedFace());

        // The portal faces the player: it runs along X when looking north/south, along Z otherwise.
        final Direction.Axis axis = context.getHorizontalDirection().getAxis() == Direction.Axis.Z
            ? Direction.Axis.X : Direction.Axis.Z;
        final BlockState state = portal.defaultBlockState().setValue(SlopPortalBlock.AXIS, axis);

        boolean placed = false;
        for (int width = -1; width <= 1; width++) {
            for (int height = 0; height < 3; height++) {
                final BlockPos pos = axis == Direction.Axis.X
                    ? base.offset(width, height, 0)
                    : base.offset(0, height, width);
                if (level.getBlockState(pos).isAir()) {
                    if (!level.isClientSide()) {
                        level.setBlock(pos, state, Block.UPDATE_ALL);
                    }
                    placed = true;
                }
            }
        }
        if (placed && !level.isClientSide() && context.getPlayer() != null
                && portal == SlopDims.JUMBLE_PORTAL) {
            final String dimension = level.dimension().location().getPath();
            if (dimension.equals("jumble") || dimension.equals("limbo") || dimension.equals("lust")
                    || dimension.equals("gluttony") || dimension.equals("greed") || dimension.equals("wrath")
                    || dimension.equals("heresy") || dimension.equals("violence") || dimension.equals("fraud")) {
                context.getItemInHand().shrink(1);
            }
        }
        return placed ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }
}

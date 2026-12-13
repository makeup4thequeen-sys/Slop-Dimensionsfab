package com.slopdims;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Lights obsidian-bounded, non-rectangular vertical portal openings. */
public final class FlexibleNetherPortalIgniter {
    private static final int MAX_INTERIOR_BLOCKS = 512;

    private FlexibleNetherPortalIgniter() {}

    public static InteractionResult onUseBlock(final net.minecraft.world.entity.player.Player player,
            final Level level, final net.minecraft.world.InteractionHand hand, final BlockHitResult hit) {
        if (level.isClientSide() || player.isSpectator()
                || !player.getItemInHand(hand).is(Items.FLINT_AND_STEEL)
                || !level.getBlockState(hit.getBlockPos()).is(Blocks.OBSIDIAN)) {
            return InteractionResult.PASS;
        }

        for (final Direction.Axis axis : List.of(Direction.Axis.X, Direction.Axis.Z)) {
            for (final Direction direction : List.of(Direction.UP, Direction.DOWN,
                    axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH,
                    axis == Direction.Axis.X ? Direction.WEST : Direction.NORTH)) {
                final BlockPos seed = hit.getBlockPos().relative(direction);
                final Set<BlockPos> interior = findEnclosedArea(level, seed, hit.getBlockPos(), axis);
                if (interior != null) {
                    final BlockState portal = SlopDims.FLEXIBLE_NETHER_PORTAL.defaultBlockState()
                        .setValue(NetherPortalBlock.AXIS, axis);
                    for (final BlockPos pos : interior) {
                        level.setBlock(pos, portal, 3);
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.PASS;
    }

    /**
     * Flood-fills one vertical plane. Every edge of the empty region must be
     * obsidian; water and other replaceable blocks inside are replaced by portal.
     */
    private static Set<BlockPos> findEnclosedArea(final Level level, final BlockPos seed,
            final BlockPos clickedFrame, final Direction.Axis axis) {
        if (!isReplaceable(level.getBlockState(seed))) return null;

        final Direction sideA = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
        final Direction sideB = sideA.getOpposite();
        final ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        final Set<BlockPos> visited = new HashSet<>();
        final Set<BlockPos> boundary = new HashSet<>();
        queue.add(seed);
        visited.add(seed);

        while (!queue.isEmpty()) {
            final BlockPos pos = queue.removeFirst();
            if (visited.size() > MAX_INTERIOR_BLOCKS) return null;

            for (final Direction direction : List.of(Direction.UP, Direction.DOWN, sideA, sideB)) {
                final BlockPos next = pos.relative(direction);
                final BlockState state = level.getBlockState(next);
                if (state.is(Blocks.OBSIDIAN)) {
                    boundary.add(next);
                } else if (isReplaceable(state)) {
                    if (visited.add(next)) queue.addLast(next);
                } else {
                    return null;
                }
            }
        }

        if (!boundary.contains(clickedFrame) || boundary.size() < 4) return null;
        return visited;
    }

    private static boolean isReplaceable(final BlockState state) {
        return state.isAir() || state.canBeReplaced();
    }
}

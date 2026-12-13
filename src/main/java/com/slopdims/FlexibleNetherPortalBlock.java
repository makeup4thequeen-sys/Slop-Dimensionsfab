package com.slopdims;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Nether portal block that keeps its shape when the surrounding frame is not
 * a vanilla rectangle. Entity collision and dimension travel remain vanilla.
 */
public class FlexibleNetherPortalBlock extends NetherPortalBlock {
    public FlexibleNetherPortalBlock(final Properties properties) {
        super(properties);
    }

    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level,
            final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour,
            final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        return state;
    }
}

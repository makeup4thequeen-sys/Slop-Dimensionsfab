package com.slopdims;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.server.level.ServerLevel;

/** Independent animated Alpha-era lava. It never aliases or replaces vanilla lava. */
// Source and flowing states each explicitly implement FlowingFluid's required cleanup hook.
public abstract class AlphaLavaFluid extends FlowingFluid {
    @Override public Fluid getFlowing() { return SlopDims.ALPHA_LAVA_FLOWING; }
    @Override public Fluid getSource() { return SlopDims.ALPHA_LAVA_STILL; }
    @Override public boolean isSame(Fluid fluid) {
        return fluid == SlopDims.ALPHA_LAVA_STILL || fluid == SlopDims.ALPHA_LAVA_FLOWING;
    }
    @Override public Item getBucket() { return SlopDims.ALPHA_LAVA_BUCKET; }
    @Override protected int getSlopeFindDistance(LevelReader level) { return 2; }
    @Override public int getDropOff(LevelReader level) { return 2; }
    @Override public int getTickDelay(LevelReader level) { return 30; }
    @Override protected boolean canConvertToSource(ServerLevel level) { return false; }
    @Override public boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, Fluid fluid, Direction direction) {
        return direction == Direction.DOWN && !isSame(fluid);
    }
    @Override protected BlockState createLegacyBlock(FluidState state) {
        return SlopDims.ALPHA_LAVA.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
    }
    @Override protected float getExplosionResistance() { return 100.0F; }
    @Override public Optional<SoundEvent> getPickupSound() { return Optional.of(SoundEvents.BUCKET_FILL_LAVA); }

    public static final class Flowing extends AlphaLavaFluid {
    @Override public void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
        BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        Block.dropResources(state, level, pos, blockEntity);
    }
        @Override protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }
        @Override public int getAmount(FluidState state) { return state.getValue(LEVEL); }
        @Override public boolean isSource(FluidState state) { return false; }
    }

    public static final class Source extends AlphaLavaFluid {
    @Override public void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
        BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        Block.dropResources(state, level, pos, blockEntity);
    }
        @Override public int getAmount(FluidState state) { return 8; }
        @Override public boolean isSource(FluidState state) { return true; }
    }
}

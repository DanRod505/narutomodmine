package com.projetoshinobi.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** Lanterna de papel, pendurada ou em pé. Diferente da lanterna do jogo, também para em mesas baixas e lajes. */
public class ChochinBlock extends LanternBlock implements Support.Resting {
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 13, 14);

    public ChochinBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(Support.PROPERTY, Support.FULL));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(Support.PROPERTY);
    }

    @Override
    public BlockState rested(BlockState state, BlockGetter level, BlockPos pos) {
        return state.setValue(Support.PROPERTY, state.getValue(HANGING) ? Support.FULL : Support.of(level, pos.below()));
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return super.canSurvive(state, level, pos)
                || !state.getValue(HANGING) && Support.of(level, pos.below()) != Support.FULL;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : rested(state, context.getLevel(), context.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction side, BlockPos otherPos, BlockState other, RandomSource random) {
        BlockState next = super.updateShape(state, level, ticks, pos, side, otherPos, other, random);
        return side == Direction.DOWN && next.is(this) ? rested(next, level, pos) : next;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(Support.PROPERTY).lower(SHAPE);
    }
}

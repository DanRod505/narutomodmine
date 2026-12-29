package com.projetoshinobi.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** Peça de dois blocos que fica em pé no chão. As duas metades descem juntas. */
public class TallStandingBlock extends TallDecorBlock implements Support.Resting {
    private final VoxelShape shape;

    public TallStandingBlock(Properties properties, VoxelShape shape) {
        super(properties, shape);
        this.shape = shape;
        registerDefaultState(defaultBlockState().setValue(Support.PROPERTY, Support.FULL));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new TallStandingBlock(p, shape));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(Support.PROPERTY);
    }

    @Override
    public BlockState rested(BlockState state, BlockGetter level, BlockPos pos) {
        return state.setValue(Support.PROPERTY, Support.of(level, pos.below(state.getValue(HALF) == DoubleBlockHalf.LOWER ? 1 : 2)));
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
        return state.getValue(Support.PROPERTY).lower(super.getShape(state, level, pos, context));
    }
}

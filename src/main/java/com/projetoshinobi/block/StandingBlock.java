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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Peça que fica em pé. Sobre a mesa baixa ou uma laje, desce até encostar. */
public class StandingBlock extends DecorBlock implements Support.Resting {
    private final VoxelShape shape;

    public StandingBlock(Properties properties, VoxelShape shape) {
        super(properties, shape);
        this.shape = shape;
        registerDefaultState(defaultBlockState().setValue(Support.PROPERTY, Support.FULL));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new StandingBlock(p, shape));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(Support.PROPERTY);
    }

    @Override
    public BlockState rested(BlockState state, BlockGetter level, BlockPos pos) {
        return state.setValue(Support.PROPERTY, Support.of(level, pos.below()));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return rested(super.getStateForPlacement(context), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction side, BlockPos otherPos, BlockState other, RandomSource random) {
        return side == Direction.DOWN ? rested(state, level, pos) : state;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(Support.PROPERTY).lower(super.getShape(state, level, pos, context));
    }

    /** Uma peça que desceu não tampa mais as faces dos vizinhos. */
    @Override
    protected VoxelShape getOcclusionShape(BlockState state) {
        return state.getValue(Support.PROPERTY) == Support.FULL ? super.getOcclusionShape(state) : Shapes.empty();
    }
}

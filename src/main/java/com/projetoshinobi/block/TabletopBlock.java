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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Peça que fica em cima de móveis. Sobre a mesa baixa, desce até encostar no tampo. */
public class TabletopBlock extends DecorBlock {
    public static final BooleanProperty LOW = BooleanProperty.create("baixo");
    private final VoxelShape shape;

    public TabletopBlock(Properties properties, VoxelShape shape) {
        super(properties, shape);
        this.shape = shape;
        registerDefaultState(defaultBlockState().setValue(LOW, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new TabletopBlock(p, shape));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LOW);
    }

    public static BlockState resting(BlockState state, BlockState below) {
        return state.setValue(LOW, below.getBlock() instanceof TableBlock);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return resting(super.getStateForPlacement(context), context.getLevel().getBlockState(context.getClickedPos().below()));
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction side, BlockPos otherPos, BlockState other, RandomSource random) {
        return side == Direction.DOWN ? resting(state, other) : state;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape normal = super.getShape(state, level, pos, context);
        return state.getValue(LOW) ? normal.move(0, (TableBlock.TOP - 16) / 16.0, 0) : normal;
    }
}

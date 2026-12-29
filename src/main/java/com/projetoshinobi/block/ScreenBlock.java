package com.projetoshinobi.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** Biombo. As folhas vizinhas dobram para lados opostos, então uma fileira fica emendada em zigue-zague. */
public class ScreenBlock extends TallStandingBlock {
    public static final BooleanProperty FOLDED = BooleanProperty.create("dobra");
    private final VoxelShape shape;

    public ScreenBlock(Properties properties, VoxelShape shape) {
        super(properties, shape);
        this.shape = shape;
        registerDefaultState(defaultBlockState().setValue(FOLDED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new ScreenBlock(p, shape));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FOLDED);
    }

    public static BlockState folded(BlockState state, BlockPos pos) {
        return state.setValue(FOLDED, Math.floorMod(pos.getX() + pos.getZ(), 2) == 1);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : folded(state, context.getClickedPos());
    }
}

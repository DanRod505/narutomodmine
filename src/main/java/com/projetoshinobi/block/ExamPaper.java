package com.projetoshinobi.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** A folha avulsa usa zero. A sala de exames distribui os lugares de 01 a 72. */
public final class ExamPaper extends StandingBlock {
    public static final IntegerProperty SEAT = IntegerProperty.create("lugar", 0, 72);

    public ExamPaper(Properties properties) {
        super(properties, Block.box(0, 0, 0, 16, 2, 16));
        registerDefaultState(defaultBlockState().setValue(SEAT, 0));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(ExamPaper::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SEAT);
    }
}

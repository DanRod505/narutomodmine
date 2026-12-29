package com.projetoshinobi.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Altura do que está embaixo de uma peça. A peça desce a diferença, para encostar em mesas baixas e lajes. */
public enum Support implements StringRepresentable {
    FULL("cheio", 16),
    TABLE("mesa", TableBlock.TOP),
    SLAB("laje", 8);

    public static final EnumProperty<Support> PROPERTY = EnumProperty.create("apoio", Support.class);

    private final String name;
    private final int top;

    Support(String name, int top) {
        this.name = name;
        this.top = top;
    }

    /** Mede o topo do bloco de baixo, no meio dele. Vale para qualquer bloco, do mod ou não. */
    public static Support of(BlockGetter level, BlockPos below) {
        double top = level.getBlockState(below).getShape(level, below).max(Direction.Axis.Y, 0.5, 0.5) * 16;
        for (Support support : values()) {
            if (Math.abs(top - support.top) < 0.01) {
                return support;
            }
        }
        return FULL;
    }

    public VoxelShape lower(VoxelShape shape) {
        return this == FULL ? shape : shape.move(0, (top - 16) / 16.0, 0);
    }

    /** O estado que a peça deve ter no lugar em que está. Quem não se apoia em nada fica igual. */
    public static BlockState settle(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getBlock() instanceof Resting piece ? piece.rested(state, level, pos) : state;
    }

    /** Peça que fica em pé sobre outro bloco. */
    public interface Resting {
        BlockState rested(BlockState state, BlockGetter level, BlockPos pos);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}

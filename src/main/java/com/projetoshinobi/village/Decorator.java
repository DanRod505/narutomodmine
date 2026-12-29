package com.projetoshinobi.village;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Supplier;

import com.projetoshinobi.block.PipeBlock;
import com.projetoshinobi.block.ScreenBlock;
import com.projetoshinobi.block.Support;
import com.projetoshinobi.block.TableBlock;
import com.projetoshinobi.block.TallDecorBlock;
import com.projetoshinobi.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.FluidState;
import org.jspecify.annotations.Nullable;

/**
 * Ferramentas de quem mobilia um prédio já construído. Trabalha no rascunho, em coordenadas locais do prédio,
 * e nunca cobre uma placa de sala, a parede que a segura nem um letreiro.
 */
final class Decorator {
    private final Map<BlockPos, BlockState> blocks;
    private final BlockPos base;
    private final Set<BlockPos> reserved;

    /** offsetX: onde fica o x = 0 do prédio em relação ao eixo da avenida. */
    Decorator(NorthAxis site, int offsetX) {
        blocks = site.blocks();
        base = NorthAxis.BASE.offset(offsetX, 0, 0);
        reserved = new HashSet<>(site.frames());
        reserved.addAll(RoomSigns.cells());
    }

    private BlockPos at(int x, int y, int z) {
        return base.offset(x, y, z);
    }

    BlockState get(int x, int y, int z) {
        return blocks.getOrDefault(at(x, y, z), Blocks.AIR.defaultBlockState());
    }

    boolean is(int x, int y, int z, Block block) {
        return get(x, y, z).is(block);
    }

    boolean air(int x, int y, int z) {
        return get(x, y, z).isAir();
    }

    boolean solid(int x, int y, int z) {
        return get(x, y, z).isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    boolean free(int x, int y, int z) {
        return air(x, y, z) && !reserved.contains(at(x, y, z));
    }

    void set(int x, int y, int z, BlockState state) {
        if (!reserved.contains(at(x, y, z))) {
            blocks.put(at(x, y, z), state);
        }
    }

    void set(int x, int y, int z, Block block) {
        set(x, y, z, block.defaultBlockState());
    }

    void box(int x0, int y0, int z0, int x1, int y1, int z1, Block block) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                for (int y = y0; y <= y1; y++) {
                    set(x, y, z, block);
                }
            }
        }
    }

    /** Piso de tatame, em faixas de dois blocos separadas por uma borda. */
    void mats(int x0, int y, int z0, int x1, int z1) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                put(x, y, z, ModBlocks.TATAMI, Math.floorMod(x, 2) == 0 ? Direction.NORTH : Direction.SOUTH);
            }
        }
    }

    void clear(int x0, int y0, int z0, int x1, int y1, int z1) {
        box(x0, y0, z0, x1, y1, z1, Blocks.AIR);
    }

    static BlockState facing(Block block, Direction front) {
        BlockState state = block.defaultBlockState();
        return state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                ? state.setValue(BlockStateProperties.HORIZONTAL_FACING, front) : state;
    }

    /** Peça com frente. As de dois blocos ganham as duas metades. */
    void put(int x, int y, int z, Supplier<? extends Block> block, Direction front) {
        BlockState state = facing(block.get(), front);
        if (block.get() instanceof TallDecorBlock) {
            if (free(x, y, z) && free(x, y + 1, z)) {
                set(x, y, z, state);
                set(x, y + 1, z, state.setValue(TallDecorBlock.HALF, DoubleBlockHalf.UPPER));
            }
            return;
        }
        set(x, y, z, state);
    }

    void put(int x, int y, int z, Supplier<? extends Block> block) {
        put(x, y, z, block, Direction.SOUTH);
    }

    /** Preenche uma fileira ou um bloco de peças iguais. */
    void fill(int x0, int y0, int z0, int x1, int y1, int z1, Supplier<? extends Block> block, Direction front) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                for (int y = y0; y <= y1; y++) {
                    put(x, y, z, block, front);
                }
            }
        }
    }

    /** Peça de parede: só entra em um lugar livre com parede inteira atrás. */
    boolean wall(int x, int y, int z, Supplier<? extends Block> block, Direction front) {
        Direction back = front.getOpposite();
        int bx = x + back.getStepX();
        int bz = z + back.getStepZ();
        boolean tall = block.get() instanceof TallDecorBlock;
        if (!free(x, y, z) || !solid(bx, y, bz) || tall && (!free(x, y + 1, z) || !solid(bx, y + 1, bz))) {
            return false;
        }
        put(x, y, z, block, front);
        return true;
    }

    /** Altura da primeira peça acima do piso, ou -1. */
    private int ceiling(int x, int y, int z) {
        for (int h = y; h < y + 24; h++) {
            if (!air(x, h, z)) {
                return h;
            }
        }
        return -1;
    }

    /** Luminária pendurada por uma corrente que vem do teto. y é a altura da luminária. */
    void hang(int x, int y, int z, Supplier<? extends Block> lamp) {
        int top = ceiling(x, y, z);
        if (top <= y || !free(x, y, z) || !solid(x, top, z)) {
            return;
        }
        for (int h = y + 1; h < top; h++) {
            set(x, h, z, Blocks.IRON_CHAIN);
        }
        BlockState state = lamp.get().defaultBlockState();
        set(x, y, z, state.hasProperty(BlockStateProperties.HANGING)
                ? state.setValue(BlockStateProperties.HANGING, true) : state);
    }

    /** Painel de luz encostado no teto, procurado a partir de y. */
    void panel(int x, int y, int z) {
        int top = ceiling(x, y, z);
        if (top > y && solid(x, top, z)) {
            set(x, top - 1, z, ModBlocks.KUMIKO.get());
        }
    }

    /** Pano de porta logo abaixo da verga de uma passagem aberta. */
    void noren(int x0, int z0, int x1, int z1, int y, Supplier<? extends Block> cloth, Direction front) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                if (free(x, y, z) && !air(x, y + 1, z)) {
                    put(x, y, z, cloth, front);
                }
            }
        }
    }

    /** Guarda-corpo de cobre onde o piso termina em um vão com queda. floor é a camada do piso. */
    void rails(int floor, int x0, int z0, int x1, int z1) {
        int y = floor + 1;
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                if (!solid(x, floor, z) || !free(x, y, z) || !air(x, y + 1, z)) {
                    continue;
                }
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    int nx = x + side.getStepX();
                    int nz = z + side.getStepZ();
                    if (air(nx, floor, nz) && air(nx, floor - 1, nz) && air(nx, y, nz)) {
                        // Aberto, o alçapão fica em pé no lado oposto ao da frente.
                        set(x, y, z, facing(Blocks.WAXED_COPPER_TRAPDOOR, side.getOpposite())
                                .setValue(BlockStateProperties.OPEN, true));
                        break;
                    }
                }
            }
        }
    }

    /** Reforço de luz invisível entre as luminárias, para nenhum canto ficar escuro. */
    void glow(int x0, int z0, int x1, int z1, int floor, BiPredicate<Integer, Integer> inside) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                boolean low = Math.floorMod(x, 5) == 0 && Math.floorMod(z, 5) == 0;
                boolean high = Math.floorMod(x, 6) == 0 && Math.floorMod(z, 6) == 0;
                if (!low && !high || !inside.test(x, z)) {
                    continue;
                }
                int y = floor + (low ? 3 : 9);
                for (int shift : new int[] {0, 1, -1}) {
                    if (free(x + shift, y, z)) {
                        set(x + shift, y, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, low ? 14 : 12));
                        break;
                    }
                }
            }
        }
    }

    /** Tira os pedaços de neon com menos de três blocos seguidos, que nas paredes curvas parecem luz quebrada. */
    void trimNeon(int x0, int y0, int z0, int x1, int y1, int z1, Block neon) {
        Set<BlockPos> loose = new HashSet<>();
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                for (int y = y0; y <= y1; y++) {
                    BlockState state = get(x, y, z);
                    if (!state.is(neon)) {
                        continue;
                    }
                    Direction along = state.getValue(BlockStateProperties.HORIZONTAL_FACING).getClockWise();
                    int length = 1;
                    for (int way : new int[] {-1, 1}) {
                        for (int i = way; get(x + i * along.getStepX(), y, z + i * along.getStepZ()) == state; i += way) {
                            length++;
                        }
                    }
                    if (length < 3) {
                        loose.add(at(x, y, z));
                    }
                }
            }
        }
        loose.forEach(pos -> blocks.put(pos, Blocks.AIR.defaultBlockState()));
    }

    /** Junta as mesas baixas vizinhas, desce para o tampo o que está em cima delas e dobra os biombos. */
    static void settle(Map<BlockPos, BlockState> blocks) {
        BlockGetter view = new BlockGetter() {
            @Override
            public BlockState getBlockState(BlockPos pos) {
                return blocks.getOrDefault(pos, Blocks.AIR.defaultBlockState());
            }

            @Override
            public FluidState getFluidState(BlockPos pos) {
                return getBlockState(pos).getFluidState();
            }

            @Override
            public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
                return null;
            }

            @Override
            public int getHeight() {
                return EmptyBlockGetter.INSTANCE.getHeight();
            }

            @Override
            public int getMinY() {
                return EmptyBlockGetter.INSTANCE.getMinY();
            }
        };
        for (var entry : blocks.entrySet()) {
            BlockState state = Support.settle(entry.getValue(), view, entry.getKey());
            if (state.getBlock() instanceof TableBlock table) {
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    state = table.joined(state, side, view.getBlockState(entry.getKey().relative(side)));
                }
            } else if (state.getBlock() instanceof ScreenBlock) {
                state = ScreenBlock.folded(state, entry.getKey());
            }
            entry.setValue(state);
        }
    }

    /** Liga cercas e tubos aos vizinhos, porque a construção não avisa um bloco do outro. */
    void connect(int x0, int y0, int z0, int x1, int y1, int z1) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                for (int y = y0; y <= y1; y++) {
                    BlockState state = get(x, y, z);
                    boolean pipe = state.getBlock() instanceof PipeBlock;
                    if (!pipe && !(state.getBlock() instanceof FenceBlock)) {
                        continue;
                    }
                    for (Direction side : Direction.values()) {
                        var property = net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.get(side);
                        if (state.hasProperty(property)) {
                            int nx = x + side.getStepX();
                            int ny = y + side.getStepY();
                            int nz = z + side.getStepZ();
                            state = state.setValue(property, get(nx, ny, nz).is(state.getBlock()) || !pipe && solid(nx, ny, nz));
                        }
                    }
                    set(x, y, z, state);
                }
            }
        }
    }
}

package com.projetoshinobi.village;

import com.projetoshinobi.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.world.level.block.Blocks.*;

/** Coordenadas locais da planta V2. Cada núcleo sobe pelo sul e retorna pelo norte. */
final class MansionAccess {
    private final Decorator d;

    private MansionAccess(NorthAxis site) {
        d = new Decorator(site, 0);
    }

    static void build(NorthAxis site) {
        MansionAccess a = new MansionAccess(site);
        a.tower(0, 17, new int[]{0, 13, 28, 42});
        for (int side : new int[]{-1, 1}) {
            a.tower(side * 35, 11, new int[]{0, 13, 23});
            for (int floor : new int[]{0, 13}) a.gallery(side, floor);
        }
        // M04 ganha duas estantes embutidas entre os pilares da escada.
        for (int x : new int[]{-39, -35}) {
            a.d.box(x, 2, 14, x + 2, 4, 14, BOOKSHELF);
            a.d.put(x + 1, 4, 14, ModBlocks.ROLLS, Direction.SOUTH);
        }
        // M08 fica de frente para a nova divisória. A passagem para a galeria fica livre.
        a.d.box(-39, 15, 14, -32, 18, 14, DARK_OAK_PLANKS);
        a.d.box(-38, 16, 14, -33, 17, 14, DARK_PRISMARINE);
        a.d.box(-39, 19, 14, -32, 19, 14, DARK_OAK_PLANKS);
        a.d.put(-37, 16, 14, ModBlocks.DRILL_0, Direction.SOUTH);
        a.d.put(-36, 16, 14, ModBlocks.DRILL_1, Direction.SOUTH);
        a.d.put(-35, 16, 14, ModBlocks.DRILL_2, Direction.SOUTH);
    }

    private void tower(int x, int z, int[] floors) {
        boolean main = x == 0;
        int width = main ? 3 : 2;
        int back = main ? 6 : 4;
        // Retira os lances antigos, inclusive a borda do vão em cada laje.
        for (int i = 1; i < floors.length; i++) {
            int y = floors[i - 1], top = floors[i];
            int end = x + top - y - 8;
            d.clear(x - 7, y + 1, z - 2, end, top - 1, z + 2);
            d.box(end - 3, top, z - 2, end, top, z + 2,
                    i == floors.length - 1 ? SMOOTH_SANDSTONE : BIRCH_PLANKS);
            d.clear(end - 4, top + 1, z - 2, end, top + 1, z + 2);
        }
        for (int i = 1; i < floors.length; i++) {
            int y = floors[i - 1], top = floors[i];
            boolean roof = i == floors.length - 1;
            // A última volta central passa ao sul da base de ferro do ornamento da cúpula.
            int middle = main ? z - (roof ? 1 : 2) : z;
            int w = main && roof ? 2 : width;
            int north = middle - w, south = middle + w;
            d.clear(x - 4, y + 1, north, x + back, top - 1, south);
            if (main && roof) d.clear(x - 4, y + 1, z - 5, x + back, top - 1, north - 1);
            int start = x - 4;
            int up = (top - y + 1) / 2;
            int turn = start + up;
            int landing = y + up;
            // Dois lances com o teto aberto nos quatro últimos degraus.
            for (int j = 0; j < up; j++) {
                step(start + j, y + j + 1, middle + 1, south, Direction.EAST);
            }
            d.box(turn, landing, north, x + back, landing, south, STRIPPED_SPRUCE_LOG);

            for (int j = 0; j < top - landing; j++) {
                int sx = turn - 1 - j;
                step(sx, landing + j + 1, north, middle - 1, Direction.WEST);
                if (landing + j + 1 >= top - 4 && landing + j + 1 < top)
                    d.clear(sx, top, north, sx, top, middle - 1);
            }
            // Fecha o espaço sob o retorno no térreo e protege o fundo do vão nos demais pisos.
            int barrier = i == 1 ? start : x + 2;
            if (i == 1) d.box(start, y + 5, north, start, top - 1, middle - 1, STRIPPED_DARK_OAK_LOG);
            d.box(barrier, y + 1, north, barrier, y + 4, middle - 1, STRIPPED_DARK_OAK_LOG);
            d.box(barrier, y + 2, north, barrier, y + 3, middle - 1, SMOOTH_SANDSTONE);
            if (main && roof) {
                d.box(barrier, y + 1, z - 5, barrier, y + 4, north - 1, STRIPPED_DARK_OAK_LOG);
            }
            // Divisória, parede do fundo e painéis laterais.
            panel(start, turn - 1, y, top, middle);
            panel(start - 1, x + back, y, top, south + 1);
            if (main && roof) {
                // Não fechar a chegada do andar anterior nem recortar o ornamento da fachada.
                panel(start - 1, x + back, y + 5, top, north - 1);
                d.box(start, y + 1, middle - 1, turn - 1, y + 2, middle - 1, DARK_OAK_PLANKS);
            } else {
                panel(start - 1, x + back, y, top, north - 1);
            }
            for (int j = north; j <= south; j++) {
                d.box(x + back + 1, y + 1, j, x + back + 1, top - 1, j, STRIPPED_DARK_OAK_LOG);
                if (j != middle) d.box(x + back + 1, landing + 1, j, x + back + 1, landing + 3, j, SMOOTH_SANDSTONE);
            }
            d.set(x + back + 1, landing + 2, middle, OCHRE_FROGLIGHT);
            d.set(start, y + 2, middle, OCHRE_FROGLIGHT);
            d.set(start, top - 2, middle, OCHRE_FROGLIGHT);
            // Faixa de madeira laqueada embutida no painel, sem estreitar o lance.
            for (int j = 0; j < up; j++) {
                d.set(start + j, y + j + 2, south + 1, STRIPPED_MANGROVE_LOG);
            }
            for (int j = 0; j < top - landing - 1; j++) {
                d.set(turn - 1 - j, landing + j + 1, north - 1, STRIPPED_MANGROVE_LOG);
            }
            if (main) portal(y, south + 1);
            // Borda do patamar e luzes embutidas no piso do corredor.
            d.box(start - 1, y, middle + 1, start - 1, y, south, STRIPPED_OAK_LOG);
            d.set(start - 2, y, south, OCHRE_FROGLIGHT);
            if (roof) hatch(x, top, north, middle, !main);
        }
    }

    private void step(int x, int y, int lo, int hi, Direction facing) {
        for (int z = lo; z <= hi; z++) {
            d.set(x, y, z, Decorator.facing(SPRUCE_STAIRS, facing));
            d.set(x, y - 1, z, DARK_OAK_PLANKS);
        }
    }

    private void panel(int left, int right, int base, int top, int z) {
        for (int x = left; x <= right; x++) {
            boolean post = x == right || (x - left) % 4 == 0;
            for (int y = base + 1; y < top; y++) {
                int h = y - base;
                Block b = post ? STRIPPED_DARK_OAK_LOG : h == 1 ? RED_TERRACOTTA
                        : h == 2 || h % 5 == 1 ? SPRUCE_PLANKS : SMOOTH_SANDSTONE;
                if (!post && (x - left) % 4 == 2 && (h == 4 || h == 9)) b = OCHRE_FROGLIGHT;
                d.set(x, y, z, b);
            }
        }
    }

    // Moldura do corredor a oeste, diante da chegada dos três pisos.
    private void portal(int y, int z) {
        d.box(-10, y + 1, z, -10, y + 5, z, STRIPPED_DARK_OAK_LOG);
        d.box(-10, y + 5, z, -5, y + 5, z, DARK_OAK_PLANKS);
        d.box(-10, y + 6, z, -5, y + 6, z, RED_TERRACOTTA);
        for (int i : new int[]{-9, -6}) {
            d.set(i, y + 4, z, LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
            d.set(i, y, z, STRIPPED_SPRUCE_LOG);
        }
    }

    private void hatch(int x, int y, int north, int middle, boolean small) {
        int left = x - 7, right = x + (small ? 1 : 3);
        int south = middle;
        for (int z = north - 1; z <= south; z++) {
            for (int i = left; i <= right; i++) {
                boolean edge = i == left || i == right || z == north - 1 || z == south;
                if (!small && z == north - 1 && i >= x - 2 && i <= x + 2) continue;
                if (edge) d.box(i, y + 1, z, i, y + 3, z,
                        (i == left || i == right) && (z == north - 1 || z == south)
                                ? STRIPPED_DARK_OAK_LOG : RED_TERRACOTTA);
                if (edge && i > left && i < right && (i - left) % 3 == 1)
                    d.set(i, y + 2, z, OCHRE_FROGLIGHT);
            }
        }
        d.box(left, y + 4, north - 1, right, y + 4, south, DARK_OAK_SLAB);
        d.box(left - 1, y + 3, north - 1, left - 1, y + 3, south, DARK_OAK_SLAB);
        d.box(left, y + 3, south + 1, right, y + 3, south + 1, DARK_OAK_SLAB);
        for (DoubleBlockHalf half : DoubleBlockHalf.values()) {
            d.set(left, y + (half == DoubleBlockHalf.LOWER ? 1 : 2), north + 1,
                    Decorator.facing(SPRUCE_DOOR, Direction.EAST).setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, half));
        }
    }

    private void gallery(int side, int floor) {
        for (int z : new int[]{14, 20}) {
            for (int a = 20; a <= (side == -1 && floor == 13 && z == 20 ? 29 : 26); a++) {
                int x = side * a;
                if (a > 26) {
                    d.set(x, floor, z, DARK_OAK_PLANKS);
                    d.set(x, floor + 7, z, SPRUCE_PLANKS);
                }
                if (a == 20 || a == 26 || a == 23 || a == 29) {
                    d.box(x, floor + 1, z, x, floor + 6, z, STRIPPED_DARK_OAK_LOG);
                } else {
                    d.set(x, floor + 1, z, RED_TERRACOTTA);
                    d.box(x, floor + 2, z, x, floor + 4, z, LIGHT_GRAY_STAINED_GLASS);
                    d.box(x, floor + 5, z, x, floor + 6, z, SMOOTH_SANDSTONE);
                }
            }
        }
        for (int a = 20; a <= 26; a++) {
            int x = side * a;
            d.box(x, floor + 7, 14, x, floor + 7, 20, SPRUCE_PLANKS);
            for (int z = 15; z <= 19; z++) {
                d.set(x, floor, z, z == 15 || z == 19 ? DARK_OAK_PLANKS : OAK_PLANKS);
                if (a == 20 || a == 26) d.set(x, floor + 6, z, DARK_OAK_PLANKS);
            }
        }
        d.set(side * 23, floor + 6, 17, LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
    }
}

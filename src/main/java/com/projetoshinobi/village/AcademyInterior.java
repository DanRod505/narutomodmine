package com.projetoshinobi.village;

import java.util.function.Supplier;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BedPart;

import static com.projetoshinobi.registry.ModBlocks.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/**
 * Interior da Academia, salas A01 a A13. As salas em degraus, os corredores e a função de cada ambiente são os de
 * {@link Academy}. Coordenadas locais dela: x = 0 é o eixo do prédio, e os pisos ficam em y = 0, 13 e 26.
 */
final class AcademyInterior {
    private static final int[] SIDES = {-1, 1};
    private final Decorator d;

    private AcademyInterior(NorthAxis site) {
        d = new Decorator(site, -115);
    }

    static void decorate(NorthAxis site) {
        var a = new AcademyInterior(site);
        a.stairs();
        a.courtyard();
        a.trim();
        a.corridors();
        a.missions();
        for (int side : SIDES) {
            a.classroom(side * 14);
        }
        a.dojo();
        a.tools();
        a.director();
        a.teachers();
        a.storage();
        a.interviews();
        a.infirmary();
        a.jounin();
        a.exams();
        a.arts();
        a.landings();
        a.partitions();
        for (Block neon : new Block[] {NEON_AMBER.get(), NEON_RED.get()}) {
            a.d.trimNeon(-13, 1, -6, 13, 40, 20, neon);
        }
        a.d.rails(13, -4, -30, 4, -5);
        a.d.rails(26, -4, -30, 4, -5);
        a.d.rails(7, 17, 14, 31, 19);
        int[] radius = {13, 11, 9};
        for (int k = 0; k < 3; k++) {
            int r = radius[k];
            // Faixa junto das janelas, que a grade não alcança.
            for (int side : SIDES) {
                for (int z = -28; z <= -7; z += 5) {
                    if (a.d.free(side * 23, 13 * k + 4, z)) {
                        a.d.set(side * 23, 13 * k + 4, z, LIGHT);
                    }
                }
            }
            a.d.glow(-24, -30, 24, 20, 13 * k, (x, z) -> z <= -6 || Math.hypot(x, z - 7) < r || Math.abs(x) <= 3 && z < 4);
        }
        a.d.glow(17, 14, 31, 42, 0, (x, z) -> true);
        a.d.glow(17, 14, 31, 17, 7, (x, z) -> true);
    }

    private static Direction inward(int side) {
        return side < 0 ? EAST : WEST;
    }

    /** Apoio embaixo de cada degrau, e parede nas passagens da torre que davam para o telhado. */
    private void stairs() {
        for (int floor : new int[] {0, 13}) {
            for (int i = 0; i < 13; i++) {
                for (int x = -1; x <= 1; x++) {
                    if (d.air(x, floor + i, -10 - i) && (floor > 0 || i > 0)) {
                        d.set(x, floor + i, -10 - i, DARK_OAK_PLANKS);
                    }
                }
            }
        }
        int[] radius = {13, 11, 9};
        for (int k = 1; k < 3; k++) {
            int y = 13 * k;
            for (int z = -4; z <= 3; z++) {
                for (int x = -4; x <= 4; x++) {
                    if (Math.round(Math.hypot(x, z - 7)) > radius[k]) {
                        if (Math.abs(x) == 4) {
                            for (int h = 0; h <= 6; h++) {
                                if (d.air(x, y + h, z)) {
                                    d.set(x, y + h, z, h == 3 || h == 4 ? LIGHT_BLUE_STAINED_GLASS : WHITE_CONCRETE);
                                }
                            }
                        }
                        if (d.air(x, y + 7, z)) {
                            d.set(x, y + 7, z, BRICKS);
                        }
                    }
                }
            }
        }
    }

    /** Rodapé e faixa de madeira nas paredes entre as salas. As paredes da fachada ficam como estão. */
    private void trim() {
        for (int y : new int[] {0, 13, 26}) {
            for (int h : new int[] {1, 5}) {
                Block wood = h == 1 ? MANGROVE_PLANKS : STRIPPED_DARK_OAK_LOG;
                for (int side : SIDES) {
                    for (int z = -30; z <= -6; z++) {
                        if (d.is(side * 4, y + h, z, WHITE_CONCRETE)) {
                            d.set(side * 4, y + h, z, h == 5 ? Frame.lying(wood, Direction.Axis.Z) : wood.defaultBlockState());
                        }
                    }
                    for (int x = 5; x <= 24; x++) {
                        if (y == 13 && (d.is(side * x, y + h, -19, WHITE_CONCRETE) || d.is(side * x, y + h, -19, DARK_OAK_PLANKS))) {
                            d.set(side * x, y + h, -19, h == 5 ? Frame.lying(wood, Direction.Axis.X) : wood.defaultBlockState());
                        }
                    }
                }
            }
        }
    }

    /** Quadros e aparelhos na parede da sala que dá para o corredor, entre z0 e z1. */
    private void sideWall(int side, int floor, int z0, int z1) {
        int i = 0;
        for (int z = z0; z <= z1; z += 3, i++) {
            int x = side * 5;
            Direction out = inward(-side);
            if (i % 3 == 1) {
                d.wall(x, floor + 3, z, GAUGES, out);
            } else {
                d.wall(x, floor + 2, z, i % 3 == 0 ? SCROLL_MOUNTAIN : SCROLL_GEAR, out);
            }
            d.wall(x, floor + 7, z + 1, SCONCE, out);
        }
    }

    private void corridors() {
        for (int y : new int[] {0, 13, 26}) {
            for (int side : SIDES) {
                for (int z = -28; z <= -7; z++) {
                    d.wall(side * 3, y + 7, z, NEON_AMBER, inward(side));
                }
                for (int z : new int[] {-24, -20, -16, -8}) {
                    d.wall(side * 3, y + 4, z, SCONCE, inward(side));
                }
                // Panos nas portas das salas.
                Supplier<? extends Block> cloth = y == 13 && side > 0 ? NOREN_RED : NOREN_BLUE;
                d.noren(side * 4, -29, side * 4, -27, y + 4, cloth, inward(side));
                if (y > 0) {
                    d.noren(side * 4, -12, side * 4, -10, y + 4, cloth, inward(side));
                }
            }
            d.wall(0, y + 2, -30, y == 13 ? SCROLL_MOUNTAIN : SCROLL_GEAR, SOUTH);
            for (int side : SIDES) {
                d.put(side * 2, y + 1, -30, TANSU, SOUTH);
                d.put(side * 2, y + 2, -30, side < 0 ? ANDON : BONSAI, SOUTH);
            }
            d.wall(0, y + 6, -30, CLOCK, SOUTH);
            d.noren(-3, -5, 3, -5, y + 6, NOREN_RED, SOUTH);
            for (int x : new int[] {-2, 2}) {
                for (int z = -27; z <= -6; z += 4) {
                    d.panel(x, y + 8, z);
                }
            }
            d.hang(0, y + 5, -7, CHOCHIN_RED);
            d.hang(0, y + 5, -27, CHOCHIN);
        }
    }

    // As divisórias recuam um bloco ao lado dos lances. As portas e placas ficam onde estavam.
    private void landings() {
        for (int y : new int[]{0, 13, 26}) {
            for (int side : SIDES) {
                Direction in = inward(side);
                for (int z : new int[]{-26, -13}) {
                    d.put(side * 4, y + 3, z, y == 0 ? LEVEL1 : y == 13 ? LEVEL2 : LEVEL3, in);
                }
                for (int z = -24; z <= -15; z++) {
                    int wall = side * (y == 0 ? 4 : 5);
                    if (y > 0) {
                        d.clear(side * 4, y + 1, z, side * 4, y + 4, z);
                        d.set(wall, y + 1, z, MANGROVE_PLANKS);
                        d.box(wall, y + 2, z, wall, y + 4, z, WHITE_CONCRETE);
                        d.set(wall, y + 5, z, DARK_OAK_PLANKS);
                    }
                    if (z == -24 || z == -15) {
                        d.box(wall, y + 1, z, wall, y + 4, z, STRIPPED_SPRUCE_LOG);
                    } else if (z == -22 || z == -21 || z == -17) {
                        d.put(wall, y + 2, z, z == -21 ? SCHEDULE : y == 26 ? PAPER_ART : NOTICE, in);
                    } else if (y == 0) {
                        d.put(wall, y + 1, z, LOCKER, in);
                    }
                }
            }
        }
    }

    // Travessas, montantes e bandeiras envidraçadas na parede que separa as salas do meio.
    private void partitions() {
        for (int side : SIDES) {
            for (int i = 6; i <= 23; i++) {
                int x = side * i;
                boolean post = (i - 6) % 4 == 0 || i == 23;
                if (post) d.box(x, 14, -19, x, 24, -19, STRIPPED_SPRUCE_LOG);
                else {
                    d.box(x, 20, -19, x, 22, -19, GRAY_STAINED_GLASS);
                    d.set(x, 23, -19, DARK_OAK_PLANKS);
                }
            }
            if (side > 0) continue;
            for (int i = 6; i <= 23; i++) {
                int x = side * i;
                // Forração interior sob a janela do fundo, sem abrir a fachada.
                if (d.air(x, 29, -6)) d.put(x, 29, -6, i % 5 == 0 ? DIPLOMA : LOCKER, NORTH);
                if (d.air(x, 28, -6)) d.put(x, 28, -6, LOCKER, NORTH);
                if (d.air(x, 27, -6)) d.put(x, 27, -6, TANSU, NORTH);
            }
        }
    }

    private void courtyard() {
        // A faixa central continua nivelada. Terra compactada marca o treino e a sombra do balanço.
        for (int x = -31; x <= 31; x++) {
            for (int z = 2; z <= 49; z++) {
                int hash = Math.floorMod(x * 37 + z * 23 + x * z * 7, 19);
                boolean route = (x >= -18 && x <= -14 && Math.abs(z - 19) <= 1)
                        || (x >= -18 && x <= -14 && z >= 19 && z <= 26)
                        || (x >= -16 && x <= 15 && Math.abs(z - 26) <= 1);
                boolean training = Math.abs(x) >= 15 && Math.abs(x) <= 27 && z >= 7 && z <= 11;
                double radius = Math.hypot(x + 17, (z - 36) * .72);
                if (radius < 2.8 + hash * .05 && (d.is(x, 0, z, MOSS_BLOCK) || d.is(x, 0, z, SMOOTH_SANDSTONE))) {
                    d.set(x, 0, z, hash < 6 ? ROOTED_DIRT : COARSE_DIRT);
                } else if (d.is(x, 0, z, SMOOTH_SANDSTONE)) {
                    if (training) d.set(x, 0, z, hash < 5 ? COARSE_DIRT : PACKED_MUD);
                    else if (route) d.set(x, 0, z, hash < 4 ? COARSE_DIRT : PACKED_MUD);
                    else if (Math.abs(x) == 5 && z >= 23 && hash < 17) d.set(x, 0, z, TERRACOTTA);
                    else if (Math.abs(x) >= 29 && (z < 11 || z > 44) && hash < 12) {
                        d.set(x, 0, z, MOSS_BLOCK);
                        if (d.air(x, 1, z) && hash < 4) d.set(x, 1, z, AZALEA);
                    }
                }
            }
        }
        for (int side : SIDES) {
            for (int x = 9; x <= 31; x++) {
                if (d.air(side*x, 1, 48) && x % 6 != 0) {
                    d.set(side*x, 1, 48, x % 5 == 0 ? FLOWERING_AZALEA : AZALEA);
                }
            }
        }
    }

    // A01
    private void missions() {
        for (int side : SIDES) {
            d.clear(Math.min(side * 4, side * 10), 1, 2, Math.max(side * 4, side * 10), 4, 15);
            Direction in = inward(side);
            d.fill(side * 6, 1, 1, side * 6, 1, 8, DESK, in);
            for (int z = 2; z <= 7; z += 5) {
                d.put(side * 8, 1, z, CHAIR, in);
                d.put(side * 6, 2, z, TERMINAL, in.getOpposite());
            }
            d.put(side * 6, 2, 4, STUDY, in.getOpposite());
            d.put(side * 6, 2, 8, ANDON);
            d.put(side * 6, 2, 1, side < 0 ? RADIO : BONSAI, in.getOpposite());
            d.fill(side * 10, 1, 2, side * 10, 2, 7, SCROLL_SHELF, in);
            d.fill(side * 9, 1, 11, side * 9, 1, 14, SOFA, in);
            d.fill(side * 7, 1, 12, side * 7, 1, 13, TABLE, in);
            d.put(side * 7, 2, 12, TEA, in);
            d.put(side * 6, 2, 3, side < 0 ? STAMP : FOLDERS, in);
            d.put(side * 6, 2, 6, side < 0 ? NOTEBOOK : SCROLL_OPEN, in);
            d.put(side * 7, 2, 13, KETTLE, in);
            d.fill(side * 10, 1, 3, side * 10, 2, 6, LOCKER, in);
            for (int z = 2; z <= 7; z++) {
                d.put(side * 10, 3, z, z % 2 == 0 ? NOTICE : SCHEDULE, in);
                d.set(side * 10, 4, z, DARK_OAK_SLAB);
            }
            for (int z : new int[]{1, 8}) {
                d.box(side * 7, 1, z, side * 7, 4, z, STRIPPED_SPRUCE_LOG);
            }
            d.box(side * 7, 5, 1, side * 7, 5, 8, DARK_OAK_PLANKS);
            d.noren(side * 7, 1, side * 7, 8, 4, side < 0 ? NOREN_BLUE : NOREN_RED, in);
            d.hang(side * 6, 6, 4, CHOCHIN);
            d.hang(side * 6, 6, 13, CHOCHIN);
        }
        d.hang(0, 6, 6, CHANDELIER);
        d.hang(0, 5, 14, CHOCHIN_RED);
        d.hang(0, 5, -2, CHOCHIN_RED);
        d.noren(-2, 21, 2, 21, 5, NOREN_RED, SOUTH);
        d.box(-1, 1, -4, 1, 1, 16, RED_CARPET);
        ring(0, 7, 13, 8, NEON_AMBER);
    }

    /** Linha de neon na face de dentro da torre. */
    private void ring(int floor, int cz, int radius, int height, Supplier<? extends Block> neon) {
        int y = floor + height;
        for (int x = -radius; x <= radius; x++) {
            for (int z = cz - radius; z <= cz + radius; z++) {
                if (!d.free(x, y, z) || Math.hypot(x, z - cz) >= radius) {
                    continue;
                }
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    int bx = x - side.getStepX();
                    int bz = z - side.getStepZ();
                    if (Math.hypot(bx, bz - cz) > Math.hypot(x, z - cz) && d.solid(bx, y, bz)) {
                        d.put(x, y, z, neon, side);
                        break;
                    }
                }
            }
        }
    }

    // A02 e A03. Os sete degraus e a divisão das bancadas ficam iguais; mudam as mesas e as cadeiras.
    private void classroom(int c) {
        // Sete patamares de três bancadas. Mantém os degraus e a largura dos corredores.
        for (int i = 0; i < 7; i++) {
            int z = -25 + i * 3;
            for (int x = c - 7; x <= c + 7; x++) {
                if (!d.is(x, i + 1, z, BIRCH_PLANKS)) continue;
                d.set(x, i + 2, z, AIR);
                d.put(x, i + 1, z, SCHOOL_DESK, NORTH);
                d.put(x, i + 1, z + 1, SCHOOL_BENCH, NORTH);
                if (Math.floorMod(x + 2 * i, 5) == 1) d.put(x, i + 2, z, NOTEBOOK, NORTH);
            }
        }
        int out = c < 0 ? -1 : 1;
        int teacher = c + 4 * out;
        d.fill(teacher - 1, 1, -28, teacher + 1, 1, -28, SCHOOL_DESK, SOUTH);
        d.put(teacher, 1, -29, SCHOOL_BENCH, SOUTH);
        d.put(teacher - 1, 2, -28, NOTEBOOK, SOUTH);
        d.put(teacher + 1, 2, -28, CHALK, SOUTH);
        d.put(c + 9 * out, 1, -29, TANSU, SOUTH);
        d.put(c + 9 * out, 2, -29, BONSAI);
        for (int z = -29; z <= -7; z++) {
            for (int h = 3; h <= 11; h++) {
                d.put(out * 25, h, z, GRID);
            }
        }
        for (int x = c - 9; x <= c + 9; x++) {
            for (int z = -30; z <= -6; z++) {
                if (Math.floorMod(x-c,6) == 0 && Math.floorMod(z,5) == 2) {
                    d.set(x, 11, z, SEA_LANTERN);
                } else d.put(x, 11, z, CEILING);
            }
        }
        d.box(c - 4, 3, -30, c + 4, 3, -30, DARK_OAK_SLAB);
        if (out > 0) {
            d.put(c - 1, 6, -30, DRILL_0, SOUTH);
            d.put(c, 6, -30, DRILL_1, SOUTH);
            d.put(c + 1, 6, -30, DRILL_2, SOUTH);
        }
    }

    // A04
    private void dojo() {
        // A antiga coluna central coincidia com o eixo da porta e do caminho externo.
        // Uma verga apoiada nos dois pilares vizinhos libera a passagem até o tatame.
        d.clear(18, 1, 26, 18, 5, 26);
        for (int z = 22; z <= 30; z++) {
            d.set(18, 6, z, Frame.lying(STRIPPED_DARK_OAK_LOG, Direction.Axis.Z));
        }
        d.mats(21, 0, 23, 26, 35);
        for (int x : new int[] {21, 24, 27}) {
            d.put(x, 1, 40, DUMMY, NORTH);
        }
        for (int z = 21; z <= 40; z++) {
            if (z % 3 == 0) {
                d.wall(31, 2, z, SWORDS, WEST);
            }
        }
        d.fill(19, 1, 14, 22, 1, 14, TANSU, SOUTH);
        d.put(19, 2, 14, ANDON);
        d.put(22, 2, 14, TEA);
        for (int x = 25; x <= 29; x++) {
            d.put(x, 1, 15, x % 2 == 0 ? CUSHION_BLUE : CUSHION_RED);
        }
        for (int z = 38; z >= 36; z -= 2) {
            d.put(17, 1, z, TANSU, EAST);
            d.put(17, 2, z, z == 38 ? BONSAI : RADIO, EAST);
        }
        for (int z : new int[] {21, 27, 33, 39}) {
            d.hang(21, 6, z, CHOCHIN_RED);
            d.hang(26, 6, z, CHOCHIN_RED);
        }
        for (int x : new int[] {20, 24, 28}) {
            d.panel(x, 3, 16);
            d.panel(x, 10, 16);
        }
        for (int z = 15; z <= 41; z++) {
            d.wall(17, 7, z, NEON_RED, EAST);
            d.wall(31, 7, z, NEON_RED, WEST);
        }
        d.noren(16, 23, 16, 29, 5, NOREN_BLUE, WEST);
        d.fill(20, 8, 14, 28, 8, 14, SCROLL_SHELF, SOUTH);
        for (int x = 21; x <= 26; x++) {
            for (int z : new int[]{25, 33}) {
                if (x == 23 || x == 24) d.set(x, 0, z, z == 25 ? BLUE_TERRACOTTA : RED_TERRACOTTA);
            }
        }
        for (int x : new int[]{20, 23, 26}) {
            d.put(x, 8, 16, CUSHION_BLUE);
            d.put(x + 1, 8, 16, CUSHION_RED);
        }
        for (int z : new int[]{28, 32, 36}) {
            d.put(30, 1, z, TANSU, WEST);
            d.put(30, 2, z, SPORT, WEST);
        }
        for (int x : new int[]{20, 24, 28}) {
            d.wall(x, 4, 42, SCROLL_MOUNTAIN, NORTH);
        }
        d.connect(16, 7, 13, 32, 12, 20);
    }

    // A05
    private void tools() {
        for (int x = -31; x <= -20; x++) {
            for (int z = 14; z <= 23; z++) {
                for (int y = 1; y <= 4; y++) {
                    if (d.is(x, y, z, BARREL)) {
                        d.put(x, y, z, y == 2 ? SCROLL_SHELF : TANSU, SOUTH);
                    } else if (d.is(x, y, z, BOOKSHELF)) {
                        d.put(x, y, z, y == 1 ? TANSU : SCROLL_SHELF, NORTH);
                    }
                }
            }
        }
        d.fill(-27, 1, 18, -24, 1, 18, DESK, SOUTH);
        d.put(-27, 2, 18, TERMINAL, NORTH);
        d.put(-26, 2, 18, STUDY, SOUTH);
        d.put(-24, 2, 18, ANDON);
        d.put(-25, 2, 18, PACK, SOUTH);
        for (int x = -31; x <= -22; x += 3) {
            d.fill(x, 2, 15, x + 1, 2, 15, LOCKER, SOUTH);
            d.put(x, 3, 15, KIT, SOUTH);
            d.put(x + 1, 3, 15, PACK, SOUTH);
            d.set(x + 1, 4, 15, AIR);
            d.put(x, 2, 22, LOCKER, NORTH);
            d.put(x + 1, 2, 22, KIT, NORTH);
        }
        d.set(-30, 1, 17, SMITHING_TABLE);
        d.set(-30, 1, 19, Decorator.facing(ANVIL, EAST));
        for (int z = 14; z <= 22; z++) {
            d.set(-31, 6, z, PIPE.get());
        }
        for (int x = -30; x <= -20; x++) {
            d.set(x, 6, 14, PIPE.get());
        }
        for (int y = 5; y >= 1; y--) {
            d.set(-31, y, 18, PIPE.get());
        }
        d.wall(-31, 2, 17, GAUGES, EAST);
        d.wall(-31, 2, 19, SWORDS, EAST);
        d.connect(-32, 1, 13, -19, 8, 24);
        for (int x : new int[] {-28, -23}) {
            for (int z : new int[] {16, 20}) {
                d.hang(x, 5, z, CHOCHIN);
            }
        }
        d.noren(-19, 17, -19, 20, 4, NOREN_BLUE, EAST);
    }

    // A06. A mesa foi para o fundo, de frente para quem entra.
    private void director() {
        int y = 14;
        d.clear(-6, y, 0, 6, y + 3, 15);
        d.box(-2, y, 3, 2, y, 7, CYAN_CARPET);
        d.put(-1, y, 9, CHAIR, SOUTH);
        d.put(1, y, 9, CHAIR, SOUTH);
        d.fill(-2, y, 11, 2, y, 11, CEDAR_DESK, NORTH);
        d.put(0, y, 13, SOFA, NORTH);
        for (int x = -2; x <= 2; x++) {
            d.put(x, y, 15, TANSU, NORTH);
            d.put(x, y + 1, 15, LOCKER, NORTH);
            d.put(x, y + 2, 15, x == 0 ? SCHEDULE : Math.abs(x) == 1 ? DIPLOMA : ROLLS, NORTH);
            d.set(x, y + 3, 15, DARK_OAK_SLAB);
        }
        d.put(-2, y + 1, 11, TERMINAL, SOUTH);
        d.put(0, y + 1, 11, STUDY, SOUTH);
        d.put(2, y + 1, 11, ANDON);
        for (int side : SIDES) {
            Direction in = inward(side);
            d.fill(side * 7, y, 10, side * 7, y + 2, 12, SCROLL_SHELF, in);
            d.put(side * 7, y + 2, 11, side < 0 ? DIPLOMA : SCHEDULE, in);
            d.put(side, y + 1, 11, side < 0 ? PHONE : FOLDERS, NORTH);
            d.fill(side * 7, y, 3, side * 7, y, 6, SOFA, in);
            d.fill(side * 5, y, 4, side * 5, y, 5, TABLE, in);
            d.put(side * 5, y + 1, 4, side < 0 ? TEA : RADIO, in);
            d.put(side * 7, y, 8, TANSU, in);
            d.put(side * 7, y + 1, 8, BONSAI);
            d.hang(side * 5, y + 5, 9, CHOCHIN);
            d.hang(side * 5, y + 5, 2, CHOCHIN);
        }
        d.hang(0, y + 5, 6, CHANDELIER);
        d.hang(0, y + 4, -2, CHOCHIN_RED);
        ring(13, 7, 11, 8, NEON_AMBER);
    }

    /** Grade de luz de uma sala da ala: painéis no teto e lanternas mais baixas. */
    private void lit(int c, int floor, int z0, int z1) {
        for (int x = c - 7; x <= c + 7; x += 14) {
            for (int z = z0; z <= z1; z += 5) {
                d.hang(x, floor + 6, z, CHOCHIN);
            }
        }
        for (int x = c - 9; x <= c + 9; x++) {
            for (int z = z0 - 5; z <= z1 + 5; z++) {
                if (Math.floorMod(x - c, 5) == 0 && Math.floorMod(z, 4) == 1) {
                    d.panel(x, floor + 8, z);
                }
            }
        }
    }

    // A07
    private void teachers() {
        int y = 14;
        d.clear(-23, y, -29, -6, y + 2, -20);
        for (int x0 : new int[] {-21, -14}) {
            d.fill(x0, y, -26, x0 + 3, y, -26, DESK, SOUTH);
            d.fill(x0, y, -25, x0 + 3, y, -25, DESK, NORTH);
            for (int x = x0; x <= x0 + 3; x += 3) {
                d.put(x, y, -27, CHAIR, SOUTH);
                d.put(x, y, -24, CHAIR, NORTH);
                d.put(x, y + 1, -26, x == x0 ? TERMINAL : STUDY, NORTH);
                d.put(x, y + 1, -25, x == x0 ? STUDY : TERMINAL, SOUTH);
            }
            d.put(x0 + 1, y + 1, -25, ANDON);
        }
        d.fill(-23, y, -30, -7, y + 2, -30, SCROLL_SHELF, SOUTH);
        d.box(-23, y + 3, -30, -7, y + 3, -30, DARK_OAK_SLAB);
        d.fill(-14, y, -20, -10, y, -20, TANSU, NORTH);
        d.put(-14, y + 1, -20, TEA, NORTH);
        d.put(-12, y + 1, -20, RADIO, NORTH);
        d.put(-10, y + 1, -20, BONSAI);
        for (int x : new int[]{-20, -15, -10}) {
            d.fill(x, y, -30, x + 2, y + 1, -30, LOCKER, SOUTH);
            d.put(x + 1, y + 2, -30, x == -15 ? SCHEDULE : NOTICE, SOUTH);
        }
        d.put(-20, y + 1, -26, STAMP, NORTH);
        d.put(-19, y + 1, -25, TEST, SOUTH);
        d.put(-13, y + 1, -26, FOLDERS, NORTH);
        d.put(-12, y + 1, -25, INK, SOUTH);
        d.put(-13, y + 1, -20, KETTLE, NORTH);
        d.wall(-17, y + 2, -20, SCROLL_MOUNTAIN, NORTH);
        d.wall(-12, y + 3, -20, CLOCK, NORTH);
        sideWall(-1, 13, -25, -20);
        d.fill(-6, y, -24, -6, y, -22, SOFA, WEST);
        d.put(-8, y, -23, TABLE, WEST);
        d.put(-8, y + 1, -23, TEA, WEST);
        lit(-14, 13, -28, -22);
    }

    // A08
    private void storage() {
        int y = 14;
        for (int x = 10; x <= 22; x += 4) {
            d.fill(x, y, -30, x + 2, y, -30, TANSU, SOUTH);
            d.clear(x, y, -29, x + 2, y + 2, -28);
            d.fill(x, y + 1, -30, x + 2, y + 1, -30, SCROLL_SHELF, SOUTH);
        }
        for (int x = 11; x <= 23; x += 4) {
            d.wall(x - 1, y + 3, -30, SWORDS, SOUTH);
        }
        d.clear(9, y, -24, 24, y + 2, -20);
        for (int x = 11; x <= 23; x += 4) {
            d.put(x, y, -21, DUMMY, NORTH);
            d.set(x - 2, y, -21, OAK_LOG);
            d.set(x - 2, y + 1, -21, TARGET);
        }
        // Colchonetes empilhados.
        d.fill(21, y, -26, 23, y, -24, TATAMI, SOUTH);
        d.fill(21, y + 1, -26, 23, y + 1, -25, TATAMI, SOUTH);
        d.put(12, y, -25, DESK, SOUTH);
        d.put(13, y, -25, DESK, SOUTH);
        d.put(12, y + 1, -25, STUDY, NORTH);
        d.put(13, y + 1, -25, ANDON);
        sideWall(1, 13, -25, -20);
        for (int x = 10; x <= 22; x += 4) {
            d.fill(x, y + 2, -30, x + 2, y + 2, -30, LOCKER, SOUTH);
            d.put(x + 1, y + 1, -30, KIT, SOUTH);
            if (x < 22) d.put(x + 2, y, -21, SPORT, NORTH);
        }
        d.fill(6, y, -24, 6, y, -22, TANSU, EAST);
        d.put(6, y + 1, -23, RADIO, EAST);
        d.put(6, y + 1, -24, PACK, EAST);
        d.put(6, y + 1, -22, SPORT, EAST);
        for (int x = 21; x <= 23; x++) d.put(x, y + 2, -25, MATS, SOUTH);
        lit(14, 13, -28, -22);
    }

    // A09
    private void interviews() {
        int y = 14;
        d.clear(-22, y, -18, -6, y + 2, -11);
        d.fill(-17, y, -16, -13, y, -16, DESK, SOUTH);
        for (int x : new int[]{-16, -14}) d.put(x, y, -17, CHAIR, SOUTH);
        d.put(-17, y + 1, -16, ANDON);
        d.put(-15, y + 1, -16, FOLDERS, SOUTH);
        d.put(-13, y + 1, -16, NOTEBOOK, NORTH);
        d.fill(-10, y, -16, -10, y, -11, SCREEN, EAST);
        d.fill(-8, y, -16, -8, y, -14, SOFA, EAST);
        d.put(-15, y, -12, CHAIR, NORTH);
        d.box(-17, y, -14, -13, y, -13, RED_CARPET);
        for (int x : new int[] {-21, -9}) {
            d.wall(x, y + 1, -18, x < -15 ? SCROLL_MOUNTAIN : SCROLL_GEAR, SOUTH);
        }
        d.wall(-15, y + 5, -18, CLOCK, SOUTH);
        d.fill(-21, y, -6, -17, y, -6, SOFA, NORTH);
        d.put(-15, y, -6, TANSU, NORTH);
        d.put(-15, y + 1, -6, BONSAI);
        d.put(-13, y, -6, TANSU, NORTH);
        d.put(-13, y + 1, -6, TEA);
        sideWall(-1, 13, -17, -7);
        d.fill(-24, y, -17, -24, y + 1, -10, SCROLL_SHELF, EAST);
        lit(-14, 13, -15, -8);
    }

    // A10
    private void infirmary() {
        int y = 14;
        d.clear(7, y, -18, 24, y + 7, -7);
        d.fill(7, y, -18, 8, y + 2, -18, MEDICINE, SOUTH);
        d.fill(9, y, -18, 17, y, -18, TANSU, SOUTH);
        d.fill(18, y, -18, 22, y + 1, -18, MEDICINE, SOUTH);
        d.put(10, y + 1, -18, TERMINAL, SOUTH);
        d.put(13, y + 1, -18, RADIO, SOUTH);
        d.put(16, y + 1, -18, TEA, SOUTH);
        for (int x : new int[] {10, 15, 20}) {
            var foot = Decorator.facing(LIGHT_BLUE_BED, SOUTH);
            d.set(x + 1, y, -6, foot.setValue(BedBlock.PART, BedPart.HEAD));
            d.set(x + 1, y, -7, foot);
            d.put(x + 2, y, -6, TANSU, NORTH);
            d.put(x + 2, y + 1, -6, VITALS, NORTH);
            d.put(x, y, -6, DRIP, NORTH);
            d.put(x + 1, y, -9, CUSHION_BLUE);
            for (int z = -8; z <= -6; z++) {
                d.put(x - 1, y, z, CURTAIN, EAST);
            }
        }
        for (int x = 7; x <= 22; x++) {
            d.wall(x, y + 5, -18, NEON_CYAN, SOUTH);
        }
        sideWall(1, 13, -17, -7);
        // Mesa do médico e cadeiras de espera perto da porta.
        d.fill(9, y, -14, 11, y, -14, DESK, SOUTH);
        d.put(10, y, -15, CHAIR, SOUTH);
        d.put(9, y + 1, -14, TERMINAL, NORTH);
        d.put(11, y + 1, -14, TRAY, NORTH);
        d.put(10, y, -12, CHAIR, NORTH);
        d.fill(5, y, -9, 5, y, -7, SOFA, EAST);
        d.fill(15, y, -14, 20, y, -14, TABLE, SOUTH);
        d.put(16, y + 1, -14, TRAY);
        d.put(19, y + 1, -14, TRAY);
        lit(14, 13, -15, -10);
    }

    // A11. O globo continua no centro da sala.
    private void jounin() {
        int y = 27;
        d.clear(-2, y, 7, 2, y, 9);
        d.clear(-4, y, 11, 4, y, 11);
        d.fill(-1, y, 7, 1, y, 9, TABLE, SOUTH);
        d.set(0, y, 8, DARK_OAK_PLANKS);
        for (int[] p : new int[][] {{-3, 7}, {-3, 9}, {3, 7}, {3, 9}, {-1, 5}, {1, 5}, {-1, 11}, {1, 11}}) {
            d.put(p[0], y, p[1], (p[0] + p[1]) % 4 == 0 ? CUSHION_BLUE : CUSHION_RED);
        }
        for (int side : SIDES) {
            Direction in = inward(side);
            d.fill(side * 6, y, 6, side * 6, y + 1, 10, SCROLL_SHELF, in);
            d.put(side * 5, y, 12, TANSU, in);
            d.put(side * 5, y + 1, 12, side < 0 ? RADIO : BONSAI, in);
            d.put(side * 5, y, 3, TANSU, in);
            d.put(side * 5, y + 1, 3, ANDON);
            d.hang(side * 4, y + 4, 4, CHOCHIN);
            d.hang(side * 4, y + 4, 12, CHOCHIN);
        }
        d.fill(-1, y, 14, 1, y, 14, SOFA, NORTH);
        d.put(-1, y + 1, 8, SCROLL_OPEN, WEST);
        d.put(1, y + 1, 8, FOLDERS, EAST);
        for (int side : SIDES) {
            for (int z = 6; z <= 9; z++) {
                int x = side * 7;
                d.put(x, y, z, LOCKER, inward(side));
                d.put(x, y + 1, z, ROLLS, inward(side));
                d.put(x, y + 2, z, z == 7 ? ROUTE : z == 8 ? SCHEDULE : NOTICE, inward(side));
            }
        }
        d.hang(0, y + 5, 8, CHANDELIER);
        d.hang(0, y + 3, -2, CHOCHIN_RED);
        ring(26, 7, 9, 7, NEON_RED);
    }

    // A12. Dois blocos de passagem nas laterais e entre grupos. Uma faixa livre atrás de cada banco.
    private void exams() {
        int y = 27;
        d.clear(-23, y, -25, -6, y + 1, -8);
        int number = 1;
        for (int z = -25; z <= -10; z += 3) {
            for (int group : new int[]{-22, -16, -10}) {
                for (int x = group; x < group + 4; x++) {
                    d.put(x, y, z, SCHOOL_DESK, NORTH);
                    d.put(x, y, z + 1, SCHOOL_BENCH, NORTH);
                    d.set(x, y + 1, z, Decorator.facing(TEST.get(), NORTH)
                            .setValue(com.projetoshinobi.block.ExamPaper.SEAT, number++));
                }
            }
        }
        d.fill(-18, y, -28, -16, y, -28, DESK, SOUTH);
        d.put(-17, y, -29, CHAIR, SOUTH);
        d.put(-18, y + 1, -28, TERMINAL, NORTH);
        d.put(-16, y + 1, -28, ANDON);
        board(-14, NEON_RED);
        sideWall(-1, 26, -25, -7);
        lit(-14, 26, -24, -9);
    }

    /** Relógio e neon acima do quadro do terceiro andar. */
    private void board(int c, Supplier<? extends Block> neon) {
        for (int x = c - 6; x <= c + 6; x++) {
            d.wall(x, 35, -30, neon, SOUTH);
        }
        d.wall(c, 36, -30, CLOCK, SOUTH);
    }

    // A13
    private void arts() {
        int y = 27;
        d.clear(6, y, -28, 22, y + 1, -6);
        for (int z : new int[] {-23, -17, -10}) {
            for (int x : new int[] {8, 12, 16, 20}) {
                var canvas = switch (Math.floorMod(x / 4 + z, 4)) {
                    case 0 -> PINE;
                    case 1 -> SKETCH;
                    case 2 -> BLANK;
                    default -> EASEL;
                };
                d.put(x, y, z, canvas, SOUTH);
                d.put(x, y, z + 2, (x + z) % 8 == 0 ? CUSHION_BLUE : CUSHION_RED);
            }
        }
        d.fill(8, y, -28, 21, y, -28, TANSU, SOUTH);
        for (int x = 8; x <= 21; x += 2) {
            d.put(x, y + 1, -28, x % 4 == 0 ? PIGMENTS : INK, SOUTH);
        }
        for (int x = 8; x <= 20; x++) {
            d.put(x, y, -6, TANSU, NORTH);
            d.put(x, y + 1, -6, x % 3 == 0 ? NOTICE : PAPER_ART, NORTH);
        }
        d.put(24, y, -28, TANSU, WEST);
        d.put(24, y + 1, -28, BONSAI);
        d.fill(24, y, -20, 24, y, -14, DESK, WEST);
        d.put(24, y + 1, -19, STUDY, EAST);
        d.put(24, y + 1, -17, TEA, EAST);
        d.put(24, y + 1, -15, RADIO, WEST);
        // Bancada de pintura no meio da sala.
        d.fill(12, y, -13, 17, y, -13, DESK, SOUTH);
        for (int x = 12; x <= 17; x++) {
            if (x % 2 == 0) {
                d.put(x, y + 1, -13, STUDY, SOUTH);
            } else {
                d.put(x, y + 1, -13, PIGMENTS, SOUTH);
            }
        }
        sideWall(1, 26, -25, -7);
        board(14, NEON_CYAN);
        lit(14, 26, -24, -9);
    }
}

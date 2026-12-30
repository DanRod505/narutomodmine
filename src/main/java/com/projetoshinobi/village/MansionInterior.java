package com.projetoshinobi.village;

import java.util.function.Supplier;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.projetoshinobi.registry.ModBlocks.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/**
 * Interior da mansão, salas M01 a M11. Paredes, pisos, escadas e a função de cada sala continuam as do arquivo e as de
 * {@link Office}. Coordenadas locais da planta: x = 0 é o eixo, e os pisos ficam em y = 0, 13 e 28.
 */
final class MansionInterior {
    /** Centro e raio interno das três torres: oeste, central e leste. O térreo é mais largo. */
    private static final int[][] ROUND = {{-36, 14, 16}, {0, 29, 26}, {36, 14, 16}};
    private static final int GROUND = 3;
    private static final int[] FLOORS = {0, 13, 28};

    private final Decorator d;

    private MansionInterior(NorthAxis site) {
        d = new Decorator(site, 0);
    }

    static void decorate(NorthAxis site) {
        var m = new MansionInterior(site);
        m.tidy();
        m.walls();
        m.reception();
        for (int side : new int[] {-1, 1}) {
            m.waiting(side);
            m.missions(side);
            m.advisor(side);
        }
        m.archive();
        m.library();
        m.infirmary();
        m.council();
        m.classroom();
        m.lounge();
        m.office();
        m.hangings();
        m.lights();
        m.d.trimNeon(-56, 1, -8, 56, 42, 60, NEON_AMBER.get());
        for (int floor : new int[] {13, 28}) {
            m.d.rails(floor, -52, -3, 52, 55);
        }
        for (int floor : FLOORS) {
            m.d.glow(-54, -5, 54, 55, floor, (x, z) -> floor == 0 ? onGround(x, z)
                    : inside(x, z, floor == 28 && Math.abs(x) > 26 ? 99 : 1));
        }
    }

    private static boolean onGround(int x, int z) {
        return inside(x, z, -GROUND) && z <= 54;
    }

    private static boolean inside(int x, int z, double margin) {
        for (int[] c : ROUND) {
            if (Math.hypot(x - c[0], z - c[1]) < c[2] - margin) {
                return true;
            }
        }
        return false;
    }

    /** Troca os cubos de luz soltos por luminárias e as árvores de sala por bonsais, no mesmo lugar. */
    private void tidy() {
        for (int x = -52; x <= 52; x++) {
            for (int z = -3; z <= 56; z++) {
                for (int floor : FLOORS) {
                    if (d.is(x, floor + 1, z, TERRACOTTA)) {
                        for (int i = -3; i <= 3; i++) {
                            for (int j = -3; j <= 3; j++) {
                                for (int y = floor + 2; y <= floor + 6; y++) {
                                    Block b = d.get(x + i, y, z + j).getBlock();
                                    if (inside(x + i, z + j, floor == 0 ? -GROUND : 0) && (b == SPRUCE_LEAVES || b == OAK_LEAVES
                                            || i == 0 && j == 0 && b == SPRUCE_LOG)) {
                                        d.set(x + i, y, z + j, AIR);
                                    }
                                }
                            }
                        }
                        d.put(x, floor + 1, z, TANSU, z > 29 ? NORTH : SOUTH);
                        d.put(x, floor + 2, z, BONSAI);
                    }
                }
                int rail = 0;
                for (int y = 0; y < 42; y++) {
                    if (d.is(x, y, z, BARREL) && inside(x, z, 0)) {
                        d.put(x, y, z, SCROLL_SHELF, Math.abs(x) < 20 ? x < 0 ? EAST : WEST : SOUTH);
                    }
                    if (!d.is(x, y, z, SHROOMLIGHT) || !inside(x, z, -1)) {
                        continue;
                    }
                    boolean isFloor = y == 0 || y == 13 || y == 28;
                    if (isFloor) {
                        d.set(x, y, z, d.is(x + 1, y, z, DARK_OAK_PLANKS) && d.is(x - 1, y, z, DARK_OAK_PLANKS)
                                ? DARK_OAK_PLANKS : BIRCH_PLANKS);
                    } else if (d.is(x, y + 1, z, IRON_CHAIN)) {
                        if (d.is(x, y - 1, z, DARK_OAK_SLAB)) {
                            d.set(x, y - 1, z, AIR);
                        }
                        d.set(x, y, z, CHOCHIN_RED.get().defaultBlockState().setValue(BlockStateProperties.HANGING, true));
                    } else if (d.air(x, y + 1, z) && d.is(x, y - 1, z, DARK_OAK_PLANKS)) {
                        // Corrimão das escadas inteiro, sem luminária encaixada entre os degraus.
                        d.set(x, y, z, y == 14 || y == 29 ? AIR : DARK_OAK_SLAB);
                    } else if ((y == 12 || y == 25) && d.is(x, y - 1, z, DARK_OAK_PLANKS) && !d.air(x, y + 1, z)) {
                        d.set(x, y, z, DARK_OAK_PLANKS); // Fim do corrimão, embaixo do piso de cima.
                    } else {
                        d.put(x, y, z, ANDON);
                    }
                }
                // Luz invisível acima dos degraus, na coluna do meio da escada.
                for (int y = 2; y < 28; y += 3) {
                    if (d.is(x, y, z, SPRUCE_STAIRS) && d.is(x, y, z - 1, SPRUCE_STAIRS) && d.is(x, y, z + 1, SPRUCE_STAIRS)
                            && d.free(x, y + 2, z)) {
                        d.set(x, y + 2, z, LIGHT);
                    }
                }
                for (int floor : FLOORS) {
                    if (d.is(x, floor, z, SEA_LANTERN) && inside(x, z, 0)) {
                        d.set(x, floor, z, BIRCH_PLANKS);
                    }
                }
            }
        }
    }

    /** Lambri vermelho até o ombro, faixa de laca e reboco claro acima. Só a face de dentro muda; as janelas ficam. */
    private void walls() {
        int[] top = {11, 26, 41};
        for (int f = 0; f < 3; f++) {
            for (int x = -54; x <= 54; x++) {
                for (int z = -5; z <= 58; z++) {
                    for (int y = FLOORS[f] + 1; y <= top[f]; y++) {
                        Block b = d.get(x, y, z).getBlock();
                        int h = y - FLOORS[f];
                        if (h < 5 || b != RED_CONCRETE) {
                            continue;
                        }
                        for (Direction side : Direction.Plane.HORIZONTAL) {
                            int nx = x + side.getStepX();
                            int nz = z + side.getStepZ();
                            if (d.air(nx, y, nz) && closer(x, z, nx, nz, FLOORS[f])) {
                                d.set(x, y, z, h == 5 ? STRIPPED_DARK_OAK_LOG : SMOOTH_SANDSTONE);
                                break;
                            }
                        }
                    }
                    // Linha de neon por toda a volta, acima das janelas.
                    int y = FLOORS[f] + 7;
                    if (d.free(x, y, z)) {
                        for (Direction side : Direction.Plane.HORIZONTAL) {
                            int bx = x - side.getStepX();
                            int bz = z - side.getStepZ();
                            if (closer(bx, bz, x, z, FLOORS[f]) && d.is(bx, y, bz, SMOOTH_SANDSTONE)) {
                                d.put(x, y, z, NEON_AMBER, side);
                                break;
                            }
                        }
                    }
                }
            }
        }
    }

    /** Se (nx, nz) fica dentro de uma torre e mais perto do centro dela do que (x, z). */
    private static boolean closer(int x, int z, int nx, int nz, int floor) {
        for (int[] c : ROUND) {
            double near = Math.hypot(nx - c[0], nz - c[1]);
            if (near < c[2] + (floor == 0 ? GROUND : 0) && near < Math.hypot(x - c[0], z - c[1])) {
                return true;
            }
        }
        return false;
    }

    /** Mesa comprida com cadeiras de um lado. front é o lado do visitante, norte ou sul. */
    private void desks(int x0, int x1, int y, int z, Direction front) {
        d.fill(x0, y, z, x1, y, z, DESK, front);
        int behind = z - front.getStepZ();
        for (int x = x0 + 1; x < x1; x += 3) {
            d.put(x, y, behind, CHAIR, front);
        }
    }

    // M01
    private void reception() {
        d.clear(-9, 1, 26, 9, 3, 31);
        desks(-7, 7, 1, 31, SOUTH);
        d.put(-7, 1, 30, DESK, WEST);
        d.put(7, 1, 30, DESK, EAST);
        for (int side : new int[] {-1, 1}) {
            d.put(side * 5, 2, 31, TERMINAL, NORTH);
            d.put(side * 7, 2, 31, ANDON);
            d.put(side * 2, 2, 31, STUDY, NORTH);
            d.put(side * 9, 1, 27, TANSU, SOUTH);
            d.put(side * 9, 2, 27, BONSAI);
            d.fill(Math.min(side * 6, side * 8), 1, 26, Math.max(side * 6, side * 8), 1, 26, SCROLL_SHELF, SOUTH);
            d.put(side * 7, 2, 26, side < 0 ? RADIO : TEA, SOUTH);
            // Bancos ao longo do tapete, entre as colunas de luz.
            for (int z = 41; z <= 44; z++) {
                d.put(side * 6, 1, z, SOFA, side < 0 ? EAST : WEST);
            }
        }
        d.put(-1, 2, 31, STAMP, SOUTH);
        d.put(1, 2, 31, FOLDERS, SOUTH);
        d.put(0, 2, 31, PHONE, SOUTH);
        d.put(-3, 2, 31, TYPEWRITER, SOUTH);
        d.put(3, 2, 31, FAN, SOUTH);
        // Painel à frente das colunas do térreo. O mapa fica no bloco seguinte.
        d.box(-3, 3, 25, 3, 7, 25, DARK_OAK_PLANKS);
        for (int x : new int[]{-3, 3}) d.set(x, 6, 27, LIGHT);
        for (int x : new int[] {-6, 0, 6}) {
            d.wall(x, 6, 23, NEON_RED, NORTH);
        }
        d.hang(0, 7, 38, CHANDELIER);
        d.hang(0, 7, 48, CHANDELIER);
        d.hang(-4, 7, 28, CHOCHIN);
        d.hang(4, 7, 28, CHOCHIN);
    }

    // M02
    private void waiting(int side) {
        int c = side * 14;
        d.clear(c - 2, 1, 37, c + 2, 2, 41);
        d.clear(c - 2, 1, 43, c + 2, 2, 46);
        d.fill(c - 2, 1, 37, c + 2, 1, 37, SOFA, SOUTH);
        d.fill(c - 2, 1, 45, c + 2, 1, 45, SOFA, NORTH);
        d.fill(c - 1, 1, 40, c + 1, 1, 40, TABLE, SOUTH);
        d.mats(c - 2, 0, 38, c + 2, 41);
        d.put(c - side, 2, 40, KETTLE, SOUTH);
        d.put(c, 2, 40, TEA);
        d.put(c + side, 2, 40, STUDY, SOUTH);
        d.put(c + 3 * side, 1, 37, TANSU, SOUTH);
        d.put(c + 3 * side, 2, 37, RADIO, SOUTH);
        d.hang(c, 6, 40, CHOCHIN);
    }

    // M03
    private void missions(int side) {
        int c = side * 20;
        d.clear(c - 4, 1, 24, c + 4, 3, 30);
        // Dois blocos livres atrás dos atendentes. Os rolos ficam abaixo do rank.
        for (int x : new int[]{c - 3, c + 3}) {
            d.box(x, 1, 24, x, 5, 24, STRIPPED_DARK_OAK_LOG);
            d.put(x, 6, 24, ANDON);
        }
        d.box(c - 2, 5, 24, c + 2, 5, 24, DARK_OAK_PLANKS);
        int column = c - 2;
        for (var rank : java.util.List.of(RANK_D, RANK_C, RANK_B, RANK_A, RANK_S)) {
            d.put(column, 1, 24, TANSU, SOUTH);
            d.put(column, 2, 24, MISSIONS, SOUTH);
            d.put(column, 3, 24, ROLLS, SOUTH);
            d.put(column++, 4, 24, rank, SOUTH);
        }
        d.set(c, 4, 25, LIGHT);
        desks(c - 3, c + 3, 1, 28, SOUTH);
        d.put(c - 1, 2, 28, SCROLL_OPEN, SOUTH);
        d.put(c + 1, 2, 28, STAMP, SOUTH);
        d.put(c - 2, 2, 28, TERMINAL, NORTH);
        d.put(c, 2, 28, STUDY, NORTH);
        d.put(c + 2, 2, 28, TYPEWRITER, SOUTH);
        d.put(c + 3, 1, 27, MISSIONS, SOUTH);
        d.put(c + 3, 2, 27, MISSIONS, SOUTH);
        d.put(c + 3, 3, 27, FAN, SOUTH);
        d.put(c - 3, 1, 27, TANSU, SOUTH);
        d.put(c - 3, 2, 27, ANDON);
        for (int x = c - 2; x <= c + 2; x += 2) {
            d.put(x, 1, 31, side < 0 ? CUSHION_BLUE : CUSHION_RED);
        }
        d.hang(c - 2, 6, 28, CHOCHIN);
        d.hang(c + 2, 6, 28, CHOCHIN);
    }

    // M06
    private void archive() {
        // Reaproveita as quatro estantes sem avançar sobre o corredor estreito.
        for (int x = -12; x <= 12; x++) {
            if (!d.is(x, 1, 7, BOOKSHELF)) continue;
            d.put(x, 1, 7, Math.abs(x) < 8 ? SEALED_SAFE : TANSU, SOUTH);
            d.put(x, 2, 7, Math.abs(x) < 8 ? MISSIONS : ROLLS, SOUTH);
            d.put(x, 3, 7, ROLLS, SOUTH);
            d.put(x, 4, 7, SCROLL_SHELF, SOUTH);
        }
        d.put(0, 2, 9, INK, SOUTH);
        d.fill(-1, 1, 9, 1, 1, 9, TABLE, SOUTH);
        for (int x = -1; x <= 1; x += 2) {
            d.put(x, 1, 8, CUSHION_RED);
            d.put(x, 1, 10, CUSHION_BLUE);
        }
        d.put(-1, 2, 9, STUDY, SOUTH);
        d.put(1, 2, 9, ANDON);
        d.wall(0, 2, 4, SCROLL_GEAR, SOUTH);
        for (int x : new int[] {-8, 0, 8}) {
            d.hang(x, 6, 10, CHOCHIN);
        }
    }

    // M04
    private void library() {
        for (int x0 : new int[] {-48, -37}) {
            int x1 = x0 + 6;
            d.clear(x0 - 1, 1, 14, x1 + 1, 3, 18);
            d.mats(x0, 0, 14, x1, 18);
            d.fill(x0 + 1, 1, 16, x1 - 1, 1, 16, TABLE, SOUTH);
            for (int x = x0 + 1; x < x1; x += 2) {
                d.put(x, 1, 15, CUSHION_RED);
                d.put(x, 1, 17, CUSHION_BLUE);
                d.put(x, 2, 16, x == x0 + 3 ? ANDON : STUDY, SOUTH);
            }
            d.put(x0 + 1, 2, 16, SCROLL_OPEN, SOUTH);
            d.put(x0 + 2, 2, 16, INK, SOUTH);
            d.put(x0 + 4, 2, 16, SCROLL_OPEN, NORTH);
            d.hang(x0 + 3, 6, 16, CHOCHIN);
        }
        d.put(-30, 1, 2, SCROLL_SHELF, SOUTH);
        d.put(-30, 2, 2, BONSAI);
    }

    // M05: um leito por divisória, no lugar dos blocos de lã.
    private void infirmary() {
        for (int x = 24; x <= 50; x++) {
            for (int z = 0; z <= 30; z++) {
                if (d.is(x, 1, z, CYAN_WOOL) && !d.is(x - 1, 1, z, CYAN_WOOL) && !d.is(x, 1, z - 1, CYAN_WOOL)
                        && d.is(x + 2, 1, z, CYAN_WOOL)) {
                    // Neste vão passa a escada: o leito não cabe e os degraus ficam livres.
                    boolean stairs = d.is(x + 1, 1, z + 1, SPRUCE_STAIRS);
                    for (int j = z; j <= z + 3; j++) {
                        for (int i = x; i <= x + 2; i++) {
                            if (d.is(i, 1, j, CYAN_WOOL)) {
                                d.clear(i, 1, j, i, 2, j);
                            }
                        }
                    }
                    if (stairs) {
                        continue;
                    }
                    bed(x + 1, 1, z);
                    d.put(x, 1, z, TANSU, SOUTH);
                    d.put(x, 2, z, VITALS, SOUTH);
                    d.put(x + 2, 1, z + 1, CUSHION_BLUE);
                }
                for (int y = 1; y <= 5; y++) {
                    if (d.is(x, y, z, SCROLL_SHELF.get())) {
                        d.put(x, y, z, MEDICINE, SOUTH);
                        if (d.is(x, y + 1, z, SEA_LANTERN)) {
                            d.put(x, y + 1, z, ANDON);
                        }
                    }
                }
            }
        }
        d.clear(35, 1, 22, 35, 4, 22);
        // Atendimento e espera, entre as duas fileiras de leitos.
        d.clear(33, 1, 14, 50, 3, 18);
        desks(43, 49, 1, 16, SOUTH);
        d.put(44, 2, 16, TERMINAL, NORTH);
        d.put(46, 2, 16, STUDY, NORTH);
        d.put(48, 2, 16, VITALS, SOUTH);
        d.put(49, 2, 16, PHONE, SOUTH);
        d.hang(46, 6, 17, CHOCHIN);
        d.fill(35, 1, 18, 39, 1, 18, SOFA, NORTH);
        d.fill(36, 1, 16, 38, 1, 16, TABLE, SOUTH);
        d.put(37, 2, 16, TEA);
        d.hang(37, 6, 16, CHOCHIN);
    }

    /** Cama com a cabeceira para o norte. */
    private void bed(int x, int y, int z) {
        var foot = Decorator.facing(LIGHT_BLUE_BED, NORTH);
        d.set(x, y, z, foot.setValue(BedBlock.PART, BedPart.HEAD));
        d.set(x, y, z + 1, foot);
    }

    // M07
    private void council() {
        int y = 14;
        d.clear(-8, y, 25, 8, y + 3, 45);
        d.fill(-1, y, 30, 1, y, 40, TABLE, SOUTH);
        for (int z = 30; z <= 40; z += 2) {
            d.put(-3, y, z, z % 4 == 0 ? CUSHION_BLUE : CUSHION_RED);
            d.put(3, y, z, z % 4 == 0 ? CUSHION_BLUE : CUSHION_RED);
            d.put(-1, y + 1, z, STUDY, WEST);
            d.put(1, y + 1, z, STUDY, EAST);
        }
        d.put(0, y + 1, 31, PRESSURE, SOUTH);
        for (int x : new int[]{-4, 0, 4}) d.set(x, y + 4, 25, LIGHT);
        d.put(0, y + 1, 35, TACTICS, SOUTH);
        d.put(0, y + 1, 34, SCROLL_OPEN, WEST);
        d.put(0, y + 1, 36, SCROLL_OPEN, EAST);
        d.put(0, y + 1, 39, ANDON);
        d.put(0, y, 28, SOFA, SOUTH);
        d.put(0, y, 42, CUSHION_RED);
        for (int x = -2; x <= 2; x++) {
            d.put(x, y, 26, SCREEN, SOUTH);
        }
        for (int side : new int[] {-1, 1}) {
            d.put(side * 5, y, 26, TANSU, SOUTH);
            d.put(side * 5, y + 1, 26, BONSAI);
        }
        d.hang(0, y + 6, 32, CHANDELIER);
        d.hang(0, y + 6, 39, CHANDELIER);
    }

    private void advisor(int side) {
        int c = side * 16;
        int y = 14;
        d.clear(c - 3, y, 28, c + 3, y + 3, 33);
        desks(c - 2, c + 2, y, 31, SOUTH);
        d.put(c - 1, y + 1, 31, TERMINAL, NORTH);
        d.put(c + 1, y + 1, 31, STUDY, NORTH);
        d.put(c, y, 34, CUSHION_RED);
        d.put(c + 3 * side, y, 31, SCROLL_SHELF, SOUTH);
        d.put(c + 3 * side, y + 1, 31, side < 0 ? RADIO : TEA, SOUTH);
        d.hang(c, y + 6, 32, CHOCHIN);
        d.hang(c, y + 6, 42, CHOCHIN);
        d.fill(c - 1, y, 44, c + 1, y, 44, SOFA, NORTH);
        d.put(c, y, 42, TABLE);
        d.put(c, y + 1, 42, TEA);
    }

    // M08
    private void classroom() {
        int y = 14;
        d.clear(-41, y, 5, -29, y + 5, 5);
        d.clear(-43, y, 14, -27, y + 3, 26);
        for (int z : new int[] {18, 21, 24}) {
            for (int c : new int[] {-43, -38, -33}) {
                if (!d.solid(c, y - 1, z)) {
                    continue; // Aqui o piso termina no vão entre as torres.
                }
                d.fill(c - 1, y, z, c + 1, y, z, DESK, NORTH);
                d.put(c - 1, y, z + 1, CHAIR, NORTH);
                d.put(c + 1, y, z + 1, CHAIR, NORTH);
                d.put(c + (z % 2 == 0 ? 1 : -1), y + 1, z, STUDY, SOUTH);
            }
        }
        d.fill(-37, y, 16, -35, y, 16, DESK, SOUTH);
        d.put(-36, y, 15, CHAIR, SOUTH);
        d.put(-37, y + 1, 16, ANDON);
        d.put(-35, y + 1, 16, RADIO, NORTH);
        d.put(-36, y + 1, 16, TACTICS, SOUTH);
        for (int z : new int[]{18, 21, 24}) {
            for (int c : new int[]{-43, -38, -33}) {
                if (d.is(c, y, z, DESK.get())) d.put(c, y + 1, z, SCROLL_OPEN, NORTH);
            }
        }
        for (int x : new int[] {-43, -38, -33}) {
            d.hang(x, y + 5, 21, CHOCHIN);
        }
        d.hang(-36, y + 5, 16, CHANDELIER);
    }

    // M09
    private void lounge() {
        int y = 14;
        d.clear(30, y, 14, 40, y + 2, 22);
        d.mats(32, y - 1, 16, 38, 20);
        d.put(33, y + 1, 18, KETTLE, SOUTH);
        d.put(37, y + 1, 18, TEA, NORTH);
        d.fill(32, y, 15, 38, y, 15, SOFA, SOUTH);
        d.fill(32, y, 21, 38, y, 21, SOFA, NORTH);
        d.fill(33, y, 18, 37, y, 18, TABLE, SOUTH);
        d.put(34, y + 1, 18, TEA);
        d.put(36, y + 1, 18, ANDON);
        d.put(35, y + 1, 18, SHOGI, SOUTH);
        d.put(30, y, 18, TANSU, EAST);
        d.put(30, y + 1, 18, RADIO, EAST);
        d.put(40, y, 18, TANSU, WEST);
        d.put(40, y + 1, 18, VASE, WEST);
        for (int x = 33; x <= 37; x++) {
            d.put(x, y, 23, SCREEN, SOUTH);
        }
        d.hang(35, y + 6, 18, CHANDELIER);
    }

    // M10 e M11 usam o piso local 28. Quem chega pelo portal oeste vê a secretaria.
    private void office() {
        d.clear(-14, 29, 20, 14, 40, 38);
        d.mats(-10, 28, 20, 11, 38);
        // Janelas com peitoril baixo. O eixo da cadeira fica no meio de um pano de vidro.
        for (int u = -10; u <= 10; u++) {
            int edge = (int) Math.round(Math.sqrt(19 * 19 - u * u));
            boolean post = Math.abs(u) % 4 == 2;
            d.box(edge - 1, 30, 29 + u, edge, 38, 29 + u, post ? STRIPPED_SPRUCE_LOG : PANORAMIC.get());
            d.set(edge - 2, 29, 29 + u, SPRUCE_SLAB);
            d.set(edge - 2, 34, 29 + u, DARK_OAK_PLANKS);
        }
        // Forro e vigas do salão. Luminárias ficam entre as vigas.
        d.box(-13, 37, 20, 14, 37, 38, BIRCH_PLANKS);
        for (int x : new int[]{-13, -4, 4, 13}) {
            d.box(x, 36, 20, x, 36, 38, STRIPPED_DARK_OAK_LOG);
        }
        for (int z : new int[]{21, 26, 32, 37}) {
            d.box(-13, 36, z, 14, 36, z, SPRUCE_PLANKS);
            for (int x : new int[]{-8, 1, 10}) d.put(x, 35, z, KUMIKO);
        }
        for (int z = 20; z <= 46; z++) {
            if (z > 38 && !d.solid(-4, 28, z)) break;
            partition(-4, z, z == 22 || z % 5 == 0);
        }
        for (int x = -3; x <= 14; x++) partition(x, 20, x % 4 == 0);
        for (int z : new int[]{27, 30}) {
            d.box(-4, 29, z, -4, 36, z, STRIPPED_DARK_OAK_LOG);
            d.hang(-5, 31, z, CHOCHIN);
        }
        d.box(-4, 31, 28, -4, 31, 29, DARK_OAK_PLANKS);
        for (int z = 28; z <= 29; z++) {
            var door = Decorator.facing(DARK_OAK_DOOR, EAST).setValue(BlockStateProperties.DOOR_HINGE,
                    z == 28 ? DoorHingeSide.LEFT
                            : DoorHingeSide.RIGHT);
            d.set(-4, 29, z, door);
            d.set(-4, 30, z, door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,
                    DoubleBlockHalf.UPPER));
        }
        // M11. Balcão lateral, espera e eixo livre de duas folhas até o gabinete.
        d.fill(-12, 29, 23, -12, 29, 26, DESK, EAST);
        d.put(-13, 29, 25, CHAIR, EAST);
        d.put(-12, 30, 23, INK, EAST);
        d.put(-12, 30, 24, FILES, EAST);
        d.put(-12, 30, 25, STAMP, WEST);
        d.put(-12, 30, 26, TYPEWRITER, EAST);
        d.put(-11, 29, 22, MISSIONS, EAST);
        d.put(-11, 30, 22, FAN, EAST);
        d.fill(-11, 29, 34, -7, 29, 34, SOFA, NORTH);
        d.fill(-10, 29, 32, -8, 29, 32, TABLE, NORTH);
        d.put(-9, 30, 32, TEA);
        for (int z : new int[]{23, 33}) {
            d.put(-6, 29, z, TANSU, WEST);
            d.put(-6, 30, z, BONSAI);
            d.hang(-9, 33, z, CHOCHIN_RED);
            d.wall(-5, 32, z, SCROLL_MOUNTAIN, WEST);
        }
        // M10. Mesa de cinco módulos, com as duas curvas recuadas para a cadeira.
        d.put(10, 29, 27, LEFT_DESK, WEST);
        d.put(10, 29, 28, CEDAR_DESK, WEST);
        d.put(10, 29, 29, SEAL_DESK, WEST);
        d.put(10, 29, 30, CEDAR_DESK, WEST);
        d.put(10, 29, 31, RIGHT_DESK, WEST);
        d.put(12, 29, 29, IVORY_CHAIR, WEST);
        // Compensa a contraluz do vidro. Não ocupa o tampo nem o encosto.
        d.set(11, 30, 29, LIGHT);
        d.set(9, 29, 29, LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 13));
        d.put(10, 30, 27, INK, WEST);
        d.put(10, 30, 31, SCROLL_OPEN, WEST);
        d.put(10, 30, 28, FOLDERS, WEST);
        d.put(10, 30, 29, STAMP, EAST);
        d.put(10, 30, 30, BINDERS, WEST);
        for (int side : new int[]{-1, 1}) {
            d.put(9, 29, 29 + side * 3, FILES, WEST);
            d.put(10, 29, 29 + side * 3, FILES, SOUTH);
            d.put(12, 29, 29 + side * 5, TANSU, WEST);
            d.put(12, 30, 29 + side * 5, side < 0 ? PHONE : TEA, WEST);
            int z = 29 + side * 7;
            d.fill(0, 29, z, 4, 29, z, SOFA, side < 0 ? SOUTH : NORTH);
            d.fill(1, 29, z - side * 2, 3, 29, z - side * 2, TABLE, SOUTH);
            d.put(2, 30, z - side * 2, side < 0 ? TEA : STUDY, SOUTH);
            d.hang(side < 0 ? 4 : 2, 33, z - side, CHOCHIN);
            d.fill(7, 29, z, 10, 29, z, TANSU, side < 0 ? SOUTH : NORTH);
            d.fill(7, 30, z, 10, 30, z, SCROLL_SHELF, side < 0 ? SOUTH : NORTH);
            d.put(10, 31, z, side < 0 ? VASE : BONSAI);
            d.put(7, 31, z, ANDON);
        }
        d.hang(6, 34, 29, CHANDELIER);
        for (int x : new int[]{0, 4, 8, 12}) d.set(x, 32, 22, LIGHT);
        d.put(3, 30, 34, SHOGI, NORTH);
        for (int z : new int[]{23, 34}) {
            d.wall(-3, 31, z, SCROLL_MOUNTAIN, EAST);
            d.put(-3, 29, z, TANSU, EAST);
            d.put(-3, 30, z, ANDON);
        }
        d.fill(-11, 29, 37, -7, 29, 37, TANSU, NORTH);
        d.fill(-11, 30, 37, -7, 31, 37, SCROLL_SHELF, NORTH);
        d.put(-11, 30, 37, SEALED_SAFE, NORTH);
        d.put(-10, 30, 37, SEALED_SAFE, NORTH);
        d.put(-9, 31, 37, ROLLS, NORTH);
        d.put(-11, 32, 37, ANDON);
        d.put(-7, 32, 37, VASE, NORTH);
        d.fill(-2, 29, 45, 2, 29, 45, SOFA, NORTH);
        d.fill(-1, 29, 43, 1, 29, 43, TABLE, SOUTH);
        d.put(0, 30, 43, TEA);
        d.hang(0, 33, 42, CHOCHIN);
    }

    private void partition(int x, int z, boolean pillar) {
        for (int h = 1; h <= 8; h++) {
            Block b = switch (h) {
                case 1, 2 -> RED_TERRACOTTA;
                case 3, 7, 8 -> DARK_OAK_PLANKS;
                default -> SMOOTH_SANDSTONE;
            };
            d.set(x, 28 + h, z, pillar ? STRIPPED_SPRUCE_LOG : b);
        }
    }

    /** Pergaminhos e relógios nas paredes lisas das torres laterais e do salão. */
    private void hangings() {
        for (int[] c : ROUND) {
            for (int floor : FLOORS) {
                if (floor == 28 && c[0] != 0) {
                    continue;
                }
                int step = c[0] == 0 ? 15 : 30;
                for (int angle = 0; angle < 360; angle += step) {
                    double a = Math.toRadians(angle);
                    // Do centro para fora, a primeira parede na direção mais próxima dos eixos.
                    Direction out = Math.abs(Math.cos(a)) > Math.abs(Math.sin(a))
                            ? Math.cos(a) > 0 ? EAST : WEST : Math.sin(a) > 0 ? SOUTH : NORTH;
                    for (int r = c[2] - 4; r <= c[2] + GROUND; r++) {
                        int x = c[0] + (int) Math.round(Math.cos(a) * r);
                        int z = c[1] + (int) Math.round(Math.sin(a) * r);
                        int bx = x + out.getStepX();
                        int bz = z + out.getStepZ();
                        if (d.is(bx, floor + 2, bz, RED_CONCRETE) && d.is(bx, floor + 3, bz, RED_CONCRETE)
                                && d.air(x, floor + 1, z) && d.air(x, floor + 4, z)) {
                            Supplier<? extends Block> piece = angle % 45 == 0 ? SCROLL_GEAR : SCROLL_MOUNTAIN;
                            d.wall(x, floor + 2, z, piece, out.getOpposite());
                            break;
                        }
                    }
                }
            }
        }
    }

    /** O que falta de luz geral, em pontos afastados das escadas. */
    private void lights() {
        for (int[] p : new int[][] {{-20, 34}, {20, 34}, {-8, 50}, {8, 50}, {-12, 11}, {12, 11}, {-46, 8}, {-28, 8}, {46, 8},
                {28, 8}, {-46, 22}, {-28, 24}, {46, 22}, {28, 24}, {-36, 27}, {36, 27}, {-36, 2}, {36, 2}}) {
            d.hang(p[0], 6, p[1], CHOCHIN);
            d.hang(p[0], 19, p[1], CHOCHIN);
        }
        for (int[] p : new int[][] {{-8, 20}, {8, 20}, {-20, 22}, {20, 22}, {0, 11}, {0, 48}, {-20, 42}, {20, 42}}) {
            d.hang(p[0], 20, p[1], CHOCHIN);
        }
    }
}

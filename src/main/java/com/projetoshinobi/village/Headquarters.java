package com.projetoshinobi.village;

import com.projetoshinobi.npc.NpcLook;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

/**
 * Sede administrativa: octógono de 35 blocos com três andares, subsolo, terraço e uma lanterna no alto, que
 * ilumina o vão central. Aqui x e z são medidos a partir do centro do prédio, com a entrada em z positivo.
 */
final class Headquarters {
    /** Raio octogonal dos dois primeiros andares e do terceiro, que é recuado. */
    private static final int BODY = 17;
    private static final int TOP = 13;
    private static final int PODIUM = 19;
    /** Altura do piso de cada andar; pisa-se um bloco acima. */
    private static final int CELLAR = -6;
    private static final int GROUND = 3;
    private static final int SECOND = 10;
    private static final int THIRD = 17;
    private static final int TERRACE = 24;
    private static final int CROWN = 31;

    private static final String SIGN = "placa.projetoshinobi.";
    private static final int CENTER_X = 21;
    private static final int CENTER_Z = 22;

    private final Frame f;

    private Headquarters(Frame f) {
        this.f = f;
    }

    static void build(Frame f) {
        Headquarters h = new Headquarters(f);
        f.reserve(0);
        h.podium();
        h.shell();
        h.roofs();
        h.portico();
        h.crown();
        h.stairs();
        h.partitions();
        h.lights();
        h.groundFloor();
        h.secondFloor();
        h.thirdFloor();
        h.terrace();
        h.cellar();
        h.garden();
    }

    // ---------------------------------------------------------------- medidas e atalhos

    private static double octagon(int x, int z) {
        int ax = Math.abs(x);
        int az = Math.abs(z);
        return Math.max(Math.max(ax, az), (ax + az) / 1.41421356);
    }

    /** Número do anel octogonal: o anel n tem um bloco de largura e fica a n blocos do centro. */
    private static int ring(int x, int z) {
        return (int) Math.ceil(octagon(x, z));
    }

    private interface Cell {
        void at(int x, int z, int ring);
    }

    private static void eachCell(int radius, Cell cell) {
        for (int z = -radius; z <= radius; z++) {
            for (int x = -radius; x <= radius; x++) {
                int ring = ring(x, z);
                if (ring <= radius) {
                    cell.at(x, z, ring);
                }
            }
        }
    }

    private void set(int x, int y, int z, BlockState state) {
        f.set(x + CENTER_X, y, z + CENTER_Z, state);
    }

    private void set(int x, int y, int z, Block block) {
        set(x, y, z, block.defaultBlockState());
    }

    private void fill(int x0, int y0, int z0, int x1, int y1, int z1, Block block) {
        f.fill(x0 + CENTER_X, y0, z0 + CENTER_Z, x1 + CENTER_X, y1, z1 + CENTER_Z, block);
    }

    private void air(int x, int y, int z) {
        set(x, y, z, Blocks.AIR);
    }

    private void sign(int x, int y, int z, Direction facing, String... lines) {
        f.wallSign(x + CENTER_X, y, z + CENTER_Z, facing, lines);
    }

    private void banner(int x, int y, int z, Direction facing) {
        f.villageBanner(x + CENTER_X, y, z + CENTER_Z, facing);
    }

    private void npc(int x, int y, int z, NpcLook look, int radius, String name) {
        f.npc(x + CENTER_X, y, z + CENTER_Z, look, radius, name);
    }

    private void npc(int x, int y, int z, NpcLook look, int radius) {
        npc(x, y, z, look, radius, null);
    }

    /** Cadeira com o encosto para o lado pedido. */
    private void chair(int x, int y, int z, Direction back) {
        set(x, y, z, Buildings.stairs(Blocks.SPRUCE_STAIRS, back));
    }

    private void plant(int x, int y, int z) {
        set(x, y, z, Blocks.SPRUCE_PLANKS);
        set(x, y + 1, z, Buildings.leaves(Blocks.FLOWERING_AZALEA_LEAVES));
        set(x, y + 2, z, Buildings.leaves(Blocks.AZALEA_LEAVES));
    }

    private void shelf(int x, int y, int z, int height) {
        for (int i = 0; i < height; i++) {
            set(x, y + i, z, i == 0 && (x + z) % 3 == 0 ? Blocks.BARREL : Blocks.BOOKSHELF);
        }
    }

    private static boolean isVertex(int x, int z, int a, int b) {
        int ax = Math.abs(x);
        int az = Math.abs(z);
        return ax == a && az == b || ax == b && az == a;
    }

    // ---------------------------------------------------------------- casca

    private void podium() {
        eachCell(PODIUM + 1, (x, z, ring) -> {
            if (ring > PODIUM) {
                set(x, 0, z, Blocks.POLISHED_ANDESITE);
                return;
            }
            for (int y = 0; y < GROUND; y++) {
                set(x, y, z, y == 1 && Math.floorMod(x * 31 + z * 17, 5) == 0 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS);
            }
            set(x, GROUND, z, ring == PODIUM ? Blocks.CHISELED_STONE_BRICKS : Blocks.POLISHED_ANDESITE);
            if (ring == PODIUM) {
                boolean post = isVertex(x, z, 8, PODIUM) || isVertex(x, z, 3, PODIUM) || x * x == z * z;
                set(x, GROUND + 1, z, post ? Blocks.CHISELED_STONE_BRICKS : Blocks.STONE_BRICK_WALL);
                if (post) {
                    set(x, GROUND + 2, z, Blocks.LANTERN);
                }
            }
        });
        // Avanço da entrada e escadaria.
        fill(-8, 0, 17, 8, GROUND - 1, 23, Blocks.STONE_BRICKS);
        fill(-8, GROUND, 18, 8, GROUND, 23, Blocks.POLISHED_ANDESITE);
        for (int z = 18; z <= 23; z++) {
            for (int x = -8; x <= 8; x++) {
                boolean rail = Math.abs(x) == 8 && z > 18 || z == 23 && Math.abs(x) > 5;
                f.clear(x + CENTER_X, GROUND + 1, z + CENTER_Z, x + CENTER_X, GROUND + 3, z + CENTER_Z);
                if (rail) {
                    set(x, GROUND + 1, z, Blocks.STONE_BRICK_WALL);
                }
            }
        }
        for (int i = 0; i < 3; i++) {
            for (int x = -5; x <= 5; x++) {
                fill(x, 0, 24 + i, x, 2 - i, 24 + i, Blocks.STONE_BRICKS);
                set(x, 3 - i, 24 + i, Buildings.stairs(Blocks.STONE_BRICK_STAIRS, Direction.NORTH));
            }
        }
        for (int side = -1; side <= 1; side += 2) {
            fill(6 * side, 0, 24, 6 * side, 3, 26, Blocks.STONE_BRICKS);
            for (int z = 24; z <= 26; z += 2) {
                set(6 * side, 4, z, Blocks.CHISELED_STONE_BRICKS);
                set(6 * side, 5, z, Blocks.OCHRE_FROGLIGHT);
                set(6 * side, 6, z, Blocks.DARK_PRISMARINE_SLAB);
            }
        }
        for (int x = -6; x <= 6; x++) {
            for (int z = 27; z <= 28; z++) {
                set(x, 0, z, (x + z) % 2 == 0 ? Blocks.POLISHED_ANDESITE : Blocks.POLISHED_DIORITE);
            }
        }
    }

    private void shell() {
        floors();
        wall(BODY, GROUND + 1, SECOND - 1, GROUND + 2, SECOND - 3);
        wall(BODY, SECOND + 1, THIRD - 1, SECOND + 2, SECOND + 4);
        wall(TOP, THIRD + 1, TERRACE - 1, THIRD + 3, THIRD + 5);
        // Pilares do vão central, do salão até o piso do terceiro andar.
        for (int[] p : new int[][] {{3, 8}, {-3, 8}, {8, 3}, {8, -3}, {-8, 3}, {-8, -3}}) {
            set(p[0], GROUND + 1, p[1], Blocks.CHISELED_STONE_BRICKS);
            fill(p[0], GROUND + 2, p[1], p[0], THIRD - 1, p[1], Blocks.STRIPPED_PALE_OAK_LOG);
            set(p[0], SECOND, p[1], Blocks.WAXED_OXIDIZED_CUT_COPPER);
            set(p[0], SECOND - 1, p[1], Blocks.OCHRE_FROGLIGHT);
            set(p[0], THIRD - 2, p[1], Blocks.OCHRE_FROGLIGHT);
        }
    }

    private void floors() {
        eachCell(BODY, (x, z, ring) -> {
            double r = Math.hypot(x, z);
            boolean ray = x == 0 || z == 0 || x * x == z * z;
            Block hall = r < 1.5 ? Blocks.GOLD_BLOCK
                    : r > 7 && r <= 8 || r > 3 && r <= 4 ? Blocks.WAXED_OXIDIZED_CUT_COPPER
                    : r < 7 && ray ? Blocks.DARK_PRISMARINE
                    : ring > 11 ? ((x + z) % 7 == 0 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS)
                    : ring == 11 ? Blocks.POLISHED_DEEPSLATE
                    : (x + z) % 2 == 0 ? Blocks.POLISHED_DIORITE : Blocks.SMOOTH_SANDSTONE;
            set(x, GROUND, z, hall);
            boolean landing = Math.abs(x) <= 2 && z <= 0 && z >= -9;
            if (ring > 7 && !landing) {
                set(x, SECOND, z, ring == 8 ? Blocks.STRIPPED_DARK_OAK_WOOD
                        : beam(x, z) ? Blocks.SPRUCE_PLANKS : Blocks.OAK_PLANKS);
            }
            if (ring > 4 && !(isFlight(x) && z <= -7 && z >= -10)) {
                set(x, THIRD, z, ring == 5 ? Blocks.STRIPPED_DARK_OAK_WOOD
                        : ring >= TOP ? Blocks.DARK_OAK_PLANKS
                        : beam(x, z) ? Blocks.SPRUCE_PLANKS : Blocks.OAK_PLANKS);
            }
            if (ring <= TOP && r > 5) {
                set(x, TERRACE, z, r <= 6.3 ? Blocks.STRIPPED_DARK_OAK_WOOD
                        : (x + z) % 2 == 0 ? Blocks.POLISHED_ANDESITE : Blocks.SMOOTH_STONE);
            }
        });
    }

    /** Linhas de viga que quadriculam o teto de baixo e o piso de cima. */
    private static boolean beam(int x, int z) {
        return Math.floorMod(x, 5) == 0 || Math.floorMod(z, 5) == 0;
    }

    /** Colunas dos dois lances que sobem para o terceiro andar. */
    private static boolean isFlight(int x) {
        return Math.abs(x) == 4 || Math.abs(x) == 5;
    }

    /** Parede octogonal com pilares de madeira escura, faixas de arenito e janelas largas. */
    private void wall(int radius, int from, int to, int windowFrom, int windowTo) {
        int corner = (int) (radius * 0.4142);
        eachCell(radius, (x, z, ring) -> {
            if (ring != radius) {
                return;
            }
            int ax = Math.abs(x);
            int az = Math.abs(z);
            boolean flat = Math.max(ax, az) == radius;
            int along = flat ? Math.min(ax, az) : Math.abs(ax - az);
            boolean post = flat ? along == 2 || along >= corner : along <= 1 || along >= radius * 0.47;
            for (int y = from; y <= to; y++) {
                Block block = y == to ? Blocks.STRIPPED_DARK_OAK_WOOD
                        : post ? Blocks.DARK_OAK_LOG
                        : y >= windowFrom && y <= windowTo ? Blocks.GLASS
                        : y == windowFrom - 1 || y == windowTo + 1 ? Blocks.SMOOTH_SANDSTONE
                        : Blocks.WHITE_TERRACOTTA;
                set(x, y, z, block);
            }
        });
        // Pilastras nas quinas, para a fachada ter relevo.
        for (int a : new int[] {-corner, corner}) {
            for (int side : new int[] {-radius - 1, radius + 1}) {
                fill(a, from, side, a, to, side, Blocks.DARK_OAK_LOG);
                fill(side, from, a, side, to, a, Blocks.DARK_OAK_LOG);
                set(a, from, side, Blocks.CHISELED_STONE_BRICKS);
                set(side, from, a, Blocks.CHISELED_STONE_BRICKS);
            }
        }
    }

    // ---------------------------------------------------------------- telhados

    /** Telha com o topo em meios blocos, preenchida para baixo até a altura pedida. */
    private void tile(int x, int bottom, int z, int topHalves) {
        int full = Math.floorDiv(topHalves, 2);
        for (int y = bottom; y < full; y++) {
            set(x, y, z, Blocks.DARK_PRISMARINE);
        }
        if (topHalves % 2 != 0) {
            set(x, full, z, Blocks.DARK_PRISMARINE_SLAB);
        }
    }

    private void eaves(int x, int y, int z, boolean high) {
        set(x, y, z, high ? Buildings.topSlab(Blocks.DARK_PRISMARINE_SLAB) : Blocks.DARK_PRISMARINE_SLAB.defaultBlockState());
    }

    private void roofs() {
        eachCell(BODY + 3, (x, z, ring) -> {
            boolean ridge = Math.abs(Math.min(Math.abs(x), Math.abs(z)) - Math.max(Math.abs(x), Math.abs(z)) * 0.4142) < 0.55;
            // Saia estreita entre o primeiro e o segundo andar.
            if (ring == BODY + 1) {
                eaves(x, SECOND, z, false);
            } else if (ring == BODY + 2) {
                eaves(x, SECOND - 1, z, true);
            }
            // Telhado largo do segundo andar, com as quinas levantadas.
            if (ring > TOP && ring <= BODY) {
                tile(x, THIRD + 1, z, 2 * THIRD + 3 + BODY - ring + (ridge ? 1 : 0));
            } else if (ring == BODY + 1) {
                eaves(x, THIRD, z, true);
                if ((x + z) % 2 == 0) {
                    set(x, THIRD - 1, z, Buildings.topSlab(Blocks.DARK_OAK_SLAB));
                }
            } else if (ring == BODY + 2) {
                eaves(x, THIRD, z, false);
            } else if (ring == BODY + 3) {
                eaves(x, ridge ? THIRD : THIRD - 1, z, true);
            }
        });
        eachCell(TOP + 4, (x, z, ring) -> {
            boolean ridge = Math.abs(Math.min(Math.abs(x), Math.abs(z)) - Math.max(Math.abs(x), Math.abs(z)) * 0.4142) < 0.55;
            switch (ring - TOP) {
                case 1 -> eaves(x, TERRACE, z, true);
                case 2 -> eaves(x, TERRACE, z, false);
                case 3 -> eaves(x, TERRACE - 1, z, true);
                case 4 -> eaves(x, ridge ? TERRACE : TERRACE - 1, z, false);
                default -> { }
            }
        });
        // Quatro lanternas de papel sobre as diagonais do telhado.
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                int x = 11 * sx;
                int z = 11 * sz;
                fill(x - 1, THIRD + 1, z - 1, x + 1, THIRD + 2, z + 1, Blocks.DARK_PRISMARINE);
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        boolean corner = dx * dz != 0;
                        Block side = corner ? Blocks.DARK_OAK_LOG : Blocks.ORANGE_STAINED_GLASS;
                        fill(x + dx, THIRD + 3, z + dz, x + dx, THIRD + 4, z + dz,
                                dx == 0 && dz == 0 ? Blocks.OCHRE_FROGLIGHT : side);
                        set(x + dx, THIRD + 5, z + dz, Blocks.DARK_PRISMARINE);
                        if (!corner) {
                            set(x + dx * 2, THIRD + 5, z + dz * 2, Blocks.DARK_PRISMARINE_SLAB);
                        }
                    }
                }
                set(x, THIRD + 6, z, Blocks.DARK_PRISMARINE_SLAB);
            }
        }
    }

    /** Pórtico da entrada, com telhado próprio, e o símbolo da vila na parede acima dele. */
    private void portico() {
        for (int z = 18; z <= 24; z++) {
            for (int x = -8; x <= 8; x++) {
                int inside = Math.min(8 - Math.abs(x), 24 - z);
                f.clear(x + CENTER_X, SECOND - 1, z + CENTER_Z, x + CENTER_X, SECOND, z + CENTER_Z);
                tile(x, SECOND - 1, z, 2 * SECOND - 1 + Math.min(inside, 2));
                if (Math.abs(x) <= 7 && z <= 22) {
                    boolean edge = Math.abs(x) == 7 || z == 22;
                    set(x, SECOND - 2, z, edge ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.SPRUCE_PLANKS);
                }
            }
        }
        for (int x : new int[] {-7, -3, 3, 7}) {
            for (int z : new int[] {19, 22}) {
                set(x, GROUND + 1, z, Blocks.CHISELED_STONE_BRICKS);
                fill(x, GROUND + 2, z, x, SECOND - 3, z, Blocks.DARK_OAK_LOG);
            }
            banner(x, SECOND - 3, 23, Direction.SOUTH);
        }
        for (int x : new int[] {-5, 0, 5}) {
            set(x, SECOND - 3, 21, Buildings.hangingLantern(Blocks.LANTERN));
        }
        for (int side = -1; side <= 1; side += 2) {
            plant(5 * side, GROUND + 1, 19);
        }
        sign(0, SECOND - 2, 23, Direction.SOUTH, "", Names.HEADQUARTERS, Names.VILLAGE, "");
        // Porta larga, sempre aberta.
        for (int x = -2; x <= 2; x++) {
            for (int y = GROUND + 1; y <= GROUND + 4; y++) {
                if (Math.abs(x) == 2) {
                    set(x, y, BODY, Blocks.STRIPPED_DARK_OAK_LOG);
                } else {
                    air(x, y, BODY);
                }
            }
            set(x, GROUND + 5, BODY, Blocks.STRIPPED_DARK_OAK_WOOD);
        }
        // Painel do símbolo.
        fill(-2, SECOND + 1, BODY, 2, SECOND + 5, BODY, Blocks.CALCITE);
        for (int side = -1; side <= 1; side += 2) {
            fill(3 * side, SECOND + 1, BODY + 1, 3 * side, SECOND + 6, BODY + 1, Blocks.DARK_OAK_LOG);
        }
        fill(-2, SECOND + 6, BODY + 1, 2, SECOND + 6, BODY + 1, Blocks.STRIPPED_DARK_OAK_WOOD);
        f.painting(CENTER_X, SECOND + 3, CENTER_Z + BODY + 1, Direction.SOUTH, VillageSymbol.FACADE);
    }

    /** Lanterna gigante no alto do vão: vidro alaranjado, telhado pontudo e o lustre pendurado dentro. */
    private void crown() {
        for (int x = -9; x <= 9; x++) {
            for (int z = -9; z <= 9; z++) {
                double r = Math.hypot(x, z);
                if (r > 5 && r <= 6.3) {
                    for (int y = TERRACE + 1; y <= CROWN; y++) {
                        boolean rib = x == 0 || z == 0 || Math.abs(x) == Math.abs(z) || y == TERRACE + 1 || y == TERRACE + 4 || y == CROWN;
                        set(x, y, z, rib ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.ORANGE_STAINED_GLASS);
                    }
                }
                // Aba.
                if (r > 6.3 && r <= 7.4) {
                    eaves(x, CROWN + 1, z, false);
                } else if (r > 7.4 && r <= 8.5) {
                    eaves(x, CROWN, z, true);
                } else if (r > 8.5 && r <= 9.3) {
                    eaves(x, CROWN, z, x * z == 0 || Math.abs(x) == Math.abs(z));
                }
                // Cone, cada vez mais íngreme.
                double[] steps = {6.3, 5.2, 4.2, 3.2, 3.2, 2.3, 2.3, 1.3};
                for (int i = 0; i < steps.length; i++) {
                    if (r <= steps[i] && (r > steps[i] - 1.8 || i == steps.length - 1)) {
                        set(x, CROWN + 1 + i, z, Blocks.DARK_PRISMARINE);
                    }
                }
                if (r > 4 && r <= 5) {
                    set(x, CROWN, z, Blocks.OCHRE_FROGLIGHT);
                }
            }
        }
        set(0, CROWN + 9, 0, Blocks.GOLD_BLOCK);
        set(0, CROWN + 10, 0, Blocks.LIGHTNING_ROD);
        // Lustre de papel com costelas de madeira.
        fill(0, THIRD + 5, 0, 0, CROWN + 7, 0, Blocks.IRON_CHAIN);
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                double r = Math.hypot(x, z);
                if (r <= 1.5) {
                    set(x, THIRD + 4, z, Blocks.DARK_OAK_PLANKS);
                    set(x, THIRD - 2, z, Blocks.DARK_OAK_PLANKS);
                }
                if (r <= 2.3) {
                    for (int y = THIRD - 1; y <= THIRD + 3; y++) {
                        set(x, y, z, y == THIRD + 1 && r > 1.5 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.OCHRE_FROGLIGHT);
                    }
                }
            }
        }
        set(0, THIRD - 3, 0, Buildings.hangingLantern(Blocks.LANTERN));
    }

    // ---------------------------------------------------------------- circulação

    private void stairs() {
        // Escadaria do salão.
        for (int i = 0; i < 6; i++) {
            int z = -4 - i;
            int y = GROUND + 1 + i;
            for (int x = -2; x <= 2; x++) {
                fill(x, GROUND + 1, z, x, y, z, Blocks.SMOOTH_SANDSTONE);
                set(x, y, z, Buildings.stairs(Blocks.SMOOTH_SANDSTONE_STAIRS, Direction.NORTH));
            }
            for (int side = -1; side <= 1; side += 2) {
                fill(3 * side, GROUND + 1, z, 3 * side, y, z, Blocks.DARK_OAK_PLANKS);
                set(3 * side, y + 1, z, Blocks.DARK_OAK_FENCE);
            }
        }
        for (int side = -1; side <= 1; side += 2) {
            fill(3 * side, GROUND + 1, -3, 3 * side, GROUND + 2, -3, Blocks.DARK_OAK_LOG);
            set(3 * side, GROUND + 3, -3, Blocks.LANTERN);
        }
        // Dois lances que voltam por cima do vão até o terceiro andar.
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 6; i++) {
                int z = -12 + i;
                int y = SECOND + 1 + i;
                for (int x = 4; x <= 5; x++) {
                    set(x * side, y, z, Buildings.stairs(Blocks.SPRUCE_STAIRS, Direction.SOUTH));
                    if (i > 0) {
                        set(x * side, y - 1, z, Buildings.upsideStairs(Blocks.SPRUCE_STAIRS, Direction.NORTH));
                    }
                }
                for (int x = 3; x <= 6; x += 3) {
                    if (i > 2 || i == 0) {
                        set(x * side, y, z, Blocks.DARK_OAK_PLANKS);
                    }
                    if (y + 1 < THIRD && i > 2) {
                        set(x * side, y + 1, z, Blocks.DARK_OAK_FENCE);
                    }
                }
            }
        }
        // Escada do terraço, junto da parede oeste do terceiro andar.
        for (int i = 0; i < 6; i++) {
            for (int x = -12; x <= -11; x++) {
                set(x, THIRD + 1 + i, 3 - i, Buildings.stairs(Blocks.DARK_OAK_STAIRS, Direction.NORTH));
                if (i > 0) {
                    fill(x, THIRD + 1, 3 - i, x, THIRD + i, 3 - i, Blocks.SPRUCE_PLANKS);
                }
                f.clear(x + CENTER_X, TERRACE, 3 - i + CENTER_Z);
            }
        }
        // O último degrau de cada escada fica embutido na borda do piso de cima.
        for (int x = -2; x <= 2; x++) {
            set(x, SECOND, -10, Buildings.stairs(Blocks.SMOOTH_SANDSTONE_STAIRS, Direction.NORTH));
        }
        for (int x : new int[] {-5, -4, 4, 5}) {
            set(x, THIRD, -6, Buildings.stairs(Blocks.SPRUCE_STAIRS, Direction.SOUTH));
        }
        for (int x = -12; x <= -11; x++) {
            set(x, TERRACE, -3, Buildings.stairs(Blocks.DARK_OAK_STAIRS, Direction.NORTH));
        }
        // Guarda-corpos dos vãos.
        eachCell(TOP, (x, z, ring) -> {
            if (ring == 8 && !(Math.abs(x) <= 2 && z < 0) && !(Math.abs(x) == 3 && z == -8) && !isVertex(x, z, 3, 8)) {
                set(x, SECOND + 1, z, Blocks.DARK_OAK_FENCE);
            }
            if (ring == 5) {
                set(x, THIRD + 1, z, Blocks.DARK_OAK_FENCE);
            }
            boolean beside = (Math.abs(x) == 3 || Math.abs(x) == 6) && z <= -7 && z >= -10;
            if (beside || isFlight(x) && z == -11) {
                set(x, THIRD + 1, z, Blocks.DARK_OAK_FENCE);
            }
        });
        for (int side = -1; side <= 1; side += 2) {
            set(3 * side, SECOND + 1, -9, Blocks.DARK_OAK_FENCE);
        }
    }

    private void partitions() {
        eachCell(BODY - 1, (x, z, ring) -> {
            int ax = Math.abs(x);
            int az = Math.abs(z);
            boolean northHall = z < 0 && ax <= 6;
            boolean divider = z != 0 && az == 7 && ax >= 11 || ax == 7 && z <= -10;
            if (ring == 11 && !northHall || divider && ring > 10) {
                boolean door = ring == 11 && !divider && (ax <= 1 || az <= 1 || Math.abs(ax - az) <= 1);
                for (int y = SECOND + 1; y < THIRD; y++) {
                    if (door && y <= SECOND + 3) {
                        continue;
                    }
                    boolean post = isVertex(x, z, 11, 4) || isVertex(x, z, 11, 2) || divider && ring % 4 == 0;
                    set(x, y, z, post ? Blocks.STRIPPED_DARK_OAK_LOG
                            : y == THIRD - 1 || y == SECOND + 4 ? Blocks.DARK_OAK_PLANKS
                            : y == SECOND + 1 ? Blocks.SPRUCE_PLANKS : Blocks.CALCITE);
                }
            }
        });
        eachCell(TOP - 1, (x, z, ring) -> {
            boolean office = z == 7;
            boolean council = x == 7 && z <= 6 && z >= -7 || z == -7 && x > 7;
            if (office || council) {
                boolean door = office && Math.abs(x) <= 1 || council && x == 7 && Math.abs(z) <= 1;
                for (int y = THIRD + 1; y < TERRACE; y++) {
                    if (door && y <= THIRD + 3) {
                        continue;
                    }
                    boolean post = office ? Math.abs(x) == 2 || Math.abs(x) == 7 : Math.abs(z) == 2 || z == -7 && x == 7;
                    set(x, y, z, post ? Blocks.STRIPPED_DARK_OAK_LOG
                            : y == TERRACE - 1 || y == THIRD + 4 ? Blocks.DARK_OAK_PLANKS
                            : y == THIRD + 1 ? Blocks.SPRUCE_PLANKS : Blocks.CALCITE);
                }
            }
        });
    }

    /** Luz embutida no teto de cada andar e lanternas penduradas. */
    private void lights() {
        eachCell(BODY - 1, (x, z, ring) -> {
            boolean grid = Math.floorMod(x, 5) == 0 && Math.floorMod(z, 5) == 0;
            if (grid && ring > 9 && !(z < 0 && Math.abs(x) <= 6)) {
                set(x, SECOND, z, Blocks.OCHRE_FROGLIGHT);
                set(x, SECOND - 1, z, Buildings.hangingLantern(Blocks.LANTERN));
            }
            if (grid && ring > 11) {
                set(x, THIRD, z, Blocks.OCHRE_FROGLIGHT);
            }
            if (grid && ring > 6 && ring < TOP && !(x < -9 && Math.abs(z) < 6)) {
                set(x, TERRACE, z, Blocks.OCHRE_FROGLIGHT);
            }
        });
        for (int x : new int[] {-1, 1}) {
            set(x * 3, SECOND - 1, -13, Buildings.hangingLantern(Blocks.LANTERN));
            set(x, THIRD - 1, -13, Buildings.hangingLantern(Blocks.LANTERN));
            set(x * 9, THIRD - 1, x * 5, Buildings.hangingLantern(Blocks.LANTERN));
            set(x * 9, THIRD - 1, -x * 5, Buildings.hangingLantern(Blocks.LANTERN));
        }
    }

    // ---------------------------------------------------------------- térreo

    private void groundFloor() {
        int y = GROUND + 1;
        // Passadeira da porta até a escadaria.
        for (int z = -3; z <= 16; z++) {
            for (int x = -2; x <= 2; x++) {
                if (z >= 2 || z <= -2) {
                    set(x, y, z, Math.abs(x) == 2 ? Blocks.YELLOW_CARPET : Blocks.CYAN_CARPET);
                }
            }
        }
        banner(3, y + 5, 7, Direction.NORTH);
        banner(-3, y + 5, 7, Direction.NORTH);
        for (int z : new int[] {-3, 3}) {
            banner(7, y + 5, z, Direction.WEST);
            banner(-7, y + 5, z, Direction.EAST);
        }
        // Recepção, dos dois lados da entrada.
        for (int side = -1; side <= 1; side += 2) {
            fill(4 * side, y, 12, 4 * side, y, 14, Blocks.DARK_OAK_PLANKS);
            for (int x = 5; x <= 7; x++) {
                set(x * side, y, 12, Buildings.upsideStairs(Blocks.DARK_OAK_STAIRS, Direction.SOUTH));
            }
            set(4 * side, y + 1, 12, Blocks.LANTERN);
            set(6 * side, y + 1, 12, Blocks.POTTED_CHERRY_SAPLING);
            sign(5 * side, y, 11, Direction.NORTH, "", SIGN + "recepcao", "", "");
            shelf(7 * side, y, 15, 1);
            shelf(5 * side, y, 16, 1);
            // Bancos de espera nas quinas da frente.
            for (int i = 0; i < 3; i++) {
                chair((11 + i) * side, y, 9 - i, side > 0 ? Direction.EAST : Direction.WEST);
            }
            plant(10 * side, y, 11);
            plant(14 * side, y, 8);
            plant(13 * side, y, -9);
        }
        npc(6, y, 14, NpcLook.CLERK, 1);
        missionHall(y);
        serviceDesk(y);
        // Fundo, atrás da escadaria: estante e a descida para o subsolo.
        fill(-2, y, -10, 2, SECOND - 1, -10, Blocks.DARK_OAK_PLANKS);
        for (int x = -2; x <= 2; x++) {
            shelf(x, y, -11, 3);
        }
        for (int x = -4; x <= 4; x++) {
            set(x, y, -13, x == 0 ? Blocks.DARK_OAK_LOG : Blocks.IRON_BARS);
        }
        set(0, y + 1, -13, Blocks.SOUL_LANTERN);
        fill(-5, y, -15, -5, y, -14, Blocks.IRON_BARS);
        sign(0, y, -12, Direction.SOUTH, "", SIGN + "acesso_restrito", "", "");
        npc(6, y, -12, NpcLook.ELITE_GUARD, 1);
        npc(-5, y, 6, NpcLook.CIVILIAN_A, 6);
    }

    /** Ala oeste: balcão e quadro de missões, prontos para receber as missões de verdade. */
    private void missionHall(int y) {
        for (int z = -5; z <= 5; z++) {
            fill(-15, y, z, -15, y + 4, z, Math.abs(z) == 5 ? Blocks.DARK_OAK_LOG : Blocks.STRIPPED_SPRUCE_WOOD);
            set(-15, y + 5, z, Blocks.DARK_PRISMARINE);
            set(-14, y + 5, z, Buildings.stairs(Blocks.DARK_PRISMARINE_STAIRS, Direction.WEST));
            if (Math.abs(z) < 5) {
                set(-15, y, z, Blocks.BARREL);
            }
            if (Math.abs(z) <= 4 && z != 0) {
                set(-12, y, z, Math.abs(z) == 4 ? Blocks.DARK_OAK_LOG.defaultBlockState()
                        : Buildings.upsideStairs(Blocks.DARK_OAK_STAIRS, Direction.WEST));
            }
        }
        String[] ranks = {"missao_d", "missao_c", "missao_b", "missao_a"};
        for (int i = 0; i < 4; i++) {
            sign(-14, y + 1, -3 + 2 * i, Direction.EAST, "", SIGN + ranks[i], "", "");
        }
        sign(-14, y + 3, 0, Direction.EAST, "", SIGN + "missoes", "", "");
        set(-12, y + 1, -4, Blocks.LANTERN);
        set(-12, y + 1, 4, Blocks.LANTERN);
        set(-12, y + 1, 2, Blocks.LECTERN.defaultBlockState()
                .setValue(net.minecraft.world.level.block.LecternBlock.FACING, Direction.WEST));
        set(-12, y + 1, -2, Blocks.CANDLE);
        npc(-13, y, 0, NpcLook.CLERK, 1);
        npc(-9, y, 0, NpcLook.GUARD_B, 4);
    }

    /** Ala leste: atendimento aos ninjas. */
    private void serviceDesk(int y) {
        for (int z = -5; z <= 5; z++) {
            boolean post = z == -5 || z == 5 || z == -2 || z == 2;
            if (z != 0) {
                set(12, y, z, post ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState()
                        : Buildings.upsideStairs(Blocks.SPRUCE_STAIRS, Direction.EAST));
            }
            if (post) {
                fill(12, y + 1, z, 12, y + 3, z, Blocks.DARK_OAK_FENCE);
            }
            set(12, y + 4, z, Blocks.STRIPPED_DARK_OAK_WOOD);
            shelf(15, y, z, Math.abs(z) > 2 ? 3 : 1);
        }
        sign(11, y + 4, 0, Direction.WEST, "", SIGN + "atendimento", "", "");
        sign(11, y + 4, -4, Direction.WEST, "", SIGN + "promocoes", "", "");
        sign(11, y + 4, 4, Direction.WEST, "", SIGN + "informacoes", "", "");
        set(12, y + 1, -3, Blocks.CANDLE);
        set(12, y + 1, 3, Blocks.POTTED_FERN);
        npc(13, y, 3, NpcLook.CLERK, 1);
        npc(13, y, -3, NpcLook.CIVILIAN_B, 1);
    }

    // ---------------------------------------------------------------- segundo andar

    private void desk(int x, int y, int z, Direction seat) {
        for (int i = 0; i <= 1; i++) {
            set(x + i, y, z, Buildings.upsideStairs(Blocks.DARK_OAK_STAIRS, seat));
        }
        set(x, y + 1, z, Blocks.CANDLE);
        chair(x + 1, y, z + seat.getStepZ(), seat);
    }

    private void secondFloor() {
        int y = SECOND + 1;
        // Administração, na frente.
        for (int x : new int[] {-9, -5, 4, 8}) {
            desk(x, y, 13, Direction.SOUTH);
        }
        for (int x = -7; x <= 7; x++) {
            if (Math.abs(x) > 1) {
                set(x, y, 16, Math.abs(x) % 3 == 0 ? Blocks.BARREL : Blocks.BOOKSHELF);
            }
        }
        set(0, y, 15, Blocks.LECTERN);
        sign(3, y + 2, 10, Direction.NORTH, "", SIGN + "administracao", "", "");
        npc(-2, y, 14, NpcLook.CLERK, 3);
        npc(6, y, 15, NpcLook.CIVILIAN_C, 3);
        // Arquivo, no oeste e no noroeste.
        for (int z : new int[] {-6, -4, 4, 6}) {
            for (int x = -16; x <= -13; x++) {
                shelf(x, y, z, 4);
            }
        }
        for (int z = -2; z <= 2; z++) {
            shelf(-16, y, z, 1);
        }
        set(-14, y, 0, Blocks.LECTERN);
        sign(-10, y + 2, -3, Direction.EAST, "", SIGN + "arquivo", "", "");
        npc(-13, y, 1, NpcLook.ARCHIVIST, 2);
        for (int i = 0; i < 4; i++) {
            shelf(-13 + i, y, -9 - i, 3);
        }
        set(-9, y, -9, Blocks.CARTOGRAPHY_TABLE);
        // Salas de reunião, no leste e no nordeste.
        for (int z = -4; z <= 4; z++) {
            set(14, y, z, Buildings.topSlab(Blocks.DARK_OAK_SLAB));
            if (z % 2 == 0) {
                chair(13, y, z, Direction.WEST);
                chair(15, y, z, Direction.EAST);
            }
        }
        set(14, y + 1, -2, Blocks.CANDLE);
        set(14, y + 1, 2, Blocks.CANDLE);
        set(14, y + 1, 0, Blocks.POTTED_AZALEA);
        plant(14, y, 6);
        plant(14, y, -6);
        sign(10, y + 2, 3, Direction.WEST, "", SIGN + "reunioes", "", "");
        set(10, y, -11, Buildings.topSlab(Blocks.DARK_OAK_SLAB));
        set(11, y, -11, Buildings.topSlab(Blocks.DARK_OAK_SLAB));
        set(10, y + 1, -11, Blocks.CANDLE);
        chair(10, y, -12, Direction.NORTH);
        chair(12, y, -11, Direction.EAST);
        // Patamar norte, com janela grande.
        fill(-1, y, -16, 1, y, -16, Blocks.SPRUCE_PLANKS);
        for (int x : new int[] {-1, 0, 1}) {
            chair(x, y, -15, Direction.NORTH);
        }
        plant(-5, y, -15);
        plant(5, y, -15);
        for (int z = -14; z <= -11; z++) {
            for (int x = -2; x <= 2; x++) {
                set(x, y, z, Math.abs(x) == 2 || z == -14 ? Blocks.YELLOW_CARPET : Blocks.CYAN_CARPET);
            }
        }
    }

    // ---------------------------------------------------------------- terceiro andar

    private void thirdFloor() {
        int y = THIRD + 1;
        // Gabinete de quem lidera a vila, com vista para a avenida.
        for (int x = -4; x <= 4; x++) {
            for (int z = 8; z <= 12; z++) {
                set(x, y, z, Math.abs(x) == 4 || z == 8 ? Blocks.YELLOW_CARPET : Blocks.CYAN_CARPET);
            }
        }
        for (int x = -2; x <= 2; x++) {
            set(x, y, 10, Math.abs(x) == 2 ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState()
                    : Buildings.upsideStairs(Blocks.DARK_OAK_STAIRS, Direction.SOUTH));
        }
        set(-2, y + 1, 10, Blocks.LANTERN);
        set(1, y + 1, 10, Blocks.CANDLE);
        set(2, y + 1, 10, Blocks.POTTED_CHERRY_SAPLING);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 3; i++) {
                shelf((9 - i) * side, y, 8 + i, 3);
            }
            plant(6 * side, y, 11);
            chair(3 * side, y, 9, side > 0 ? Direction.EAST : Direction.WEST);
            banner(4 * side, y + 3, 8, Direction.SOUTH);
        }
        sign(3, y + 2, 6, Direction.NORTH, "", SIGN + "gabinete", "", "");
        npc(0, y, 12, NpcLook.LEADER, 1, Names.LEADER);
        npc(-3, y, 6, NpcLook.ELITE_GUARD, 1);
        // Sala do conselho.
        for (int z = -4; z <= 4; z++) {
            set(10, y, z, Buildings.topSlab(Blocks.DARK_OAK_SLAB));
            set(10, y + 1, z, z % 4 == 0 ? Blocks.CANDLE : Blocks.CYAN_CARPET);
            if (z % 2 == 0) {
                chair(9, y, z, Direction.WEST);
                chair(11, y, z, Direction.EAST);
            }
        }
        chair(10, y, -5, Direction.NORTH);
        plant(9, y, 6);
        sign(6, y + 2, 3, Direction.WEST, "", SIGN + "conselho", "", "");
        banner(9, y + 3, -6, Direction.SOUTH);
        npc(8, y, 5, NpcLook.HERON_B, 3);
        // Sala de espera ao norte e a oeste.
        for (int x = -1; x <= 1; x++) {
            chair(x, y, -12, Direction.NORTH);
        }
        plant(-2, y, -12);
        plant(2, y, -12);
        for (int i = 0; i < 4; i++) {
            shelf(-11 + i, y, -6 - i, 2);
            shelf(8 + i, y, -11 + i, 2);
        }
        set(-9, y, 5, Blocks.CARTOGRAPHY_TABLE);
        fill(-10, y, -2, -10, y + 3, 0, Blocks.SPRUCE_PLANKS);
        sign(-9, y + 2, -1, Direction.EAST, "", SIGN + "terraco", "", "");
    }

    private void terrace() {
        int y = TERRACE + 1;
        eachCell(TOP, (x, z, ring) -> {
            if (ring == TOP) {
                boolean post = isVertex(x, z, TOP, 5) || isVertex(x, z, TOP, 0) || x * x == z * z;
                set(x, y, z, post ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.WARPED_FENCE);
                if (post) {
                    set(x, y + 1, z, Blocks.LANTERN);
                }
            }
        });
        // Guarda-corpo e cobertura da escada.
        for (int z = -3; z <= 4; z++) {
            if (z > -3) {
                set(-10, y, z, Blocks.WARPED_FENCE);
            }
            for (int x = -13; x <= -9; x++) {
                set(x, y + 3, z, x == -13 || x == -9 || z == -3 || z == 4
                        ? Blocks.DARK_PRISMARINE_SLAB : Blocks.DARK_PRISMARINE);
            }
        }
        fill(-12, y, 4, -11, y, 4, Blocks.WARPED_FENCE);
        for (int z : new int[] {-3, 4}) {
            fill(-13, y, z, -13, y + 2, z, Blocks.DARK_OAK_LOG);
            fill(-10, y, z, -10, y + 2, z, Blocks.DARK_OAK_LOG);
        }
        set(-11, y + 2, 1, Buildings.hangingLantern(Blocks.LANTERN));
        // Bancos virados para a vista e vasos.
        for (int o : new int[] {-3, -2, 2, 3}) {
            chair(o, y, 9, Direction.NORTH);
            chair(o, y, -9, Direction.SOUTH);
            chair(9, y, o, Direction.WEST);
        }
        for (int[] p : new int[][] {{7, 7}, {-7, 7}, {7, -7}, {-7, -7}}) {
            plant(p[0], y, p[1]);
        }
        npc(5, y, 9, NpcLook.GUARD_A, 5);
    }

    // ---------------------------------------------------------------- subsolo

    private void cellar() {
        int y = CELLAR + 1;
        eachCell(16, (x, z, ring) -> {
            set(x, CELLAR, z, ring == 16 ? Blocks.DEEPSLATE_BRICKS
                    : (x + z) % 2 == 0 ? Blocks.POLISHED_ANDESITE : Blocks.SMOOTH_STONE);
            for (int h = y; h < 0; h++) {
                set(x, h, z, ring < 16 ? Blocks.AIR : h == y || h == -1 ? Blocks.DEEPSLATE_BRICKS : Blocks.STONE_BRICKS);
            }
            boolean lamp = Math.floorMod(x, 3) == 0 && Math.floorMod(z, 3) == 0 && ring < 15;
            set(x, 0, z, lamp ? Blocks.OCHRE_FROGLIGHT : Blocks.DARK_OAK_PLANKS);
            // Paredes entre a base da guarda e as duas alas.
            if (Math.abs(x) == 8 && ring < 16) {
                boolean door = Math.abs(z) <= 1;
                for (int h = y; h < 0; h++) {
                    if (!door || h > y + 2) {
                        set(x, h, z, z % 4 == 0 ? Blocks.POLISHED_BASALT
                                : h == y || h == -1 ? Blocks.DEEPSLATE_BRICKS : Blocks.STONE_BRICKS);
                    }
                }
            }
        });
        // Escada: desce de leste para oeste atrás da escadaria do salão.
        for (int i = 0; i < 9; i++) {
            int x = 4 - i;
            int top = GROUND - i;
            for (int z = -15; z <= -14; z++) {
                for (int h = top + 1; h <= GROUND; h++) {
                    air(x, h, z);
                }
                set(x, top, z, Buildings.stairs(Blocks.DEEPSLATE_BRICK_STAIRS, Direction.EAST));
                fill(x, CELLAR, z, x, top - 1, z, Blocks.DEEPSLATE_BRICKS);
            }
        }
        // Base da guarda de elite: roda de treino, mapa e bancada.
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                double r = Math.hypot(x, z);
                if (r <= 5.3) {
                    set(x, CELLAR, z, r > 4.3 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.SMOOTH_SANDSTONE);
                }
            }
        }
        for (int side = -1; side <= 1; side += 2) {
            for (int z : new int[] {-7, 7}) {
                fill(6 * side, y, z, 6 * side, -1, z, Blocks.POLISHED_BASALT);
                set(5 * side, -1, z, Buildings.hangingLantern(Blocks.LANTERN));
            }
            set(5 * side, y, -9, Blocks.HAY_BLOCK);
            set(5 * side, y + 1, -9, Blocks.TARGET);
            banner(6 * side, y + 3, 8, Direction.SOUTH);
        }
        fill(-2, y, 11, 2, y, 12, Blocks.DARK_OAK_PLANKS);
        for (int x = -2; x <= 2; x++) {
            set(x, y + 1, 11, x == 0 ? Blocks.LANTERN : Blocks.GREEN_CARPET);
            set(x, y + 1, 12, x % 2 == 0 ? Blocks.GREEN_CARPET : Blocks.LIME_CARPET);
            chair(x, y, 10, Direction.NORTH);
            chair(x, y, 13, Direction.SOUTH);
        }
        sign(0, y + 2, 14, Direction.NORTH, "", SIGN + "guarda", "", "");
        npc(2, y, 0, NpcLook.ELITE_GUARD, 5);
        npc(-2, y, 9, NpcLook.ELITE_GUARD, 4);
        // Arquivo secreto, a oeste, atrás de grades.
        for (int h = y; h <= y + 2; h++) {
            set(-8, h, -1, Blocks.IRON_BARS);
            set(-8, h, 1, Blocks.IRON_BARS);
        }
        sign(-7, y + 3, 0, Direction.EAST, "", SIGN + "arquivo_secreto", "", "");
        for (int z : new int[] {-6, -4, -2, 2, 4, 6}) {
            for (int x = -14; x <= -11; x++) {
                shelf(x, y, z, 4);
            }
        }
        set(-14, y, 0, Blocks.LECTERN.defaultBlockState()
                .setValue(net.minecraft.world.level.block.LecternBlock.FACING, Direction.EAST));
        set(-15, y, 0, Blocks.ENDER_CHEST.defaultBlockState()
                .setValue(net.minecraft.world.level.block.EnderChestBlock.FACING, Direction.EAST));
        for (int i = 0; i < 3; i++) {
            shelf(-12 + i, y, 8 + i, 3);
            shelf(-12 + i, y, -8 - i, 3);
        }
        npc(-10, y, 0, NpcLook.ARCHIVIST, 2);
        // Dormitório e arsenal, a leste.
        sign(7, y + 3, 0, Direction.WEST, "", SIGN + "alojamento", "", "");
        BlockState bed = Blocks.CYAN_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.EAST);
        for (int z : new int[] {-5, -3, 3, 5}) {
            set(15, y, z, bed.setValue(BedBlock.PART, BedPart.HEAD));
            set(14, y, z, bed.setValue(BedBlock.PART, BedPart.FOOT));
            set(15, y, z + (z < 0 ? -1 : 1), Blocks.BARREL);
        }
        for (int z = -6; z <= 6; z++) {
            for (int x = 10; x <= 12; x++) {
                set(x, y, z, x == 11 ? Blocks.CYAN_CARPET : Blocks.YELLOW_CARPET);
            }
        }
        set(15, y, 0, Blocks.SMITHING_TABLE);
        set(15, y, 1, Blocks.GRINDSTONE);
        set(15, y, -1, Blocks.FLETCHING_TABLE);
        for (int i = 0; i < 3; i++) {
            set(12 - i, y, 8 + i, Blocks.CHEST);
            set(12 - i, y, -8 - i, Blocks.TARGET);
        }
    }

    // ---------------------------------------------------------------- jardim

    private void garden() {
        RandomSource random = RandomSource.create(BODY);
        for (int side = -1; side <= 1; side += 2) {
            for (int z = 21; z <= 27; z++) {
                set(8 * side + side, 1, z, Buildings.leaves(z % 3 == 0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES));
            }
            tree(16 * side, 24, random);
            tree(18 * side, -19, random);
            for (int x = 12; x <= 19; x += 7) {
                Buildings.lamp(f.canvas, f.worldX(x * side + CENTER_X, 27 + CENTER_Z), f.worldZ(x * side + CENTER_X, 27 + CENTER_Z),
                        Blocks.DARK_OAK_FENCE, Blocks.OCHRE_FROGLIGHT);
            }
        }
        npc(4, 1, 28, NpcLook.GUARD_A, 2);
        npc(-4, 1, 28, NpcLook.GUARD_B, 2);
    }

    private void tree(int x, int z, RandomSource random) {
        Buildings.tree(f.canvas, f.worldX(x + CENTER_X, z + CENTER_Z), f.worldZ(x + CENTER_X, z + CENTER_Z),
                Blocks.CHERRY_LOG, Blocks.CHERRY_LEAVES, 6, 3, random);
    }
}

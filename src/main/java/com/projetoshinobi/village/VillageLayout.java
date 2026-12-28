package com.projetoshinobi.village;

import com.projetoshinobi.npc.NpcLook;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;

/** A planta da vila: onde fica cada rua, rio, bairro e marco. x cresce para leste, z para o sul. */
public final class VillageLayout {
    /** Raio octogonal da face externa da muralha. */
    public static final int WALL = 168;
    /** Onde o jogador nasce: na avenida, logo depois do portão sul, olhando para a torre. */
    /** Linha da avenida leste-oeste, onde ficam os portões laterais. */
    public static final int GATE_Z = 200;
    public static final int SPAWN_X = 176;
    public static final int SPAWN_Z = 322;
    /** Posto do guarda do portão principal, do lado de dentro. */
    static final int GATE_POST_X = 172;
    static final int GATE_POST_Z = 334;
    /** Distância que os moradores de rua se afastam do ponto de partida. */
    static final int WALKER_RADIUS = 24;
    /** Terreno da sede administrativa, de frente para a avenida leste. */
    static final VillageCanvas.Area HEADQUARTERS = new VillageCanvas.Area(250, 145, 292, 195);
    /** Retângulo das termas (x0, z0, x1, z1), onde a água cura. */
    public static final int[] SPRINGS = {226, 54, 275, 97};

    private static final int LAKE_X = 176;
    private static final int LAKE_Z = 112;
    private static final int LAKE_R = 42;
    private static final int ISLAND_R = 29;
    private static final int PLAZA_X = 176;
    private static final int PLAZA_Z = 200;

    private static final int[][] RIVER_IN = {{150, 8}, {152, 50}, {164, 80}};
    private static final int[][] RIVER_OUT = {{206, 142}, {226, 166}, {243, 200}, {247, 260}, {258, 344}};

    /** x0, z0, x1, z1, largura. */
    private static final int[][] ROADS = {
            {176, 222, 176, 344, 9},
            {8, 200, 156, 200, 7},
            {196, 200, 344, 200, 7},
            {176, 156, 176, 184, 7},
            {104, 252, 236, 252, 5},
            {112, 284, 236, 284, 5},
            {124, 314, 232, 314, 5},
            {104, 200, 104, 252, 5},
            {112, 252, 112, 284, 5},
            {228, 200, 228, 284, 5},
            {126, 94, 126, 200, 5},
            {110, 94, 126, 94, 5},
            {110, 50, 110, 94, 5},
            {110, 60, 221, 60, 5},
            {221, 60, 221, 104, 3},
            {221, 104, 296, 104, 5},
            {296, 104, 296, 200, 5},
            {290, 200, 290, 260, 5},
            {64, 200, 64, 262, 5},
            {64, 262, 92, 262, 5},
    };

    private final VillageCanvas c = new VillageCanvas();
    private final RandomSource random;

    private VillageLayout(long seed, boolean headquarters) {
        this.random = RandomSource.create(seed);
        c.headquarters = headquarters ? HEADQUARTERS : null;
    }

    public static VillageCanvas draw(long seed) {
        return draw(seed, true, true);
    }

    /** Só as construções e o mato baixo, para levar a sede a uma vila que já tem as árvores dela. */
    static VillageCanvas drawWithoutTrees(long seed) {
        VillageLayout layout = new VillageLayout(seed, true);
        layout.structures(true);
        layout.flowers();
        return layout.c;
    }

    /** Sem a sede e sem o portal da aurora, o desenho sai igual ao das versões que ainda não tinham essas peças. */
    static VillageCanvas draw(long seed, boolean headquarters, boolean dawnGate) {
        VillageLayout layout = new VillageLayout(seed, headquarters);
        layout.structures(dawnGate);
        layout.trees();
        layout.flowers();
        layout.walkers();
        return layout.c;
    }

    private void structures(boolean dawnGate) {
        water();
        roads();
        wall();
        landmarks();
        houses();
        if (c.headquarters != null) {
            Headquarters.build(lot(HEADQUARTERS.x0(), HEADQUARTERS.z0(), 43, 51, Direction.SOUTH));
        }
        lamps();
        if (dawnGate) {
            dawnGate();
        }
    }

    // ---------------------------------------------------------------- água e ruas

    private static double distanceToPath(int[][] path, double x, double z) {
        double best = Double.MAX_VALUE;
        for (int i = 0; i + 1 < path.length; i++) {
            double ax = path[i][0];
            double az = path[i][1];
            double bx = path[i + 1][0] - ax;
            double bz = path[i + 1][1] - az;
            double t = Math.clamp(((x - ax) * bx + (z - az) * bz) / (bx * bx + bz * bz), 0, 1);
            best = Math.min(best, Math.hypot(x - ax - t * bx, z - az - t * bz));
        }
        return best;
    }

    /** Menor que zero dentro da água; perto de zero na margem. */
    private static double shore(int x, int z) {
        double wobble = Math.sin(x * 0.21) * 0.8 + Math.sin(z * 0.17) * 0.8;
        double lake = Math.hypot(x - LAKE_X, z - LAKE_Z);
        double lakeEdge = Math.max(lake - LAKE_R, ISLAND_R - lake);
        double river = Math.min(distanceToPath(RIVER_IN, x, z), distanceToPath(RIVER_OUT, x, z)) - 5;
        if (lake < ISLAND_R) {
            river = 99;
        }
        return Math.min(lakeEdge, river + wobble * 0.6);
    }

    private void water() {
        for (int z = 0; z < VillageCanvas.SIZE; z++) {
            for (int x = 0; x < VillageCanvas.SIZE; x++) {
                if (VillageCanvas.octagon(x, z) > WALL) {
                    continue;
                }
                double s = shore(x, z);
                if (s <= 0) {
                    int depth = s < -3 ? 3 : s < -1.2 ? 2 : 1;
                    for (int y = 0; y > -depth; y--) {
                        c.set(x, y, z, Blocks.WATER);
                    }
                    c.set(x, -depth, z, (x + z) % 7 == 0 ? Blocks.CLAY : (x * 3 + z) % 5 == 0 ? Blocks.GRAVEL : Blocks.SAND);
                    if (depth == 1 && random.nextInt(14) == 0) {
                        c.set(x, 1, z, Blocks.LILY_PAD);
                    }
                    c.reserve(x, z, x, z);
                } else if (s <= 1.4) {
                    c.set(x, 0, z, random.nextInt(4) == 0 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS);
                    c.reserve(x, z, x, z);
                }
            }
        }
    }

    private static boolean isWater(VillageCanvas c, int x, int z) {
        BlockState state = c.get(x, 0, z);
        return state != null && state.is(Blocks.WATER);
    }

    private void roads() {
        for (int[] r : ROADS) {
            int half = r[4] / 2;
            for (int z = Math.min(r[1], r[3]) - half; z <= Math.max(r[1], r[3]) + half; z++) {
                for (int x = Math.min(r[0], r[2]) - half; x <= Math.max(r[0], r[2]) + half; x++) {
                    boolean vertical = r[0] == r[2];
                    int across = vertical ? Math.abs(x - r[0]) : Math.abs(z - r[1]);
                    pave(x, z, r[4] >= 7, across == half);
                }
            }
        }
        for (int dx = -24; dx <= 24; dx++) {
            for (int dz = -24; dz <= 24; dz++) {
                double r = Math.hypot(dx, dz);
                if (r <= 24.3) {
                    Block block = r > 23 ? Blocks.STONE_BRICKS
                            : (int) r % 5 == 0 ? Blocks.WAXED_OXIDIZED_CUT_COPPER
                            : (dx + dz) % 2 == 0 ? Blocks.POLISHED_ANDESITE : Blocks.POLISHED_DIORITE;
                    c.set(PLAZA_X + dx, 0, PLAZA_Z + dz, block);
                    c.markRoad(PLAZA_X + dx, PLAZA_Z + dz);
                }
            }
        }
        Buildings.bridge(c, true, 234, 252, 200, 3);
        Buildings.bridge(c, true, 145, 161, 60, 2);
        Buildings.bridge(c, false, 139, 156, 176, 3);
        // Caminho da ponte até o castelo.
        for (int z = 124; z <= 139; z++) {
            for (int x = 173; x <= 179; x++) {
                c.set(x, 0, z, Blocks.POLISHED_ANDESITE);
                c.markRoad(x, z);
            }
        }
    }

    private void path(int x0, int z0, int x1, int z1) {
        for (int z = z0; z <= z1; z++) {
            for (int x = x0; x <= x1; x++) {
                pave(x, z, false, x == x0 || x == x1);
            }
        }
    }

    static Block avenue(int x, int z, boolean edge) {
        int roll = Math.floorMod(x * 7919 ^ z * 6841, 10);
        return edge ? Blocks.STONE_BRICKS : roll < 6 ? Blocks.POLISHED_ANDESITE : roll < 9 ? Blocks.ANDESITE : Blocks.STONE;
    }

    private void pave(int x, int z, boolean avenue, boolean edge) {
        if (isWater(c, x, z)) {
            return;
        }
        int roll = Math.floorMod(x * 7919 ^ z * 6841, 10);
        Block block;
        if (avenue) {
            block = avenue(x, z, edge);
        } else {
            block = edge ? Blocks.PACKED_MUD : roll < 9 ? Blocks.DIRT_PATH : Blocks.PACKED_MUD;
        }
        c.set(x, 0, z, block);
        c.markRoad(x, z);
    }

    // ---------------------------------------------------------------- muralha

    private void wall() {
        for (int z = 0; z < VillageCanvas.SIZE; z++) {
            for (int x = 0; x < VillageCanvas.SIZE; x++) {
                double d = VillageCanvas.octagon(x, z);
                if (d > WALL || d < WALL - 9) {
                    continue;
                }
                c.reserve(x, z, x, z);
                if (d < WALL - 4) {
                    continue;
                }
                boolean outer = d > WALL - 1.05;
                boolean inner = d < WALL - 2.95;
                boolean water = isWater(c, x, z);
                boolean rib = (x + z * 3) % 8 == 0;
                for (int y = -1; y <= 8; y++) {
                    if (water && y <= 2) {
                        if (y >= 0 && outer) {
                            c.set(x, y, z, Blocks.IRON_BARS.defaultBlockState()
                                    .setValue(IronBarsBlock.WATERLOGGED, y == 0));
                        }
                        continue;
                    }
                    Block block = y <= 2 ? (random.nextInt(5) == 0 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS)
                            : y == 8 ? Blocks.POLISHED_ANDESITE
                            : y == 7 || rib && (outer || inner) ? Blocks.DARK_OAK_WOOD : Blocks.WHITE_TERRACOTTA;
                    c.set(x, y, z, block);
                }
                if (outer) {
                    c.set(x, 9, z, Blocks.WHITE_TERRACOTTA);
                    c.set(x, 10, z, rib ? Blocks.LANTERN : Blocks.DARK_PRISMARINE_SLAB);
                } else if (inner) {
                    c.set(x, 9, z, Blocks.DARK_OAK_FENCE);
                }
            }
        }
    }

    // ---------------------------------------------------------------- marcos

    private Frame lot(int x, int z, int w, int d, Direction front) {
        return new Frame(c, x, 0, z, w, d, front);
    }

    private void landmarks() {
        Landmarks.gate(lot(162, 336, 29, 9, Direction.SOUTH), Names.VILLAGE, NpcLook.IZUMO, Names.IZUMO);
        Landmarks.gate(lot(336, 186, 29, 9, Direction.EAST), Names.VILLAGE, NpcLook.GUARD_B, null);
        Landmarks.gate(lot(8, 186, 29, 9, Direction.WEST), Names.VILLAGE, NpcLook.GUARD_B, null);
        repaveGates();
        path(75, 189, 79, 197);
        path(207, 239, 211, 249);
        path(249, 97, 253, 102);
        path(188, 55, 192, 58);
        for (int[] p : new int[][] {{102, 14}, {241, 14}, {102, 329}, {239, 329}, {14, 102}, {14, 241}, {329, 102}, {329, 241}}) {
            Landmarks.watchtower(lot(p[0], p[1], 9, 9, p[1] < VillageCanvas.CENTER ? Direction.SOUTH : Direction.NORTH));
        }

        Landmarks.lanternTower(c, PLAZA_X, PLAZA_Z);
        Landmarks.mansion(lot(162, 95, 29, 27, Direction.SOUTH));
        Landmarks.ramenShop(lot(155, 229, 15, 11, Direction.EAST), random);
        Landmarks.academy(lot(116, 206, 27, 15, Direction.NORTH));
        Landmarks.hospital(lot(198, 226, 23, 13, Direction.SOUTH));
        Landmarks.inn(lot(186, 236, 9, 11, Direction.SOUTH), random);
        Landmarks.shrine(lot(176, 20, 29, 36, Direction.SOUTH));
        Landmarks.hotSprings(lot(SPRINGS[0], SPRINGS[1], 50, 44, Direction.SOUTH));
        Landmarks.trainingGround(lot(36, 106, 82, 84, Direction.SOUTH));

        Landmarks.clanHall(lot(84, 48, 32, 22, Direction.EAST), Style.BAMBOO, Emblem.BAMBOO,
                Names.CLAN_BAMBOO, NpcLook.BAMBOO_A, NpcLook.BAMBOO_B);
        Landmarks.clanHall(lot(301, 118, 35, 22, Direction.WEST), Style.HERON, Emblem.HERON,
                Names.CLAN_HERON, NpcLook.HERON_A, NpcLook.HERON_B);
        Landmarks.clanHall(lot(295, 208, 35, 22, Direction.WEST), Style.FORGE, Emblem.FORGE,
                Names.CLAN_FORGE, NpcLook.FORGE_A, NpcLook.FORGE_B);
        Landmarks.clanHall(lot(38, 212, 35, 22, Direction.EAST), Style.DAWN, Emblem.DAWN,
                Names.CLAN_DAWN, NpcLook.DAWN_A, NpcLook.DAWN_B);
        Landmarks.forge(lot(272, 208, 13, 11, Direction.EAST));

        // Jardim com espelho d'água no distrito da garça.
        for (int x = 268; x <= 288; x++) {
            for (int z = 118; z <= 136; z++) {
                double e = Math.pow((x - 278) / 9.0, 2) + Math.pow((z - 127) / 7.5, 2);
                if (e <= 1) {
                    c.set(x, 0, z, Blocks.WATER);
                    c.set(x, -1, z, Blocks.CLAY);
                    if (e < 0.8 && random.nextInt(7) == 0) {
                        c.set(x, 1, z, Blocks.LILY_PAD);
                    }
                } else if (e <= 1.35) {
                    c.set(x, 0, z, Blocks.SAND);
                }
            }
        }
        c.reserve(267, 117, 289, 137);

        Landmarks.ricePaddy(lot(72, 268, 33, 27, Direction.SOUTH));
        Landmarks.memorial(lot(268, 270, 17, 22, Direction.NORTH));

        Block[] awnings = {Blocks.CYAN_WOOL, Blocks.ORANGE_WOOL, Blocks.PURPLE_WOOL, Blocks.LIME_WOOL};
        Block[] goods = {Blocks.MELON, Blocks.PUMPKIN, Blocks.HAY_BLOCK, Blocks.BOOKSHELF};
        for (int i = 0; i < 4; i++) {
            NpcLook seller = i % 2 == 0 ? NpcLook.MERCHANT : NpcLook.CIVILIAN_B;
            Landmarks.stall(lot(114 + i * 8, 244, 6, 4, Direction.SOUTH), awnings[i], goods[i], seller);
            Landmarks.stall(lot(114 + i * 8, 257, 6, 4, Direction.NORTH), awnings[3 - i], goods[3 - i], seller);
        }
        // Portal do mercado, por cima da rua.
        Frame arch = lot(110, 249, 7, 1, Direction.WEST);
        for (int x = 0; x < 7; x++) {
            if (x == 0 || x == 6) {
                arch.fill(x, 1, 0, x, 4, 0, Blocks.SPRUCE_LOG);
            }
            arch.beam(x, 5, 0, Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X);
            arch.set(x, 6, 0, Blocks.DEEPSLATE_TILE_SLAB);
        }
        arch.wallSign(3, 5, 1, "", Names.MARKET, "", "");
        arch.wallSign(3, 5, -1, Direction.NORTH, "", Names.MARKET, "", "");
    }

    /** As torres dos portões limpam o chão; aqui a rua volta a passar por baixo delas. */
    private void repaveGates() {
        for (int i = 0; i < 18; i++) {
            for (int o = -4; o <= 4; o++) {
                int half = 3;
                pave(176 + o, 334 + i, true, Math.abs(o) == 4);
                if (Math.abs(o) <= half) {
                    pave(334 + i, 200 + o, true, Math.abs(o) == half);
                    pave(i, 200 + o, true, Math.abs(o) == half);
                }
            }
        }
    }

    // ---------------------------------------------------------------- casas

    private static Style styleAt(int x, int z) {
        if (x > 250 && z < 194) {
            return Style.HERON;
        }
        if (x > 250) {
            return Style.FORGE;
        }
        if (x < 100 && z > 194) {
            return Style.DAWN;
        }
        if (z < 100 && x < 146) {
            return Style.BAMBOO;
        }
        return Math.floorMod(x / 9 + z / 11, 3) == 0 ? Style.MARKET : Style.LANTERN;
    }

    private static NpcLook residentAt(int x, int z, RandomSource random) {
        Style style = styleAt(x, z);
        boolean first = random.nextBoolean();
        if (style == Style.HERON) {
            return first ? NpcLook.HERON_A : NpcLook.HERON_B;
        }
        if (style == Style.FORGE) {
            return first ? NpcLook.FORGE_A : NpcLook.FORGE_B;
        }
        if (style == Style.DAWN) {
            return first ? NpcLook.DAWN_A : NpcLook.DAWN_B;
        }
        if (style == Style.BAMBOO) {
            return first ? NpcLook.BAMBOO_A : NpcLook.BAMBOO_B;
        }
        return switch (random.nextInt(5)) {
            case 0 -> NpcLook.CIVILIAN_A;
            case 1 -> NpcLook.CIVILIAN_B;
            case 2 -> NpcLook.CIVILIAN_C;
            case 3 -> NpcLook.CHILD_A;
            default -> NpcLook.CHILD_B;
        };
    }

    /** Percorre os dois lados de cada rua e ergue casas onde houver terreno livre. */
    private void houses() {
        int count = 0;
        // Recebe as casas do terreno da sede: o sorteio continua igual, e as outras casas não mudam de lugar.
        VillageCanvas discarded = null;
        for (int[] r : ROADS) {
            boolean vertical = r[0] == r[2];
            int from = vertical ? Math.min(r[1], r[3]) : Math.min(r[0], r[2]);
            int to = vertical ? Math.max(r[1], r[3]) : Math.max(r[0], r[2]);
            int half = r[4] / 2;
            for (int side = -1; side <= 1; side += 2) {
                int along = from;
                while (along < to) {
                    int w = 7 + 2 * random.nextInt(3);
                    int d = 7 + 2 * random.nextInt(2);
                    int near = (vertical ? r[0] : r[1]) + side * (half + 3);
                    int depthStart = side > 0 ? near : near - d + 1;
                    int x = vertical ? depthStart : along;
                    int z = vertical ? along : depthStart;
                    int sizeX = vertical ? d : w;
                    int sizeZ = vertical ? w : d;
                    if (!c.isFree(x - 1, z - 1, x + sizeX, z + sizeZ)) {
                        along++;
                        continue;
                    }
                    Direction front = vertical ? (side > 0 ? Direction.WEST : Direction.EAST)
                            : (side > 0 ? Direction.NORTH : Direction.SOUTH);
                    Frame f = lot(x, z, w, d, front);
                    // O lote conta o beiral, o degrau da entrada e o caminho até a rua.
                    VillageCanvas.Area area = new VillageCanvas.Area(x, z, x + sizeX - 1, z + sizeZ - 1).grow(1)
                            .union(new VillageCanvas.Area(x + front.getStepX() * 2, z + front.getStepZ() * 2,
                                    x + sizeX - 1 + front.getStepX() * 2, z + sizeZ - 1 + front.getStepZ() * 2));
                    if (c.headquarters != null && area.touches(HEADQUARTERS)) {
                        f.reserve(1);
                        c.headquarters = c.headquarters.union(area);
                        if (discarded == null) {
                            discarded = new VillageCanvas();
                        }
                        f = new Frame(discarded, x, 0, z, w, d, front);
                    }
                    int floors = random.nextInt(5) < 3 ? 2 : 1;
                    Buildings.house(f, floors, styleAt(x, z), random);
                    if (styleAt(x, z) == Style.DAWN) {
                        ClanSymbol.house(f);
                    }
                    for (int step = d + 1; step <= d + 2; step++) {
                        f.set(w / 2, 0, step, Blocks.STONE_BRICKS);
                    }
                    if (count++ % 3 == 0) {
                        f.npc(w / 2, 1, d + 2, residentAt(x, z, random), 14);
                    }
                    along += w + 3;
                }
            }
        }
    }

    // ---------------------------------------------------------------- detalhes

    private void lamps() {
        for (int[] r : ROADS) {
            boolean vertical = r[0] == r[2];
            int from = vertical ? Math.min(r[1], r[3]) : Math.min(r[0], r[2]);
            int to = vertical ? Math.max(r[1], r[3]) : Math.max(r[0], r[2]);
            int offset = r[4] / 2 + 1;
            for (int along = from + 5; along < to; along += 9) {
                int side = (along - from) / 9 % 2 == 0 ? offset : -offset;
                int x = vertical ? r[0] + side : along;
                int z = vertical ? along : r[1] + side;
                if (c.isFree(x, z) && c.get(x, 1, z) == null) {
                    Buildings.lamp(c, x, z, Blocks.DARK_OAK_FENCE, Blocks.OCHRE_FROGLIGHT);
                }
            }
        }
        for (int i = 0; i < 12; i++) {
            double angle = Math.PI * (i + 0.5) / 6;
            int x = PLAZA_X + (int) Math.round(Math.cos(angle) * 20);
            int z = PLAZA_Z + (int) Math.round(Math.sin(angle) * 20);
            Buildings.lamp(c, x, z, Blocks.DARK_OAK_FENCE, Blocks.OCHRE_FROGLIGHT);
        }
        // Bancos da praça.
        for (int i = -1; i <= 1; i += 2) {
            for (int o = -8; o <= 8; o += 16) {
                c.set(PLAZA_X + o, 1, PLAZA_Z + i * 15, Buildings.stairs(Blocks.SPRUCE_STAIRS, i > 0 ? Direction.SOUTH : Direction.NORTH));
                c.set(PLAZA_X + o + 1, 1, PLAZA_Z + i * 15, Buildings.stairs(Blocks.SPRUCE_STAIRS, i > 0 ? Direction.SOUTH : Direction.NORTH));
            }
        }
    }

    /** Depois dos postes de luz, para a posição das casas continuar igual à das vilas antigas. */
    private void dawnGate() {
        Frame gate = lot(60, 204, 9, 1, Direction.NORTH);
        gate.reserve(0);
        ClanSymbol.gate(gate, Style.DAWN);
    }

    private void trees() {
        for (int attempt = 0; attempt < 5200; attempt++) {
            int x = random.nextInt(VillageCanvas.SIZE);
            int z = random.nextInt(VillageCanvas.SIZE);
            if (VillageCanvas.octagon(x, z) > WALL - 12 || !c.isFree(x - 2, z - 2, x + 2, z + 2)
                    || c.get(x, 1, z) != null) {
                continue;
            }
            Style style = styleAt(x, z);
            if (style == Style.BAMBOO && random.nextInt(4) != 0) {
                bambooClump(x, z);
            } else if (style == Style.DAWN || random.nextInt(3) == 0) {
                Buildings.tree(c, x, z, Blocks.CHERRY_LOG, Blocks.CHERRY_LEAVES, 6 + random.nextInt(2), 4, random);
            } else if (style == Style.HERON) {
                Buildings.tree(c, x, z, Blocks.BIRCH_LOG, Blocks.BIRCH_LEAVES, 6 + random.nextInt(3), 3, random);
            } else if (style == Style.FORGE) {
                Buildings.tree(c, x, z, Blocks.SPRUCE_LOG, Blocks.SPRUCE_LEAVES, 7 + random.nextInt(3), 3, random);
            } else {
                Buildings.tree(c, x, z, Blocks.OAK_LOG, random.nextInt(4) == 0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES,
                        6 + random.nextInt(3), 4, random);
            }
        }
    }

    private void flowers() {
        Block[] flowers = {Blocks.SHORT_GRASS, Blocks.SHORT_GRASS, Blocks.SHORT_GRASS, Blocks.FERN, Blocks.POPPY,
                Blocks.AZURE_BLUET, Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.PINK_TULIP, Blocks.AZALEA};
        for (int z = 0; z < VillageCanvas.SIZE; z++) {
            for (int x = 0; x < VillageCanvas.SIZE; x++) {
                if (VillageCanvas.octagon(x, z) < WALL - 4 && c.get(x, 0, z) == null && c.get(x, 1, z) == null
                        && random.nextInt(6) == 0) {
                    c.set(x, 1, z, flowers[random.nextInt(flowers.length)]);
                }
            }
        }
    }

    private void bambooClump(int x, int z) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (random.nextInt(3) == 0 && c.get(x + dx, 1, z + dz) == null) {
                    int height = 6 + random.nextInt(6);
                    for (int y = 1; y <= height; y++) {
                        var leaves = y < height - 3 ? net.minecraft.world.level.block.state.properties.BambooLeaves.NONE
                                : y < height - 1 ? net.minecraft.world.level.block.state.properties.BambooLeaves.SMALL
                                : net.minecraft.world.level.block.state.properties.BambooLeaves.LARGE;
                        c.set(x + dx, y, z + dz, Blocks.BAMBOO.defaultBlockState()
                                .setValue(net.minecraft.world.level.block.BambooStalkBlock.LEAVES, leaves)
                                .setValue(net.minecraft.world.level.block.BambooStalkBlock.STAGE, 1));
                    }
                }
            }
        }
        c.reserve(x - 2, z - 2, x + 2, z + 2);
    }

    /** Gente circulando pelas ruas, além de quem já tem posto fixo. */
    private void walkers() {
        int placed = 0;
        int ninjas = 0;
        for (int attempt = 0; attempt < 2000 && placed < 34; attempt++) {
            int x = 20 + random.nextInt(VillageCanvas.SIZE - 40);
            int z = 20 + random.nextInt(VillageCanvas.SIZE - 40);
            if (!c.isRoad(x, z) || c.get(x, 1, z) != null || c.get(x, 2, z) != null
                    || VillageCanvas.octagon(x, z) > WALL - 14) {
                continue;
            }
            NpcLook look = placed % 5 == 0 ? NpcLook.GUARD_A : placed % 5 == 1 ? NpcLook.GUARD_B : residentAt(x, z, random);
            // Os primeiros guardas de rua dão lugar aos ninjas com nome próprio.
            String name = null;
            if (look.isGuard() && ninjas < NpcLook.NINJAS.size()) {
                look = NpcLook.NINJAS.get(ninjas++);
                name = Names.ninja(look);
            }
            c.npcs.add(new VillageCanvas.NpcSpot(x, 1, z, look, WALKER_RADIUS, name));
            placed++;
        }
    }
}

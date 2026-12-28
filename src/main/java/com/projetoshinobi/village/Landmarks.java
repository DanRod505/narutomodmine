package com.projetoshinobi.village;

import com.projetoshinobi.npc.NpcLook;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import org.jspecify.annotations.Nullable;

/** Os pontos importantes da vila. Todos são desenhados com a fachada para o sul local. */
public final class Landmarks {
    private static final int FLOOR = Buildings.FLOOR_HEIGHT;

    private Landmarks() {}

    /** Torre-lanterna de 42 blocos no meio da praça: o símbolo da vila. */
    public static void lanternTower(VillageCanvas c, int cx, int cz) {
        disc(c, cx, 0, cz, 9.4, Blocks.POLISHED_DEEPSLATE);
        disc(c, cx, 1, cz, 7.4, Blocks.DEEPSLATE_BRICKS);
        disc(c, cx, 2, cz, 5.4, Blocks.DEEPSLATE_BRICKS);
        for (int y = 3; y <= 22; y++) {
            double r = 3.6 - (y - 3) * 0.05;
            Block block = y % 5 == 0 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.DARK_OAK_PLANKS;
            ring(c, cx, y, cz, r, block);
        }
        for (int[] side : new int[][] {{0, 1}, {0, -1}, {1, 0}, {-1, 0}}) {
            for (int y = 7; y <= 20; y += 5) {
                c.set(cx + side[0] * 3, y, cz + side[1] * 3, Blocks.OCHRE_FROGLIGHT);
            }
        }
        disc(c, cx, 23, cz, 6.4, Blocks.DARK_PRISMARINE);
        disc(c, cx, 24, cz, 4.6, Blocks.DARK_OAK_PLANKS);
        // Bojo da lanterna: papel claro com costelas de madeira.
        for (int y = 25; y <= 36; y++) {
            double t = (y - 30.5) / 6.5;
            double r = 7.2 * Math.sqrt(1 - t * t * 0.75);
            disc(c, cx, y, cz, r - 1.2, Blocks.OCHRE_FROGLIGHT);
            ring(c, cx, y, cz, r, y % 3 == 0 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.ORANGE_STAINED_GLASS);
        }
        disc(c, cx, 37, cz, 7.4, Blocks.DARK_PRISMARINE);
        disc(c, cx, 38, cz, 5.4, Blocks.DARK_PRISMARINE);
        disc(c, cx, 39, cz, 3.4, Blocks.DARK_PRISMARINE);
        disc(c, cx, 40, cz, 1.5, Blocks.GOLD_BLOCK);
        c.set(cx, 41, cz, Blocks.GOLD_BLOCK);
        c.set(cx, 42, cz, Blocks.LIGHTNING_ROD);
        Frame sign = new Frame(c, cx - 7, 0, cz - 7, 15, 15, Direction.SOUTH);
        sign.fill(6, 1, 13, 8, 3, 13, Blocks.DEEPSLATE_BRICKS);
        sign.wallSign(7, 2, 14, "", Names.TOWER, Names.VILLAGE, "");
        sign.reserve(4);
    }

    public static void disc(VillageCanvas c, int cx, int y, int cz, double r, Block block) {
        int n = (int) Math.ceil(r);
        for (int dx = -n; dx <= n; dx++) {
            for (int dz = -n; dz <= n; dz++) {
                if (dx * dx + dz * dz <= r * r) {
                    c.set(cx + dx, y, cz + dz, block);
                }
            }
        }
    }

    public static void ring(VillageCanvas c, int cx, int y, int cz, double r, Block block) {
        int n = (int) Math.ceil(r);
        for (int dx = -n; dx <= n; dx++) {
            for (int dz = -n; dz <= n; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist <= r && dist > r - 1.3) {
                    c.set(cx + dx, y, cz + dz, block);
                }
            }
        }
    }

    /** Castelo do líder, 27x27 na base de pedra, com três torreões empilhados e duas alas. */
    public static void mansion(Frame f) {
        Style s = Style.LANTERN;
        f.reserve(2);
        for (int i = 0; i < 5; i++) {
            f.fill(i / 2, 1 + i, i / 2, f.width - 1 - i / 2, 1 + i, f.depth - 1 - i / 2,
                    i == 4 ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICKS);
        }
        int m = f.width / 2;
        for (int i = 0; i < 5; i++) {
            for (int x = m - 3; x <= m + 3; x++) {
                f.fill(x, 1, f.depth - 1 - i + 4, x, i, f.depth - 1 - i + 4, Blocks.STONE_BRICKS);
                f.set(x, i + 1, f.depth - 1 - i + 4, Buildings.stairs(Blocks.STONE_BRICK_STAIRS, Direction.NORTH));
            }
        }
        f.fill(m - 3, 1, f.depth - 2, m + 3, 5, f.depth - 2, Blocks.STONE_BRICKS);
        // Guarda-corpo do terraço.
        for (int x = 2; x < f.width - 2; x++) {
            f.set(x, 6, 2, Blocks.STONE_BRICK_WALL);
            if (Math.abs(x - m) > 3) {
                f.set(x, 6, f.depth - 3, Blocks.STONE_BRICK_WALL);
            }
        }
        for (int z = 2; z < f.depth - 2; z++) {
            f.set(2, 6, z, Blocks.STONE_BRICK_WALL);
            f.set(f.width - 3, 6, z, Blocks.STONE_BRICK_WALL);
        }

        Frame first = f.sub(4, 5, 4, 21, 19);
        Buildings.shell(first, 2, s);
        Frame second = f.sub(7, 13, 7, 15, 13);
        Buildings.shell(second, 2, s);
        Frame third = f.sub(10, 21, 10, 9, 7);
        Buildings.shell(third, 1, s);
        // Ligação entre os torreões: escada contínua e sem telha atravessando os cômodos.
        for (Frame upper : new Frame[] {second, third}) {
            upper.set(upper.width / 2, 1, upper.depth - 1, s.window());
            upper.set(upper.width / 2, 2, upper.depth - 1, s.window());
        }
        linkFloors(first, 4, 4);
        linkFloors(second, 4, 4);
        f.set(14, 30, 13, Blocks.GOLD_BLOCK);
        f.set(14, 31, 13, Blocks.LIGHTNING_ROD);

        // Salão de missões no térreo.
        Frame hall = f.sub(5, 6, 5, 19, 17);
        hall.fill(6, 0, 6, 12, 0, 6, Blocks.SPRUCE_PLANKS);
        for (int x = 6; x <= 12; x++) {
            hall.set(x, 0, 7, Buildings.upsideStairs(Blocks.DARK_OAK_STAIRS, Direction.NORTH));
        }
        hall.fill(9, -1, 8, 9, -1, 16, Blocks.CYAN_WOOL);
        for (int x = 4; x <= 14; x += 2) {
            hall.set(x, 0, 1, Blocks.BOOKSHELF);
            hall.set(x, 1, 1, Blocks.BOOKSHELF);
        }
        hall.set(7, 1, 6, Blocks.LECTERN);
        hall.set(11, 1, 6, Blocks.CANDLE);
        hall.npc(9, 0, 5, NpcLook.CIVILIAN_B, 2);
        hall.npc(4, 0, 12, NpcLook.GUARD_A, 3);
        hall.npc(14, 0, 12, NpcLook.GUARD_B, 3);

        // Gabinete de descanso no segundo torreão; o de trabalho fica na sede administrativa.
        second.fill(5, 1, 4, 9, 1, 4, Blocks.DARK_OAK_PLANKS);
        second.set(6, 2, 4, Blocks.CANDLE);
        second.set(8, 2, 4, Blocks.POTTED_CHERRY_SAPLING);
        second.set(7, 1, 3, Buildings.stairs(Blocks.DARK_OAK_STAIRS, Direction.NORTH));
        second.fill(5, 1, 1, 9, 2, 1, Blocks.BOOKSHELF);
        second.npc(7, 1, 7, NpcLook.GUARD_A, 4);

        // Sala do conselho no segundo andar e biblioteca no quarto.
        first.fill(7, 5, 9, 13, 5, 9, Blocks.DARK_OAK_PLANKS);
        for (int x = 7; x <= 13; x += 2) {
            first.set(x, 5, 8, Buildings.stairs(Blocks.SPRUCE_STAIRS, Direction.NORTH));
            first.set(x, 5, 10, Buildings.stairs(Blocks.SPRUCE_STAIRS, Direction.SOUTH));
            first.set(x, 6, 9, Blocks.CANDLE);
        }
        first.npc(16, 5, 12, NpcLook.HERON_B, 4);
        for (int x = 6; x <= 12; x += 2) {
            second.fill(x, 5, 1, x, 6, 3, Blocks.BOOKSHELF);
        }
        second.set(9, 5, 8, Blocks.LECTERN);

        f.wallSign(m - 2, 7, f.depth - 5 + 1, "", Names.MANSION, Names.VILLAGE, "");
        for (int x : new int[] {m - 4, m + 4}) {
            f.set(x, 1, f.depth + 4, Blocks.STONE_BRICKS);
            f.set(x, 2, f.depth + 4, Blocks.CHISELED_STONE_BRICKS);
            f.set(x, 3, f.depth + 4, Blocks.OCHRE_FROGLIGHT);
            f.set(x, 4, f.depth + 4, Blocks.DARK_PRISMARINE_SLAB);
        }
        f.npc(m - 5, 1, f.depth + 3, NpcLook.GUARD_A, 1);
        f.npc(m + 5, 1, f.depth + 3, NpcLook.GUARD_B, 1);
    }

    /** Escada do segundo andar de um torreão até o piso do torreão de cima, com um pilar atrás. */
    private static void linkFloors(Frame lower, int x, int z) {
        for (int y = FLOOR + 1; y <= 2 * FLOOR; y++) {
            if (y < 2 * FLOOR) {
                lower.set(x, y, z - 1, Blocks.STRIPPED_DARK_OAK_LOG);
            }
            lower.set(x, y, z, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH));
        }
    }

    /** Casa de lámen com balcão aberto e uma tigela gigante no telhado. */
    public static void ramenShop(Frame f, RandomSource random) {
        Style s = Style.MARKET;
        Buildings.shell(f, 1, s);
        f.reserve(1);
        int w = f.width;
        int d = f.depth;
        // Laje no lugar do telhado, para sustentar a tigela.
        for (int y = 5; y < 14; y++) {
            f.clear(-1, y, -1, w, y, d);
        }
        f.fill(0, 5, 0, w - 1, 5, d - 1, s.roofFull());
        Buildings.roofRing(f, -1, 4, s);
        // Frente aberta com balcão.
        for (int x = 2; x < w - 2; x++) {
            f.clear(x, 1, d - 1, x, 3, d - 1);
            f.set(x, 1, d - 1, Blocks.SPRUCE_PLANKS);
            if (x % 4 == 0) {
                f.set(x, 3, d, Blocks.RED_WALL_BANNER.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.WallBannerBlock.FACING, Direction.SOUTH));
            }
            if (x % 4 != 0) {
                f.set(x, 1, d + 1, Buildings.stairs(Blocks.SPRUCE_STAIRS, Direction.SOUTH));
            }
        }
        f.beam(w / 2, 4, d - 1, s.log(), Direction.Axis.X);
        f.fill(1, 1, 1, w - 2, 1, 1, Blocks.SMOOTH_STONE);
        for (int x = 3; x < w - 3; x += 3) {
            f.set(x, 1, 1, Blocks.SMOKER.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.AbstractFurnaceBlock.FACING, Direction.SOUTH));
            f.set(x + 1, 1, 1, Blocks.WATER_CAULDRON.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL, 3));
        }
        f.set(1, 1, 3, Blocks.BARREL);
        f.set(1, 2, 3, Blocks.BARREL);
        f.set(1, 1, 4, Blocks.HAY_BLOCK);
        BlockState door = s.door().defaultBlockState()
                .setValue(net.minecraft.world.level.block.DoorBlock.FACING, Direction.WEST);
        f.set(w - 1, 1, d / 2, door);
        f.set(w - 1, 2, d / 2, door.setValue(net.minecraft.world.level.block.DoorBlock.HALF,
                net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
        // Tigela.
        int cx = f.worldX(w / 2, d / 2);
        int cz = f.worldZ(w / 2, d / 2);
        VillageCanvas c = f.canvas;
        disc(c, cx, 6, cz, 2.5, Blocks.BLUE_TERRACOTTA);
        disc(c, cx, 7, cz, 3.6, Blocks.WHITE_CONCRETE);
        disc(c, cx, 8, cz, 4.6, Blocks.BLUE_TERRACOTTA);
        disc(c, cx, 9, cz, 5.3, Blocks.ORANGE_TERRACOTTA);
        ring(c, cx, 9, cz, 5.4, Blocks.WHITE_CONCRETE);
        ring(c, cx, 10, cz, 5.6, Blocks.BLUE_TERRACOTTA);
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx * dx + dz * dz <= 12 && (dx + dz & 1) == 0) {
                    c.set(cx + dx, 10, cz + dz, Blocks.YELLOW_WOOL);
                }
            }
        }
        disc(c, cx - 2, 10, cz + 2, 1.2, Blocks.WHITE_WOOL);
        c.set(cx - 2, 10, cz + 2, Blocks.ORANGE_WOOL);
        c.set(cx + 2, 10, cz + 1, Blocks.GREEN_WOOL);
        c.set(cx + 3, 10, cz + 1, Blocks.GREEN_WOOL);
        c.set(cx + 2, 10, cz - 2, Blocks.PINK_TERRACOTTA);
        for (int i = 0; i < 9; i++) {
            c.set(cx + 1 + i / 2, 11 + i, cz - 1 - i / 3, Blocks.STRIPPED_SPRUCE_WOOD);
            c.set(cx - 1 + i / 2, 11 + i, cz - 1 - i / 3, Blocks.STRIPPED_SPRUCE_WOOD);
        }
        c.set(cx, 10, cz, Blocks.CAMPFIRE);
        f.wallSign(1, 2, d, "", Names.RAMEN, "", "");
        f.npc(w / 2, 1, 3, NpcLook.TEUCHI, 2, Names.TEUCHI);
        f.npc(w / 2 + 1, 1, d + 2, NpcLook.CIVILIAN_A, 6);
        f.npc(w / 2 - 3, 1, d + 2, NpcLook.CHILD_A, 8);
    }

    /** Academia: dois andares compridos, sala de aula e torre do sino. */
    public static void academy(Frame f) {
        Style s = Style.LANTERN;
        Buildings.shell(f, 2, s);
        f.reserve(2);
        int w = f.width;
        int d = f.depth;
        for (int floor = 0; floor < 2; floor++) {
            int y = 1 + floor * FLOOR;
            for (int x = 4; x < w - 3; x += 3) {
                if (Math.abs(x - w / 2) < 2 && floor == 0) {
                    continue;
                }
                for (int z = 4; z <= d - 4; z += 3) {
                    f.set(x, y, z, Buildings.upsideStairs(Blocks.OAK_STAIRS, Direction.SOUTH));
                    f.set(x, y, z + 1, Buildings.stairs(Blocks.SPRUCE_STAIRS, Direction.SOUTH));
                }
            }
            f.fill(w / 2 - 3, y + 1, 0, w / 2 + 3, y + 1, 0, Blocks.GREEN_CONCRETE);
            f.set(w / 2, y, 2, Blocks.LECTERN);
        }
        Frame bell = f.sub(w / 2 - 3, 2 * FLOOR, d / 2 - 3, 7, 7);
        bell.fill(0, 1, 0, 6, 4, 6, Blocks.WHITE_TERRACOTTA);
        for (int y = 5; y <= 8; y++) {
            for (int x : new int[] {0, 6}) {
                for (int z : new int[] {0, 6}) {
                    bell.beam(x, y, z, s.log(), Direction.Axis.Y);
                }
            }
        }
        bell.fill(0, 9, 0, 6, 9, 6, s.floor());
        bell.set(3, 8, 3, Blocks.BELL.defaultBlockState()
                .setValue(net.minecraft.world.level.block.BellBlock.ATTACHMENT,
                        net.minecraft.world.level.block.state.properties.BellAttachType.CEILING));
        Buildings.hipRoof(bell, 10, s);
        f.wallSign(w / 2 - 2, 2, d, "", Names.ACADEMY, "", "");
        f.npc(w / 2, 1, 3, NpcLook.IRUKA, 4, Names.IRUKA);
        f.npc(w / 2 + 3, 1, d + 3, NpcLook.CHILD_A, 10);
        f.npc(w / 2 - 3, 1, d + 3, NpcLook.CHILD_B, 10);
        f.npc(w / 2, 1, d + 4, NpcLook.CHILD_B, 10);
    }

    public static void hospital(Frame f) {
        Style s = Style.HERON;
        Buildings.shell(f, 2, s);
        f.reserve(2);
        int w = f.width;
        int d = f.depth;
        BlockState bed = Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
        for (int floor = 0; floor < 2; floor++) {
            for (int x = 3; x < w - 1; x += 3) {
                f.set(x, 1 + floor * FLOOR, 1, bed.setValue(BedBlock.PART, BedPart.HEAD));
                f.set(x, 1 + floor * FLOOR, 2, bed.setValue(BedBlock.PART, BedPart.FOOT));
            }
        }
        f.set(w - 2, 1, d - 3, Blocks.BREWING_STAND);
        f.set(w - 2, 1, d - 4, Blocks.SMOOTH_QUARTZ);
        f.wallSign(w / 2 - 2, 2, d, "", Names.HOSPITAL, "", "");
        f.npc(w / 2, 1, d / 2, NpcLook.HERON_A, 5);
        f.npc(w / 2 + 3, 1, d / 2, NpcLook.HERON_B, 5);
    }

    public static void inn(Frame f, RandomSource random) {
        Buildings.house(f, 3, Style.MARKET, random);
        f.wallSign(f.width / 2 - 2, 2, f.depth, "", Names.INN, "", "");
        f.npc(f.width / 2, 1, f.depth / 2 + 2, NpcLook.MERCHANT, 3);
    }

    /** Barraca de feira coberta. */
    public static void stall(Frame f, Block awning, Block goods, NpcLook seller) {
        f.reserve(0);
        for (int x : new int[] {0, f.width - 1}) {
            for (int z : new int[] {0, f.depth - 1}) {
                f.fill(x, 1, z, x, 3, z, Blocks.SPRUCE_FENCE);
            }
        }
        for (int x = 0; x < f.width; x++) {
            for (int z = 0; z < f.depth; z++) {
                f.set(x, 4, z, x % 2 == 0 ? awning : Blocks.WHITE_WOOL);
            }
        }
        for (int x = 1; x < f.width - 1; x++) {
            f.set(x, 1, f.depth - 1, Blocks.BARREL);
            f.set(x, 1, 0, goods);
        }
        f.set(f.width / 2, 3, 1, Buildings.hangingLantern(Blocks.LANTERN));
        f.npc(f.width / 2, 1, 1, seller, 1);
    }

    /** Termas: vestiário, três piscinas de pedra e cerca de bambu. A área curativa é o terreno inteiro. */
    public static void hotSprings(Frame f) {
        VillageCanvas c = f.canvas;
        f.reserve(1);
        int w = f.width;
        int d = f.depth;
        f.fill(0, 0, 0, w - 1, 0, d - 1, Blocks.SMOOTH_STONE);
        for (int x = 0; x < w; x++) {
            for (int z = 0; z < d; z++) {
                if (x == 0 || z == 0 || x == w - 1 || z == d - 1) {
                    boolean post = (x + z) % 6 == 0;
                    for (int y = 1; y <= 4; y++) {
                        f.set(x, y, z, post ? Blocks.STRIPPED_BAMBOO_BLOCK : Blocks.BAMBOO_PLANKS);
                    }
                    f.set(x, 5, z, Blocks.SPRUCE_SLAB);
                } else if ((x * 7 + z * 13) % 11 == 0) {
                    f.set(x, 0, z, Blocks.MOSSY_COBBLESTONE);
                }
            }
        }
        pool(f, 14, 14, 9.5, 7.5);
        pool(f, w - 15, 13, 9, 7);
        pool(f, w / 2, 26, 7, 4.5);
        // Vestiário na entrada.
        Frame house = f.sub(w / 2 - 8, 0, d - 13, 17, 9);
        Buildings.shell(house, 1, Style.BAMBOO);
        house.fill(8, 1, 0, 8, 2, 0, Blocks.AIR);
        house.wallSign(6, 2, 9, "", Names.SPRINGS, "", "");
        for (int x = 2; x <= 5; x++) {
            house.set(x, 1, 1, Blocks.BARREL);
            house.set(x + 9, 1, 1, Blocks.BARREL);
        }
        f.fill(w / 2 - 1, 1, d - 1, w / 2 + 1, 4, d - 1, Blocks.AIR);
        house.npc(8, 1, 5, NpcLook.BATH_KEEPER, 3);
        f.npc(w / 2 + 11, 1, 24, NpcLook.CIVILIAN_A, 5);
        f.npc(w / 2 - 11, 1, 24, NpcLook.CIVILIAN_C, 5);
        for (int[] p : new int[][] {{3, 3}, {w - 4, 3}, {w / 2, 5}, {3, d - 6}, {w - 4, d - 6}}) {
            f.set(p[0], 0, p[1], Blocks.GRASS_BLOCK);
            Buildings.tree(c, f.worldX(p[0], p[1]), f.worldZ(p[0], p[1]), Blocks.CHERRY_LOG, Blocks.CHERRY_LEAVES,
                    6, 3, RandomSource.create(p[0]));
        }
    }

    private static void pool(Frame f, int cx, int cz, double rx, double rz) {
        for (int x = (int) (cx - rx - 2); x <= cx + rx + 2; x++) {
            for (int z = (int) (cz - rz - 2); z <= cz + rz + 2; z++) {
                double angle = Math.atan2(z - cz, x - cx);
                double wobble = 1 + 0.08 * Math.sin(angle * 5);
                double e = Math.sqrt(Math.pow((x - cx) / rx, 2) + Math.pow((z - cz) / rz, 2)) / wobble;
                if (e <= 1) {
                    f.set(x, 0, z, Blocks.WATER);
                    f.set(x, -1, z, e > 0.75 ? Blocks.SMOOTH_STONE : Blocks.WATER);
                    f.set(x, -2, z, (x + z) % 5 == 0 ? Blocks.SEA_LANTERN : Blocks.PRISMARINE);
                } else if (e <= 1.2) {
                    f.set(x, 0, z, Blocks.STONE);
                    int kind = Math.floorMod(x * 31 + z * 17, 9);
                    if (kind == 0) {
                        // Fogueira afundada entre as pedras: a fumaça faz o vapor.
                        f.set(x, 0, z, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.SIGNAL_FIRE, true));
                        f.set(x, -1, z, Blocks.HAY_BLOCK);
                        f.set(x, 1, z, Blocks.SPRUCE_TRAPDOOR.defaultBlockState()
                                .setValue(TrapDoorBlock.OPEN, false));
                    } else if (kind < 4) {
                        f.set(x, 1, z, kind == 1 ? Blocks.ANDESITE : Blocks.STONE_SLAB);
                    }
                }
            }
        }
    }

    /** Campo de treinamento: alvos, bonecos, postes na água, muro de escalada e arena. */
    public static void trainingGround(Frame f) {
        VillageCanvas c = f.canvas;
        f.reserve(1);
        int w = f.width;
        int d = f.depth;
        for (int x = 0; x < w; x++) {
            for (int z = 0; z < d; z++) {
                boolean edge = x == 0 || z == 0 || x == w - 1 || z == d - 1;
                if (edge) {
                    f.set(x, 1, z, Blocks.SPRUCE_FENCE);
                    if ((x + z) % 8 == 0) {
                        f.set(x, 1, z, Blocks.SPRUCE_LOG);
                        f.set(x, 2, z, Blocks.LANTERN);
                    }
                } else if (Math.floorMod(x * 73 ^ z * 151, 7) == 0) {
                    f.set(x, 0, z, Blocks.COARSE_DIRT);
                }
            }
        }
        // Entrada.
        int gate = w / 2;
        f.clear(gate - 2, 1, d - 1, gate + 2, 2, d - 1);
        for (int x : new int[] {gate - 3, gate + 3}) {
            f.fill(x, 1, d - 1, x, 5, d - 1, Blocks.SPRUCE_LOG);
        }
        for (int x = gate - 4; x <= gate + 4; x++) {
            f.beam(x, 6, d - 1, Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X);
            f.set(x, 7, d - 1, Blocks.DARK_PRISMARINE_SLAB);
        }
        f.wallSign(gate, 6, d, "", Names.TRAINING, "", "");
        // Arena de luta.
        int ax = f.worldX(gate, d - 24);
        int az = f.worldZ(gate, d - 24);
        disc(c, ax, 0, az, 12.4, Blocks.POLISHED_DIORITE);
        disc(c, ax, 0, az, 11.2, Blocks.SMOOTH_SANDSTONE);
        ring(c, ax, 0, az, 6.4, Blocks.ORANGE_TERRACOTTA);
        disc(c, ax, 0, az, 1.5, Blocks.ORANGE_TERRACOTTA);
        f.npc(gate - 4, 1, d - 24, NpcLook.FORGE_A, 6);
        f.npc(gate + 4, 1, d - 24, NpcLook.BAMBOO_B, 6);
        // Raia de tiro com alvos em distâncias diferentes.
        for (int i = 0; i < 6; i++) {
            int x = 5 + i * 4;
            int z = 4 + (i % 3) * 5;
            f.fill(x - 1, 1, z, x + 1, 3, z, Blocks.HAY_BLOCK);
            f.set(x, 2, z, Blocks.TARGET);
            f.set(x, 1, 30, Blocks.SPRUCE_FENCE);
            f.set(x + 1, 1, 30, Blocks.SPRUCE_FENCE);
        }
        f.npc(9, 1, 33, NpcLook.BAMBOO_A, 5);
        // Bonecos de palha.
        for (int i = 0; i < 5; i++) {
            int x = 6 + i * 4;
            int z = d - 12 - (i % 2) * 5;
            if (Math.abs(x - gate) < 5) {
                continue;
            }
            f.set(x, 1, z, Blocks.SPRUCE_FENCE);
            f.set(x, 2, z, Blocks.HAY_BLOCK);
            f.set(x - 1, 2, z, Blocks.SPRUCE_FENCE);
            f.set(x + 1, 2, z, Blocks.SPRUCE_FENCE);
            f.set(x, 3, z, Blocks.CARVED_PUMPKIN.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.CarvedPumpkinBlock.FACING, Direction.SOUTH));
        }
        // Lago com troncos para saltar.
        for (int x = w - 34; x < w - 4; x++) {
            for (int z = 4; z < 32; z++) {
                double e = Math.pow((x - (w - 19)) / 14.0, 2) + Math.pow((z - 18) / 12.5, 2);
                if (e <= 1) {
                    f.set(x, 0, z, Blocks.WATER);
                    f.set(x, -1, z, Blocks.WATER);
                    f.set(x, -2, z, Blocks.SAND);
                    if (x % 4 == 0 && z % 4 == 0 && e < 0.85) {
                        int top = 1 + (x / 4 + z / 4) % 3;
                        f.fill(x, -1, z, x, top, z, Blocks.STRIPPED_SPRUCE_LOG);
                    }
                }
            }
        }
        // Muro de escalada com apoios.
        f.fill(w - 8, 1, d - 34, w - 6, 12, d - 12, Blocks.STONE);
        for (int z = d - 33; z < d - 12; z++) {
            for (int y = 1; y <= 12; y++) {
                int kind = Math.floorMod(z * 37 + y * 11, 6);
                if (z % 5 == 0) {
                    f.set(w - 9, y, z, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST));
                } else if (kind == 0) {
                    f.set(w - 9, y, z, Buildings.upsideStairs(Blocks.STONE_STAIRS, Direction.EAST));
                } else if (kind == 1) {
                    f.set(w - 8, y, z, Blocks.MOSSY_COBBLESTONE);
                }
            }
        }
        f.npc(w - 14, 1, d - 20, NpcLook.CHILD_A, 5);
        f.npc(gate, 1, d - 8, NpcLook.SENSEI, 6);
    }

    /** Santuário com pátio, portal e lanternas de pedra. */
    public static void shrine(Frame f) {
        Style s = Style.LANTERN;
        f.reserve(1);
        int w = f.width;
        int d = f.depth;
        int m = w / 2;
        f.fill(m - 2, 0, 12, m + 2, 0, d - 1, Blocks.POLISHED_ANDESITE);
        f.fill(m - 8, 1, 1, m + 8, 1, 12, Blocks.STONE_BRICKS);
        for (int x = m - 2; x <= m + 2; x++) {
            f.set(x, 1, 13, Buildings.stairs(Blocks.STONE_BRICK_STAIRS, Direction.NORTH));
        }
        Frame hall = f.sub(m - 6, 1, 2, 13, 9);
        Buildings.shell(hall, 1, s);
        hall.clear(5, 1, 8, 7, 3, 8);
        hall.fill(4, 1, 1, 8, 1, 1, Blocks.GOLD_BLOCK);
        hall.set(6, 2, 1, Blocks.OCHRE_FROGLIGHT);
        hall.set(4, 2, 1, Blocks.CANDLE);
        hall.set(8, 2, 1, Blocks.CANDLE);
        hall.wallSign(3, 2, 9, "", Names.SHRINE, "", "");
        hall.npc(6, 1, 4, NpcLook.MONK, 4);
        // Portal de entrada em dois tons, com lanterna pendurada.
        int z = d - 2;
        for (int x : new int[] {m - 4, m + 4}) {
            f.set(x, 1, z, Blocks.DEEPSLATE_BRICKS);
            f.fill(x, 2, z, x, 7, z, Blocks.WARPED_HYPHAE);
        }
        f.fill(m - 5, 6, z, m + 5, 6, z, Blocks.STRIPPED_WARPED_HYPHAE);
        f.fill(m - 6, 8, z, m + 6, 8, z, Blocks.STRIPPED_WARPED_HYPHAE);
        f.fill(m - 6, 9, z, m + 6, 9, z, Blocks.DARK_PRISMARINE_SLAB);
        f.set(m - 7, 9, z, Blocks.DARK_PRISMARINE);
        f.set(m + 7, 9, z, Blocks.DARK_PRISMARINE);
        f.set(m, 5, z, Buildings.hangingLantern(Blocks.LANTERN));
        for (int k = 16; k < d - 3; k += 5) {
            for (int x : new int[] {m - 5, m + 5}) {
                f.set(x, 1, k, Blocks.STONE_BRICK_WALL);
                f.set(x, 2, k, Blocks.CHISELED_STONE_BRICKS);
                f.set(x, 3, k, Blocks.LANTERN);
            }
        }
        f.npc(m + 7, 1, d - 6, NpcLook.CIVILIAN_A, 6);
    }

    /** Sede de clã: casarão, painel com brasão no pátio e o chefe do clã. */
    public static void clanHall(Frame f, Style s, Emblem emblem, String clan, NpcLook a, NpcLook b) {
        f.reserve(1);
        int w = f.width;
        int d = f.depth;
        f.fill(0, 0, 0, w - 1, 0, d - 1, Blocks.POLISHED_ANDESITE);
        Frame main = f.sub(2, 0, 1, w - 4, 13);
        Buildings.shell(main, 2, s);
        Frame top = main.sub((w - 4) / 2 - 4, 2 * FLOOR + 2, 2, 9, 9);
        Buildings.shell(top, 1, s);
        top.fill(4, 1, 8, 4, 2, 8, s.window());
        for (int x = 3; x < main.width - 3; x += 3) {
            main.set(x, 1, 1, Blocks.BOOKSHELF);
            main.set(x, 2, 1, s.accent());
        }
        for (int z = 2; z < main.depth - 1; z++) {
            main.set(main.width / 2, 0, z, s.accent());
        }
        // Painel ao lado da entrada, virado para a rua.
        emblem.panel(f, w - 13, 1, d - 3, s);
        if (emblem == Emblem.DAWN) {
            ClanSymbol.panel(f, w - 13, 1, d - 3);
            ClanSymbol.hall(main);
        }
        f.wallSign(w - 8, 1, d - 2, "", clan, "", "");
        main.wallSign(main.width / 2 - 2, 2, 13, "", clan, "", "");
        f.npc(w / 2, 1, 8, a, 4);
        f.npc(4, 1, d - 4, b, 8);
        f.npc(7, 1, d - 3, a, 10);
        for (int x : new int[] {1, 5}) {
            f.set(x, 1, d - 2, s.log());
            f.set(x, 2, d - 2, s.accent());
            f.set(x, 3, d - 2, s.roofSlab());
        }
    }

    /** Forja aberta do clã dos ferreiros. */
    public static void forge(Frame f) {
        Buildings.shell(f, 1, Style.FORGE);
        f.reserve(1);
        int w = f.width;
        int d = f.depth;
        f.clear(2, 1, d - 1, w - 3, 3, d - 1);
        f.set(2, 1, 1, Blocks.BLAST_FURNACE.defaultBlockState()
                .setValue(net.minecraft.world.level.block.AbstractFurnaceBlock.FACING, Direction.SOUTH));
        f.set(3, 1, 1, Blocks.LAVA_CAULDRON);
        f.set(4, 1, 1, Blocks.BLAST_FURNACE.defaultBlockState()
                .setValue(net.minecraft.world.level.block.AbstractFurnaceBlock.FACING, Direction.SOUTH));
        f.set(w / 2, 1, d / 2, Blocks.ANVIL);
        f.set(w - 2, 1, 1, Blocks.SMITHING_TABLE);
        f.set(w - 2, 1, 2, Blocks.GRINDSTONE);
        for (int y = 1; y <= 12; y++) {
            f.set(3, y, -1, Blocks.BRICKS);
        }
        f.set(3, 13, -1, Blocks.CAMPFIRE);
        f.npc(w / 2 + 1, 1, d / 2 + 1, NpcLook.FORGE_A, 2);
        f.npc(w / 2 - 1, 1, d + 2, NpcLook.FORGE_B, 5);
    }

    /** Portão: duas torres, ponte coberta e uma lanterna enorme sobre a passagem. */
    public static void gate(Frame f, String sign, NpcLook innerGuard, @Nullable String innerGuardName) {
        Style s = Style.LANTERN;
        f.reserve(2);
        int m = f.width / 2;
        f.clear(0, 1, 0, f.width - 1, 12, f.depth - 1);
        Frame left = f.sub(0, 0, 0, 9, 9);
        Frame right = f.sub(f.width - 9, 0, 0, 9, 9);
        Buildings.shell(left, 3, s);
        Buildings.shell(right, 3, s);
        for (int x = 9; x < f.width - 9; x++) {
            f.fill(x, 9, 2, x, 9, 6, s.floor());
            f.beam(x, 8, 2, s.log(), Direction.Axis.X);
            f.beam(x, 8, 6, s.log(), Direction.Axis.X);
            f.set(x, 10, 2, Blocks.WARPED_FENCE);
            f.set(x, 10, 6, Blocks.WARPED_FENCE);
            f.set(x, 12, 1, Buildings.stairs(s.roof(), Direction.SOUTH));
            f.set(x, 12, 7, Buildings.stairs(s.roof(), Direction.NORTH));
            f.set(x, 13, 2, Buildings.stairs(s.roof(), Direction.SOUTH));
            f.set(x, 13, 6, Buildings.stairs(s.roof(), Direction.NORTH));
            f.set(x, 14, 3, Buildings.stairs(s.roof(), Direction.SOUTH));
            f.set(x, 14, 5, Buildings.stairs(s.roof(), Direction.NORTH));
            f.set(x, 14, 4, s.roofFull());
        }
        for (int x : new int[] {9, f.width - 10}) {
            for (int z : new int[] {2, 6}) {
                f.fill(x, 10, z, x, 12, z, s.log());
            }
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                f.fill(m + dx, 6, 4 + dz, m + dx, 7, 4 + dz, Blocks.OCHRE_FROGLIGHT);
                f.set(m + dx, 5, 4 + dz, Blocks.DARK_PRISMARINE_SLAB.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.SlabBlock.TYPE,
                                net.minecraft.world.level.block.state.properties.SlabType.TOP));
                f.set(m + dx, 8, 4 + dz, Blocks.DARK_PRISMARINE);
            }
        }
        f.wallSign(m - 1, 8, 7, "", sign, "", "");
        f.wallSign(m + 1, 8, 7, "", sign, "", "");
        f.wallSign(m, 8, 1, Direction.NORTH, "", sign, "", "");
        f.npc(10, 1, 10, NpcLook.GUARD_A, 2);
        f.npc(f.width - 11, 1, 10, NpcLook.GUARD_B, 2);
        f.npc(10, 1, -2, innerGuard, 2, innerGuardName);
    }

    /** Torre de vigia nos cantos da muralha. */
    public static void watchtower(Frame f) {
        Buildings.shell(f, 4, Style.LANTERN);
        f.reserve(1);
        f.npc(f.width / 2, 1, f.depth / 2, NpcLook.GUARD_A, 3);
    }

    /** Arrozal em patamares com canais. */
    public static void ricePaddy(Frame f) {
        f.reserve(1);
        for (int x = 0; x < f.width; x++) {
            for (int z = 0; z < f.depth; z++) {
                if (x % 8 == 0 || z % 10 == 0 || x == f.width - 1 || z == f.depth - 1) {
                    f.set(x, 0, z, Blocks.PACKED_MUD);
                } else if (x % 8 == 4) {
                    f.set(x, 0, z, Blocks.WATER);
                    f.set(x, -1, z, Blocks.MUD);
                } else {
                    f.set(x, 0, z, Blocks.FARMLAND.defaultBlockState()
                            .setValue(net.minecraft.world.level.block.FarmlandBlock.MOISTURE, 7));
                    f.set(x, 1, z, Blocks.WHEAT.defaultBlockState()
                            .setValue(net.minecraft.world.level.block.CropBlock.AGE, 4 + (x + z) % 4));
                }
            }
        }
        f.npc(8, 1, 3, NpcLook.CIVILIAN_C, 6);
        f.npc(16, 1, 5, NpcLook.CIVILIAN_C, 6);
    }

    /** Jardim memorial com pedras e um espelho d'água. */
    public static void memorial(Frame f) {
        f.reserve(1);
        int m = f.width / 2;
        f.fill(m - 1, 0, 0, m + 1, 0, f.depth - 1, Blocks.GRAVEL);
        for (int z = 3; z < f.depth - 3; z += 4) {
            for (int x = 2; x < f.width - 2; x += 3) {
                if (Math.abs(x - m) > 1) {
                    f.set(x, 1, z, Blocks.POLISHED_DEEPSLATE_WALL);
                    f.set(x, 1, z + 1, Blocks.AZURE_BLUET);
                }
            }
        }
        f.fill(m, 1, 1, m, 4, 1, Blocks.POLISHED_DEEPSLATE);
        f.set(m, 5, 1, Blocks.SOUL_LANTERN);
    }
}

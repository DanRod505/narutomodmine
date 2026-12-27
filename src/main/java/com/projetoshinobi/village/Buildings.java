package com.projetoshinobi.village;

import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/** Peças reutilizáveis: casas, telhados, árvores, lampiões e pontes. */
public final class Buildings {
    public static final int FLOOR_HEIGHT = 4;

    private Buildings() {}

    public static BlockState stairs(Block block, Direction facing) {
        return block.defaultBlockState().setValue(StairBlock.FACING, facing);
    }

    public static BlockState upsideStairs(Block block, Direction facing) {
        return stairs(block, facing).setValue(StairBlock.HALF, Half.TOP);
    }

    public static BlockState topSlab(Block block) {
        return block.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
    }

    public static BlockState hangingLantern(Block lantern) {
        return lantern.defaultBlockState().setValue(LanternBlock.HANGING, true);
    }

    public static BlockState leaves(Block block) {
        return block.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
    }

    /** Casca completa: piso, paredes com vigas, janelas, porta, beirais entre andares e telhado. */
    public static void shell(Frame f, int floors, Style s) {
        int w = f.width;
        int d = f.depth;
        f.fill(0, 0, 0, w - 1, 0, d - 1, Blocks.STONE_BRICKS);
        f.fill(1, 0, 1, w - 2, 0, d - 2, s.floor());
        f.clear(0, 1, 0, w - 1, floors * FLOOR_HEIGHT, d - 1);
        for (int floor = 0; floor < floors; floor++) {
            int base = 1 + floor * FLOOR_HEIGHT;
            walls(f, base, s);
            int ceiling = base + FLOOR_HEIGHT - 1;
            f.fill(1, ceiling, 1, w - 2, ceiling, d - 2, s.floor());
            f.set(w / 2, ceiling - 1, d / 2, hangingLantern(Blocks.LANTERN));
            if (floor < floors - 1) {
                roofRing(f, -1, ceiling, s);
            }
        }
        for (int floor = 0; floor < floors - 1; floor++) {
            int ceiling = (floor + 1) * FLOOR_HEIGHT;
            for (int y = ceiling - FLOOR_HEIGHT + 1; y <= ceiling; y++) {
                f.set(1, y, 1, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH));
            }
        }
        door(f, w / 2, d - 1, s);
        hipRoof(f, floors * FLOOR_HEIGHT + 1, s);
    }

    private static void walls(Frame f, int base, Style s) {
        int w = f.width;
        int d = f.depth;
        for (int x = 0; x < w; x++) {
            for (int z = 0; z < d; z++) {
                boolean edgeX = x == 0 || x == w - 1;
                boolean edgeZ = z == 0 || z == d - 1;
                if (!edgeX && !edgeZ) {
                    continue;
                }
                int along = edgeZ ? x : z;
                int length = edgeZ ? w : d;
                int fromEnd = Math.min(along, length - 1 - along);
                boolean post = edgeX && edgeZ || fromEnd % 4 == 0;
                for (int y = base; y < base + FLOOR_HEIGHT - 1; y++) {
                    if (post) {
                        f.beam(x, y, z, s.log(), Direction.Axis.Y);
                    } else if (y == base + 1 && fromEnd % 4 != 0 && fromEnd % 4 != 1 || y == base + 1 && length < 9) {
                        f.set(x, y, z, s.window());
                    } else {
                        f.set(x, y, z, s.wall());
                    }
                }
                f.beam(x, base + FLOOR_HEIGHT - 1, z, s.log(), edgeZ ? Direction.Axis.X : Direction.Axis.Z);
            }
        }
    }

    public static void door(Frame f, int x, int z, Style s) {
        BlockState door = s.door().defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH);
        f.set(x, 1, z, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        f.set(x, 2, z, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        f.set(x, 3, z, s.wall());
        f.beam(x - 1, 2, z, s.log(), Direction.Axis.Y);
        f.beam(x + 1, 2, z, s.log(), Direction.Axis.Y);
        f.beam(x - 1, 1, z, s.log(), Direction.Axis.Y);
        f.beam(x + 1, 1, z, s.log(), Direction.Axis.Y);
    }

    /** Um anel de telhas inclinado para dentro. inset negativo cria o beiral para fora. */
    public static void roofRing(Frame f, int inset, int y, Style s) {
        int x1 = f.width - 1 - inset;
        int z1 = f.depth - 1 - inset;
        for (int x = inset; x <= x1; x++) {
            f.set(x, y, inset, stairs(s.roof(), Direction.SOUTH));
            f.set(x, y, z1, stairs(s.roof(), Direction.NORTH));
        }
        for (int z = inset + 1; z < z1; z++) {
            f.set(inset, y, z, stairs(s.roof(), Direction.EAST));
            f.set(x1, y, z, stairs(s.roof(), Direction.WEST));
        }
        if (inset < 0) {
            // Pontas do beiral levantadas.
            for (int x : new int[] {inset, x1}) {
                for (int z : new int[] {inset, z1}) {
                    f.set(x, y + 1, z, s.roofSlab());
                }
            }
        }
    }

    /** Telhado de quatro águas; y é a altura logo acima da última viga. */
    public static void hipRoof(Frame f, int y, Style s) {
        for (int i = -1; ; i++) {
            int x1 = f.width - 1 - i;
            int z1 = f.depth - 1 - i;
            if (x1 - i < 2 || z1 - i < 2) {
                if (x1 >= i && z1 >= i) {
                    f.fill(i, y + i, i, x1, y + i, z1, s.roofFull());
                    f.set(i, y + i + 1, i, s.roofSlab());
                    f.set(x1, y + i + 1, z1, s.roofSlab());
                }
                return;
            }
            roofRing(f, i, y + i, s);
        }
    }

    /** Casa comum com móveis simples. */
    public static void house(Frame f, int floors, Style s, RandomSource random) {
        shell(f, floors, s);
        f.reserve(1);
        int w = f.width;
        int d = f.depth;
        int bedFloor = 1 + (floors - 1) * FLOOR_HEIGHT;
        Block bed = random.nextBoolean() ? Blocks.CYAN_BED : Blocks.WHITE_BED;
        BlockState bedState = bed.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
        f.set(w - 2, bedFloor, 1, bedState.setValue(BedBlock.PART, BedPart.HEAD));
        f.set(w - 2, bedFloor, 2, bedState.setValue(BedBlock.PART, BedPart.FOOT));
        f.set(w - 3, bedFloor, 1, Blocks.BARREL);
        f.set(1, 1, d - 2, random.nextBoolean() ? Blocks.CRAFTING_TABLE : Blocks.BOOKSHELF);
        f.set(1, 2, d - 2, Blocks.POTTED_FERN);
        f.set(w - 2, 1, d - 2, Blocks.CHEST.defaultBlockState());
        f.set(2, 1, d / 2, s.fence());
        f.set(2, 2, d / 2, s.carpet());
        for (int x = 3; x < w - 2; x++) {
            f.set(x, 1, d / 2, s.carpet());
        }
        // Entrada: degrau e lanterna.
        f.set(w / 2, 0, d, Blocks.STONE_BRICKS);
        f.set(w / 2 - 1, 3, d, hangingLantern(Blocks.LANTERN));
        if (random.nextInt(3) == 0) {
            f.set(0, 1, d, Blocks.COMPOSTER);
        } else if (random.nextInt(2) == 0) {
            f.set(w - 1, 1, d, Blocks.POTTED_AZALEA);
        }
    }

    public static void lamp(VillageCanvas c, int x, int z, Block post, Block lantern) {
        c.set(x, 0, z, Blocks.STONE_BRICKS);
        c.set(x, 1, z, Blocks.STONE_BRICK_WALL);
        c.set(x, 2, z, post);
        c.set(x, 3, z, post);
        c.set(x, 4, z, lantern);
        c.set(x, 5, z, Blocks.DARK_PRISMARINE_SLAB);
        c.reserve(x, z, x, z);
    }

    public static void tree(VillageCanvas c, int x, int z, Block log, Block leaf, int height, int radius, RandomSource random) {
        int top = height;
        for (int dy = -2; dy <= 2; dy++) {
            double r = radius * Math.sqrt(1 - Math.pow(dy / 2.8, 2));
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    double dist = Math.sqrt(dx * dx + dz * dz);
                    if (dist <= r - 0.2 && !(dist > r - 1.1 && random.nextInt(4) == 0)
                            && c.get(x + dx, top + dy, z + dz) == null) {
                        c.set(x + dx, top + dy, z + dz, leaves(leaf));
                    }
                }
            }
        }
        for (int y = 1; y <= top; y++) {
            c.set(x, y, z, log);
        }
        c.reserve(x - 1, z - 1, x + 1, z + 1);
    }

    /** Ponte em arco. alongX escolhe o eixo; center é a linha do meio. */
    public static void bridge(VillageCanvas c, boolean alongX, int from, int to, int center, int halfWidth) {
        int length = to - from;
        int previous = 0;
        int[] heights = new int[length + 1];
        for (int i = 0; i <= length / 2; i++) {
            int wanted = (int) Math.round(5 * Math.sin(Math.PI * i / length));
            previous = Math.min(wanted, previous + 1);
            heights[i] = previous;
            heights[length - i] = previous;
        }
        for (int i = 0; i <= length; i++) {
            int h = heights[i];
            for (int o = -halfWidth; o <= halfWidth; o++) {
                int x = alongX ? from + i : center + o;
                int z = alongX ? center + o : from + i;
                boolean edge = Math.abs(o) == halfWidth;
                int deck = (h + 1) / 2;
                if (h == 0) {
                    c.set(x, 0, z, Blocks.STONE_BRICKS);
                } else if (h % 2 == 1) {
                    c.set(x, deck, z, edge ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_SLAB);
                    if (deck > 1) {
                        c.set(x, deck - 1, z, topSlab(Blocks.DARK_OAK_SLAB));
                    }
                } else {
                    c.set(x, deck, z, edge ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
                }
                if (edge) {
                    c.set(x, deck + 1, z, Blocks.WARPED_FENCE);
                    if (i % 5 == 2) {
                        c.set(x, deck + 2, z, Blocks.LANTERN);
                    }
                }
                c.reserve(x, z, x, z);
            }
        }
    }
}

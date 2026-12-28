package com.projetoshinobi.village;

import java.util.ArrayList;
import java.util.List;

import com.projetoshinobi.npc.NpcLook;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Rascunho da vila em memória. Tudo é desenhado aqui primeiro e só depois copiado para o mundo.
 * Coordenadas locais: x e z de 0 a SIZE-1, y=0 é a camada do chão (grama) e y=1 é onde se pisa.
 */
public class VillageCanvas {
    public static final int SIZE = 352;
    public static final int CENTER = SIZE / 2;
    public static final int MIN_Y = -6;
    public static final int MAX_Y = 65;
    private static final int HEIGHT = MAX_Y - MIN_Y + 1;

    /** Placa de parede ou de pé; cada linha é uma chave de tradução. */
    public record SignSpot(int x, int y, int z, String[] lines) {}

    public record NpcSpot(int x, int y, int z, NpcLook look, int radius, @Nullable String nameKey) {}

    public record PaintingSpot(int x, int y, int z, Direction facing, ResourceKey<PaintingVariant> variant) {}

    public final List<SignSpot> signs = new ArrayList<>();
    public final List<NpcSpot> npcs = new ArrayList<>();

    public final List<PaintingSpot> paintings = new ArrayList<>();
    /** Blocos do símbolo do clã, que também são levados para vilas já construídas. */
    public final List<BlockPos> symbolCells = new ArrayList<>();

    /** Estandartes com o símbolo da vila. */
    public final List<BlockPos> villageBanners = new ArrayList<>();
    /** Área da sede administrativa, contando os lotes de casa que deram lugar a ela. */
    public @Nullable Area headquarters;

    /** Retângulo do desenho, com as bordas incluídas. */
    public record Area(int x0, int z0, int x1, int z1) {
        public static final Area ALL = new Area(0, 0, SIZE - 1, SIZE - 1);

        public boolean contains(int x, int z) {
            return x >= x0 && z >= z0 && x <= x1 && z <= z1;
        }

        public boolean touches(Area other) {
            return x0 <= other.x1 && other.x0 <= x1 && z0 <= other.z1 && other.z0 <= z1;
        }

        public Area union(Area other) {
            return new Area(Math.min(x0, other.x0), Math.min(z0, other.z0), Math.max(x1, other.x1), Math.max(z1, other.z1));
        }

        public Area grow(int margin) {
            return new Area(x0 - margin, z0 - margin, x1 + margin, z1 + margin);
        }
    }

    private final BlockState[] blocks = new BlockState[SIZE * SIZE * HEIGHT];
    private final boolean[] reserved = new boolean[SIZE * SIZE];
    private final boolean[] road = new boolean[SIZE * SIZE];

    public static boolean inside(int x, int z) {
        return x >= 0 && z >= 0 && x < SIZE && z < SIZE;
    }

    private static int index(int x, int y, int z) {
        return ((y - MIN_Y) * SIZE + z) * SIZE + x;
    }

    public void set(int x, int y, int z, BlockState state) {
        if (inside(x, z) && y >= MIN_Y && y <= MAX_Y) {
            blocks[index(x, y, z)] = state;
        }
    }

    public void set(int x, int y, int z, Block block) {
        set(x, y, z, block.defaultBlockState());
    }

    /** Devolve null onde nada foi desenhado (vira ar acima do chão e terra abaixo). */
    public @Nullable BlockState get(int x, int y, int z) {
        return inside(x, z) && y >= MIN_Y && y <= MAX_Y ? blocks[index(x, y, z)] : null;
    }

    /** O bloco que vai para o mundo, com ar, grama, terra ou pedra onde nada foi desenhado. */
    public BlockState stateAt(int x, int y, int z) {
        BlockState state = get(x, y, z);
        return state != null ? state
                : (y > 0 ? Blocks.AIR : y == 0 ? Blocks.GRASS_BLOCK : y > -4 ? Blocks.DIRT : Blocks.STONE).defaultBlockState();
    }

    public void clear(int x, int y, int z) {
        if (inside(x, z) && y >= MIN_Y && y <= MAX_Y) {
            blocks[index(x, y, z)] = null;
        }
    }

    public void reserve(int x0, int z0, int x1, int z1) {
        for (int z = Math.max(0, z0); z <= Math.min(SIZE - 1, z1); z++) {
            for (int x = Math.max(0, x0); x <= Math.min(SIZE - 1, x1); x++) {
                reserved[z * SIZE + x] = true;
            }
        }
    }

    public boolean isFree(int x, int z) {
        return inside(x, z) && !reserved[z * SIZE + x];
    }

    public boolean isFree(int x0, int z0, int x1, int z1) {
        for (int z = z0; z <= z1; z++) {
            for (int x = x0; x <= x1; x++) {
                if (!isFree(x, z)) {
                    return false;
                }
            }
        }
        return true;
    }

    public void markRoad(int x, int z) {
        if (inside(x, z)) {
            road[z * SIZE + x] = true;
            reserved[z * SIZE + x] = true;
        }
    }

    public boolean isRoad(int x, int z) {
        return inside(x, z) && road[z * SIZE + x];
    }

    /** Distância octogonal até o centro da vila; a muralha segue este contorno. */
    public static double octagon(double x, double z) {
        double dx = Math.abs(x - CENTER);
        double dz = Math.abs(z - CENTER);
        return Math.max(Math.max(dx, dz), (dx + dz) / 1.41421356);
    }
}

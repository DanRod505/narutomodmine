package com.projetoshinobi.village;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.slf4j.Logger;

/**
 * Mansão enviada pelo Dalton em um arquivo .schem, copiada bloco por bloco para um terreno próprio do lado de fora
 * do portão leste. O arquivo não é redesenhado: só gira, para a frente olhar para o portão.
 */
final class ImportedMansion {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String FILE = "/data/projetoshinobi/construcoes/mansao.schem";

    private static final int WIDTH = 137;
    private static final int HEIGHT = 56;
    private static final int LENGTH = 113;
    /** Coluna do arquivo em que fica o portão da frente. */
    private static final int ENTRANCE = 68;
    /** Camada do arquivo que é o chão, na altura das ruas da vila. */
    private static final int FLOOR = 1;

    /** Terreno, em coordenadas da vila, com a construção já girada. */
    static final VillageCanvas.Area AREA = new VillageCanvas.Area(366, VillageLayout.GATE_Z - ENTRANCE,
            366 + LENGTH - 1, VillageLayout.GATE_Z - ENTRANCE + WIDTH - 1);
    /** Tudo que muda no mundo: o terreno, a rua até o portão e a encosta em volta. */
    static final VillageCanvas.Area CHANGED = new VillageCanvas.Area(VillageCanvas.CENTER + VillageLayout.WALL + 1,
            AREA.z0() - VillagePlacer.SKIRT, AREA.x1() + VillagePlacer.SKIRT, AREA.z1() + VillagePlacer.SKIRT);

    private final BlockState[] blocks;

    private ImportedMansion(BlockState[] blocks) {
        this.blocks = blocks;
    }

    /** Lê o formato Sponge, versão 2. */
    private static ImportedMansion load() {
        return load(Rotation.CLOCKWISE_90);
    }

    private static ImportedMansion load(Rotation rotation) {
        try (InputStream in = ImportedMansion.class.getResourceAsStream(FILE)) {
            if (in == null) {
                throw new IOException("Arquivo não encontrado: " + FILE);
            }
            CompoundTag root = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
            if (root.getShortOr("Width", (short) 0) != WIDTH || root.getShortOr("Height", (short) 0) != HEIGHT
                    || root.getShortOr("Length", (short) 0) != LENGTH) {
                throw new IOException("Tamanho inesperado em " + FILE);
            }
            CompoundTag names = root.getCompoundOrEmpty("Palette");
            BlockState[] palette = new BlockState[names.size()];
            for (String name : names.keySet()) {
                palette[names.getIntOr(name, 0)] = parse(name).rotate(rotation);
            }
            byte[] data = root.getByteArray("BlockData").orElseThrow(() -> new IOException("Sem blocos em " + FILE));
            BlockState[] blocks = new BlockState[WIDTH * HEIGHT * LENGTH];
            int at = 0;
            for (int i = 0; i < blocks.length; i++) {
                int value = 0;
                int shift = 0;
                byte part;
                do {
                    part = data[at++];
                    value |= (part & 127) << shift;
                    shift += 7;
                } while (part < 0);
                blocks[i] = palette[value];
            }
            return new ImportedMansion(blocks);
        } catch (IOException | CommandSyntaxException e) {
            throw new IllegalStateException("Não foi possível ler a mansão", e);
        }
    }

    /** O arquivo é da versão 1.20.1; depois dela a corrente passou a se chamar iron_chain. */
    private static BlockState parse(String name) throws CommandSyntaxException {
        String current = name.replaceFirst("^minecraft:chain(?=$|\\[)", "minecraft:iron_chain");
        return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK, current, false).blockState();
    }

    /** Versão sem giro no terreno já preparado da planta ampliada. */
    static void placeFacingSouth(ServerLevel level, BlockPos center) {
        var mansion = load(Rotation.NONE);
        var p = new BlockPos.MutableBlockPos();
        for (int y = 0; y < HEIGHT; y++) {
            for (int z = 0; z < LENGTH; z++) {
                for (int x = 0; x < WIDTH; x++) {
                    var state = mansion.blocks[(y * LENGTH + z) * WIDTH + x];
                    if (!state.isAir()) {
                        level.setBlock(p.setWithOffset(center, x - WIDTH / 2, y - FLOOR, z - LENGTH / 2),
                                state, VillagePlacer.FLAGS);
                    }
                }
            }
        }
    }

    /** Bloco em coordenadas da vila, com y = 0 no nível das ruas. A frente, sul no arquivo, olha para oeste. */
    private BlockState at(int x, int y, int z) {
        int layer = y + FLOOR;
        if (!AREA.contains(x, z) || layer < 0 || layer >= HEIGHT) {
            return Blocks.AIR.defaultBlockState();
        }
        int fileX = z - AREA.z0();
        int fileZ = AREA.x1() - x;
        return blocks[(layer * LENGTH + fileZ) * WIDTH + fileX];
    }

    /** A primeira camada do arquivo é a laje sob o terreno inteiro da mansão. */
    private boolean isPlot(int x, int z) {
        return !at(x, -FLOOR, z).isAir();
    }

    private static boolean isStreet(int x, int z) {
        return x >= CHANGED.x0() && x < AREA.x1() - LENGTH / 2 && Math.abs(z - VillageLayout.GATE_Z) <= 3;
    }

    /** Os chunks precisam estar gerados. Quem chama espera a luz. */
    static void build(ServerLevel level, BlockPos origin) {
        ImportedMansion mansion = load();
        int width = CHANGED.x1() - CHANGED.x0() + 1;
        int depth = CHANGED.z1() - CHANGED.z0() + 1;
        double[] distance = mansion.distances(width, depth);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int z = CHANGED.z0(); z <= CHANGED.z1(); z++) {
            for (int x = CHANGED.x0(); x <= CHANGED.x1(); x++) {
                if (VillageCanvas.octagon(x, z) <= VillageLayout.WALL) {
                    continue;
                }
                double d = distance[(z - CHANGED.z0()) * width + x - CHANGED.x0()];
                if (d == 0) {
                    mansion.column(level, origin, x, z, pos);
                } else if (d <= VillagePlacer.SKIRT) {
                    VillagePlacer.slope(level, origin, x, z, d, false, pos);
                    mansion.overhang(level, origin, x, z, pos);
                }
            }
        }
        LOGGER.info("Mansão construída em {}", origin.offset(AREA.x0(), 0, AREA.z0()));
    }

    /** Distância de cada coluna até o terreno ou a rua; zero dentro deles. */
    private double[] distances(int width, int depth) {
        double[] result = new double[width * depth];
        for (int i = 0; i < result.length; i++) {
            int x = CHANGED.x0() + i % width;
            int z = CHANGED.z0() + i / width;
            result[i] = isPlot(x, z) || isStreet(x, z) ? 0 : Double.MAX_VALUE;
        }
        // Duas passadas somando 1 na reta e raiz de 2 na diagonal bastam para uma encosta.
        for (int i = 0; i < result.length; i++) {
            relax(result, width, depth, i, -1);
        }
        for (int i = result.length - 1; i >= 0; i--) {
            relax(result, width, depth, i, 1);
        }
        return result;
    }

    private static void relax(double[] distance, int width, int depth, int i, int step) {
        int x = i % width;
        int z = i / width;
        int[][] near = {{step, 0}, {0, step}, {step, step}, {-step, step}};
        for (int[] n : near) {
            int nx = x + n[0];
            int nz = z + n[1];
            if (nx >= 0 && nz >= 0 && nx < width && nz < depth) {
                distance[i] = Math.min(distance[i], distance[nz * width + nx] + Math.hypot(n[0], n[1]));
            }
        }
    }

    private void column(ServerLevel level, BlockPos origin, int x, int z, BlockPos.MutableBlockPos pos) {
        int wx = origin.getX() + x;
        int wz = origin.getZ() + z;
        int natural = VillagePlacer.naturalGround(level, wx, wz, pos);
        int top = Math.max(level.getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz), origin.getY() + HEIGHT);
        boolean plot = isPlot(x, z);
        for (int y = top; y >= origin.getY() - FLOOR; y--) {
            int local = y - origin.getY();
            BlockState state = plot || local > 0 ? at(x, local, z)
                    : local == 0 ? VillageLayout.avenue(x, z, Math.abs(z - VillageLayout.GATE_Z) == 3).defaultBlockState()
                    : Blocks.DIRT.defaultBlockState();
            level.setBlock(pos.set(wx, y, wz), state, VillagePlacer.FLAGS);
        }
        for (int y = natural + 1; y < origin.getY() - FLOOR; y++) {
            level.setBlock(pos.set(wx, y, wz), Blocks.DIRT.defaultBlockState(), VillagePlacer.FLAGS);
        }
        VillagePlacer.fillBelow(level, wx, Math.min(natural, origin.getY() - FLOOR) - 1, wz, pos);
    }

    /** Partes do arquivo que passam da laje, como beirais. */
    private void overhang(ServerLevel level, BlockPos origin, int x, int z, BlockPos.MutableBlockPos pos) {
        for (int y = 1; y < HEIGHT; y++) {
            BlockState state = at(x, y, z);
            if (!state.isAir()) {
                level.setBlock(pos.setWithOffset(origin, x, y, z), state, VillagePlacer.FLAGS);
            }
        }
    }

    /** Põe a mansão em uma vila que já existe, a pedido do jogador. Apaga o que houver no terreno. */
    static void addToOldVillage(ServerLevel level, BlockPos origin) {
        VillagePlacer.generate(level, origin, CHANGED);
        for (ServerPlayer player : level.players()) {
            BlockPos local = player.blockPosition().subtract(origin);
            if (CHANGED.contains(local.getX(), local.getZ())) {
                player.stopRiding();
                player.teleportTo(origin.getX() + 330.5, origin.getY() + 1, origin.getZ() + VillageLayout.GATE_Z + 0.5);
            }
        }
        build(level, origin);
        VillagePlacer.finishLight(level, origin, CHANGED);
    }
}

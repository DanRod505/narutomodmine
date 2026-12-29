package com.projetoshinobi.village;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.locks.LockSupport;

import com.mojang.logging.LogUtils;
import com.projetoshinobi.npc.NinjaNpc;
import com.projetoshinobi.npc.NpcLook;
import com.projetoshinobi.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/** Escolhe um terreno, nivela e copia o desenho da vila para o mundo. */
public final class VillagePlacer {
    private static final Logger LOGGER = LogUtils.getLogger();
    static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS
            | Block.UPDATE_SKIP_ALL_SIDEEFFECTS;
    /** Largura da encosta que liga a vila ao terreno natural. */
    static final int SKIRT = 32;
    private static final VillageCanvas.Area WITH_SKIRT = VillageCanvas.Area.ALL.grow(SKIRT);
    private static final long LIGHT_TIMEOUT_NANOS = 120_000_000_000L;

    /** Marca quem trabalha na sede, para não confundir com os moradores das casas que havia no lugar dela. */
    static final String STAFF_TAG = "projetoshinobi.sede";

    private VillagePlacer() {}

    /** Procura perto do ponto dado o lugar mais plano e seco. Devolve o canto noroeste, na altura do chão. */
    public static BlockPos findSite(ServerLevel level, BlockPos near) {
        var generator = level.getChunkSource().getGenerator();
        var random = level.getChunkSource().randomState();
        int sea = level.getSeaLevel();
        double bestScore = Double.MAX_VALUE;
        BlockPos best = near;
        for (int cx = -6; cx <= 6; cx++) {
            for (int cz = -6; cz <= 6; cz++) {
                int centerX = near.getX() + cx * 144;
                int centerZ = near.getZ() + cz * 144;
                int[] heights = new int[49];
                int wet = 0;
                for (int i = 0; i < 49; i++) {
                    int x = centerX + (i % 7 - 3) * 58;
                    int z = centerZ + (i / 7 - 3) * 58;
                    heights[i] = generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random);
                    if (heights[i] < sea) {
                        wet++;
                    }
                }
                Arrays.sort(heights);
                int median = heights[24];
                double rough = 0;
                for (int h : heights) {
                    rough += Math.abs(h - median);
                }
                // O terreno da mansão, do lado de fora do portão leste, também precisa ser plano e seco.
                for (int i = 0; i < 6; i++) {
                    int h = generator.getBaseHeight(centerX + 220 + i % 2 * 70, centerZ + (i / 2 - 1) * 54 + 24,
                            Heightmap.Types.OCEAN_FLOOR_WG, level, random);
                    rough += Math.abs(h - median);
                    if (h < sea) {
                        wet++;
                    }
                }
                double score = rough / 55 + wet * 1.5 + Math.hypot(cx, cz) * 0.4;
                if (score < bestScore) {
                    bestScore = score;
                    int ground = Math.clamp(median - 1, sea + 1, level.getMaxY() - VillageCanvas.MAX_Y - 1);
                    best = new BlockPos(centerX - VillageCanvas.CENTER, ground, centerZ - VillageCanvas.CENTER);
                }
            }
        }
        return best;
    }

    private static List<ChunkPos> chunks(BlockPos origin, VillageCanvas.Area area) {
        VillageCanvas.Area wide = area.grow(16);
        return ChunkPos.rangeClosed(ChunkPos.containing(origin.offset(wide.x0(), 0, wide.z0())),
                ChunkPos.containing(origin.offset(wide.x1(), 0, wide.z1()))).toList();
    }

    static void generate(ServerLevel level, BlockPos origin, VillageCanvas.Area area) {
        chunks(origin, area).forEach(chunk -> level.getChunk(chunk.x(), chunk.z()));
    }

    public static void build(ServerLevel level, BlockPos origin) {
        long start = System.currentTimeMillis();
        LOGGER.info("Construindo a vila em {}. Isso leva alguns segundos.", origin);
        VillageCanvas canvas = VillageLayout.draw(level.getSeed());
        // Gera tudo antes de mexer: um chunk novo ainda pode plantar árvores nos vizinhos.
        generate(level, origin, WITH_SKIRT);
        generate(level, origin, ImportedMansion.CHANGED);
        LOGGER.info("Terreno gerado em {} s", (System.currentTimeMillis() - start) / 1000);
        int from = -SKIRT;
        int to = VillageCanvas.SIZE + SKIRT;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int cz = origin.getZ() + from >> 4; cz <= origin.getZ() + to >> 4; cz++) {
            for (int cx = origin.getX() + from >> 4; cx <= origin.getX() + to >> 4; cx++) {
                for (int bz = 0; bz < 16; bz++) {
                    for (int bx = 0; bx < 16; bx++) {
                        int x = (cx << 4) + bx - origin.getX();
                        int z = (cz << 4) + bz - origin.getZ();
                        double d = VillageCanvas.octagon(x, z);
                        if (d <= VillageLayout.WALL) {
                            column(level, canvas, origin, x, z, pos);
                        } else if (d <= VillageLayout.WALL + SKIRT) {
                            boolean road = Math.abs(x - VillageCanvas.CENTER) <= 3 && z > VillageCanvas.CENTER
                                    || Math.abs(z - VillageLayout.GATE_Z) <= 3;
                            slope(level, origin, x, z, d - VillageLayout.WALL, road, pos);
                        }
                    }
                }
            }
        }
        connectShapes(level, canvas, origin, VillageCanvas.Area.ALL);
        signs(level, canvas, origin, VillageCanvas.Area.ALL);
        ClanSymbol.hang(level, canvas, origin);
        VillageSymbol.hang(level, canvas, origin);
        ImportedMansion.build(level, origin);
        finishLight(level, origin, WITH_SKIRT);
        finishLight(level, origin, ImportedMansion.CHANGED);
        int people = npcs(level, canvas, origin, VillageCanvas.Area.ALL);
        LOGGER.info("Vila pronta em {} s, com {} moradores.", (System.currentTimeMillis() - start) / 1000, people);
    }

    /**
     * Espera a luz ficar pronta, porque ela é calculada em outra thread. Sem isso o jogador recebe os chunks
     * antes da hora e vê áreas pretas até reabrir o mundo. Quem já está por perto recebe os chunks de novo.
     */
    static void finishLight(ServerLevel level, BlockPos origin, VillageCanvas.Area area) {
        var chunkSource = level.getChunkSource();
        var light = chunkSource.getLightEngine();
        List<ChunkPos> chunks = chunks(origin, area);
        CompletableFuture<?> done = CompletableFuture.allOf(chunks.stream()
                .map(chunk -> light.waitForPendingTasks(chunk.x(), chunk.z())).toArray(CompletableFuture[]::new));
        long start = System.nanoTime();
        while (!done.isDone()) {
            if (System.nanoTime() - start > LIGHT_TIMEOUT_NANOS) {
                LOGGER.warn("A luz da vila não terminou a tempo; reabra o mundo se houver áreas escuras.");
                break;
            }
            light.tryScheduleUpdate();
            if (!chunkSource.pollTask()) {
                LockSupport.parkNanos(1_000_000);
            }
        }
        LOGGER.info("Luz pronta em {} ms", (System.nanoTime() - start) / 1_000_000);
        for (ChunkPos pos : chunks) {
            List<ServerPlayer> watching = chunkSource.chunkMap.getPlayers(pos, false);
            LevelChunk chunk = watching.isEmpty() ? null : chunkSource.getChunkNow(pos.x(), pos.z());
            if (chunk != null) {
                var packet = new ClientboundLevelChunkWithLightPacket(chunk, light, null, null);
                watching.forEach(player -> player.connection.send(packet));
            }
        }
    }

    private static void column(ServerLevel level, VillageCanvas canvas, BlockPos origin, int x, int z, BlockPos.MutableBlockPos pos) {
        int wx = origin.getX() + x;
        int wz = origin.getZ() + z;
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz);
        for (int y = top; y > origin.getY() + VillageCanvas.MAX_Y; y--) {
            level.setBlock(pos.set(wx, y, wz), Blocks.AIR.defaultBlockState(), FLAGS);
        }
        for (int y = VillageCanvas.MIN_Y; y <= VillageCanvas.MAX_Y; y++) {
            level.setBlock(pos.set(wx, origin.getY() + y, wz), canvas.stateAt(x, y, z), FLAGS);
        }
        fillBelow(level, wx, origin.getY() + VillageCanvas.MIN_Y - 1, wz, pos);
    }

    /** Preenche água ou vazio até achar chão firme. */
    static void fillBelow(ServerLevel level, int wx, int y, int wz, BlockPos.MutableBlockPos pos) {
        for (int i = 0; i < 48 && y > level.getMinY(); i++, y--) {
            if (level.getBlockState(pos.set(wx, y, wz)).blocksMotion()) {
                return;
            }
            level.setBlock(pos, Blocks.STONE.defaultBlockState(), FLAGS);
        }
    }

    private static boolean isGround(BlockState state) {
        return state.blocksMotion() && !state.is(BlockTags.LOGS) && !state.is(BlockTags.LEAVES);
    }

    /** Altura do chão, sem contar água e árvores. */
    static int naturalGround(ServerLevel level, int wx, int wz, BlockPos.MutableBlockPos pos) {
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz);
        while (y > level.getMinY() && !isGround(level.getBlockState(pos.set(wx, y, wz)))) {
            y--;
        }
        return y;
    }

    static void slope(ServerLevel level, BlockPos origin, int x, int z, double distance, boolean road, BlockPos.MutableBlockPos pos) {
        int wx = origin.getX() + x;
        int wz = origin.getZ() + z;
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz);
        int natural = naturalGround(level, wx, wz, pos);
        double t = Math.min(1, distance / SKIRT);
        t = t * t * (3 - 2 * t);
        int target = (int) Math.round(origin.getY() + (natural - origin.getY()) * t);
        BlockState surface = level.getBlockState(pos.set(wx, natural, wz));
        for (int y = Math.max(top, target); y > target; y--) {
            BlockState current = level.getBlockState(pos.set(wx, y, wz));
            if (!current.isAir() && (y <= natural || current.getFluidState().isEmpty())) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS);
            }
        }
        for (int y = natural; y < target; y++) {
            level.setBlock(pos.set(wx, y, wz), Blocks.DIRT.defaultBlockState(), FLAGS);
        }
        boolean dirt = surface.is(BlockTags.DIRT) || surface.is(Blocks.GRASS_BLOCK) || surface.is(BlockTags.BASE_STONE_OVERWORLD);
        boolean submerged = target < level.getSeaLevel() - 1;
        BlockState cover = road && !submerged ? Blocks.DIRT_PATH.defaultBlockState()
                : submerged ? Blocks.SAND.defaultBlockState()
                : dirt ? Blocks.GRASS_BLOCK.defaultBlockState() : surface;
        level.setBlock(pos.set(wx, target, wz), cover, FLAGS);
        fillBelow(level, wx, target - 1, wz, pos);
    }

    /** Cercas, painéis de vidro, muros e quinas de telhado se encaixam nos vizinhos. */
    private static void connectShapes(ServerLevel level, VillageCanvas canvas, BlockPos origin, VillageCanvas.Area area) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = 0; y <= VillageCanvas.MAX_Y; y++) {
            for (int z = area.z0(); z <= area.z1(); z++) {
                for (int x = area.x0(); x <= area.x1(); x++) {
                    BlockState state = canvas.get(x, y, z);
                    if (state != null && (state.getBlock() instanceof CrossCollisionBlock
                            || state.getBlock() instanceof WallBlock || state.getBlock() instanceof StairBlock)) {
                        pos.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
                        level.setBlock(pos, Block.updateFromNeighbourShapes(state, level, pos), FLAGS);
                    }
                }
            }
        }
    }

    private static void signs(ServerLevel level, VillageCanvas canvas, BlockPos origin, VillageCanvas.Area area) {
        for (VillageCanvas.SignSpot spot : canvas.signs) {
            if (area.contains(spot.x(), spot.z()) && level.getBlockEntity(origin.offset(spot.x(), spot.y(), spot.z())) instanceof SignBlockEntity sign) {
                SignText text = new SignText().setHasGlowingText(true).setColor(net.minecraft.world.item.DyeColor.ORANGE);
                for (int i = 0; i < spot.lines().length; i++) {
                    if (!spot.lines()[i].isEmpty()) {
                        text = text.setMessage(i, Component.translatable(spot.lines()[i]));
                    }
                }
                sign.setText(text, true);
                sign.setWaxed(true);
            }
        }
    }

    /** Pendura os quadros da área pedida. */
    static void paintings(ServerLevel level, VillageCanvas canvas, BlockPos origin, VillageCanvas.Area area) {
        var variants = level.registryAccess().lookupOrThrow(Registries.PAINTING_VARIANT);
        for (VillageCanvas.PaintingSpot spot : canvas.paintings) {
            if (!area.contains(spot.x(), spot.z())) {
                continue;
            }
            BlockPos pos = origin.offset(spot.x(), spot.y(), spot.z());
            Painting painting = new Painting(level, pos, spot.facing(), variants.getOrThrow(spot.variant()));
            if (!painting.survives() || !level.addFreshEntity(painting)) {
                LOGGER.warn("Sem lugar para o quadro {} em {}", spot.variant().identifier(), pos);
            }
        }
    }

    /** Copia só uma parte do desenho para uma vila que já existe. */
    static void buildArea(ServerLevel level, VillageCanvas canvas, BlockPos origin, VillageCanvas.Area area) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int z = area.z0(); z <= area.z1(); z++) {
            for (int x = area.x0(); x <= area.x1(); x++) {
                for (int y = VillageCanvas.MIN_Y; y <= VillageCanvas.MAX_Y; y++) {
                    level.setBlock(pos.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z),
                            canvas.stateAt(x, y, z), FLAGS);
                }
            }
        }
        connectShapes(level, canvas, origin, area);
        signs(level, canvas, origin, area);
        paintings(level, canvas, origin, area);
        VillageSymbol.hang(level, canvas, origin);
        npcs(level, canvas, origin, area);
    }

    private static int npcs(ServerLevel level, VillageCanvas canvas, BlockPos origin, VillageCanvas.Area area) {
        int count = 0;
        for (VillageCanvas.NpcSpot spot : canvas.npcs) {
            if (!area.contains(spot.x(), spot.z())) {
                continue;
            }
            NinjaNpc npc = resident(level, origin.offset(spot.x(), spot.y(), spot.z()), spot.look(), spot.nameKey(), spot.radius());
            if (npc == null) {
                continue;
            }
            if (VillageLayout.HEADQUARTERS.contains(spot.x(), spot.z())) {
                npc.addTag(STAFF_TAG);
            }
            if (level.addFreshEntity(npc)) {
                count++;
            }
        }
        return count;
    }

    /** Prepara um morador perto do ponto pedido, sem pôr no mundo. Devolve nulo se não houver onde pisar. */
    static @Nullable NinjaNpc resident(ServerLevel level, BlockPos wanted, NpcLook look, @Nullable String nameKey, int radius) {
        BlockPos place = standingSpot(level, wanted);
        NinjaNpc npc = place == null ? null : ModEntities.NINJA_NPC.get().create(level, EntitySpawnReason.STRUCTURE);
        if (npc == null) {
            LOGGER.warn("Sem lugar para o NPC {} em {}", look, wanted);
            return null;
        }
        npc.setLook(look);
        npc.snapTo(place.getX() + 0.5, place.getY(), place.getZ() + 0.5, level.getRandom().nextFloat() * 360, 0);
        npc.setHomeTo(place, radius);
        npc.setPersistenceRequired();
        npc.setCustomName(Component.translatable(nameKey != null ? nameKey : look.roleKey()));
        return npc;
    }

    private static @Nullable BlockPos standingSpot(ServerLevel level, BlockPos wanted) {
        for (BlockPos p : BlockPos.withinManhattan(wanted, 3, 1, 3)) {
            boolean open = level.getBlockState(p).is(BlockTags.WOOL_CARPETS)
                    || level.getBlockState(p).getCollisionShape(level, p).isEmpty();
            if (open && level.getFluidState(p).isEmpty()
                    && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()
                    && level.getBlockState(p.below()).blocksMotion()) {
                return p.immutable();
            }
        }
        return null;
    }
}

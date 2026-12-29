package com.projetoshinobi.block;

import java.util.ArrayDeque;
import java.util.Queue;

import com.projetoshinobi.ProjetoShinobi;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Encosta as peças que já estavam no mundo antes de saberem descer. Um pedaço do mapa que tem alguma delas entra na fila
 * ao ser carregado e é acertado logo depois, quando já se pode olhar os vizinhos.
 */
@EventBusSubscriber(modid = ProjetoShinobi.MOD_ID)
final class ChunkSettler {
    private static final int PER_TICK = 4;
    private static final Queue<Waiting> QUEUE = new ArrayDeque<>();

    private ChunkSettler() {}

    private record Waiting(ServerLevel level, ChunkPos pos) {}

    private static boolean ours(BlockState state) {
        return state.getBlock() instanceof Support.Resting || state.getBlock() instanceof TableBlock;
    }

    @SubscribeEvent
    static void onLoad(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level) {
            for (LevelChunkSection section : event.getChunk().getSections()) {
                if (!section.hasOnlyAir() && section.maybeHas(ChunkSettler::ours)) {
                    QUEUE.add(new Waiting(level, event.getChunk().getPos()));
                    return;
                }
            }
        }
    }

    @SubscribeEvent
    static void onTick(ServerTickEvent.Post event) {
        for (int i = 0; i < PER_TICK && !QUEUE.isEmpty(); i++) {
            Waiting next = QUEUE.remove();
            LevelChunk chunk = next.level.getChunkSource().getChunkNow(next.pos.x(), next.pos.z());
            if (chunk != null) {
                settle(next.level, chunk);
            }
        }
    }

    @SubscribeEvent
    static void onStop(ServerStoppedEvent event) {
        QUEUE.clear();
    }

    private static void settle(ServerLevel level, LevelChunk chunk) {
        for (int i = 0; i < chunk.getSections().length; i++) {
            LevelChunkSection section = chunk.getSection(i);
            if (section.hasOnlyAir() || !section.maybeHas(ChunkSettler::ours)) {
                continue;
            }
            BlockPos corner = SectionPos.of(chunk.getPos(), chunk.getSectionYFromSectionIndex(i)).origin();
            for (BlockPos pos : BlockPos.betweenClosed(corner, corner.offset(15, 15, 15))) {
                BlockState state = chunk.getBlockState(pos);
                if (!ours(state)) {
                    continue;
                }
                BlockState settled = Support.settle(state, level, pos);
                if (state.getBlock() instanceof TableBlock table) {
                    for (Direction side : Direction.Plane.HORIZONTAL) {
                        BlockPos other = pos.relative(side);
                        if (level.isLoaded(other)) {
                            settled = table.joined(settled, side, level.getBlockState(other));
                        }
                    }
                }
                if (settled != state) {
                    level.setBlock(pos.immutable(), settled, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
            }
        }
    }
}

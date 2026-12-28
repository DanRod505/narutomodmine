package com.projetoshinobi.village;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.logging.LogUtils;
import com.projetoshinobi.ProjetoShinobi;
import com.projetoshinobi.npc.NinjaNpc;
import com.projetoshinobi.npc.NpcLook;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

/**
 * Leva a sede administrativa para uma vila feita antes dela. O terreno tinha casas da própria vila, então só troca
 * se tudo ali ainda estiver como a vila foi criada. Com qualquer mudança do jogador, não mexe em nada e avisa.
 */
@EventBusSubscriber(modid = ProjetoShinobi.MOD_ID)
final class OldVillageHeadquarters {
    private static final Logger LOGGER = LogUtils.getLogger();
    /** Distância até onde sobram copas de árvores cortadas na borda do terreno. */
    private static final int LEAF_REACH = 5;

    /** Desenho da vila com a sede, enquanto se espera o terreno e quem está nele carregarem. */
    private static VillageCanvas planned;
    private static boolean forced;

    private OldVillageHeadquarters() {}

    /** Pedido do jogador: constrói mesmo que o terreno tenha mudado. */
    static void force() {
        forced = true;
    }

    @SubscribeEvent
    static void onServerStopped(ServerStoppedEvent event) {
        planned = null;
        forced = false;
    }

    @SubscribeEvent
    static void onServerTick(ServerTickEvent.Post event) {
        ServerLevel level = event.getServer().overworld();
        VillageData data = VillageData.get(level);
        // Espera alguém entrar, para o aviso ser visto.
        if (!data.waitsForHeadquarters() && !forced || event.getServer().getPlayerList().getPlayers().isEmpty()) {
            return;
        }
        BlockPos origin = data.origin().orElseThrow();
        if (planned == null) {
            planned = VillageLayout.drawWithoutTrees(level.getSeed());
            forceChunks(level, origin, true);
        }
        VillageCanvas.Area area = planned.headquarters;
        if (!chunks(origin, area).stream().allMatch(chunk -> level.areEntitiesLoaded(chunk.pack()))) {
            return;
        }
        boolean build = forced || untouched(level, origin, area);
        if (build) {
            replace(level, origin, area);
        }
        data.markHeadquarters(build);
        forceChunks(level, origin, false);
        planned = null;
        forced = false;
        event.getServer().getPlayerList().broadcastSystemMessage(Component.translatable(build
                ? "comando.projetoshinobi.sede_pronta" : "comando.projetoshinobi.sede_recusada",
                Component.translatable(Names.HEADQUARTERS)), false);
        LOGGER.info("Sede administrativa em vila antiga: {}", build ? "construída" : "terreno mexido, nada mudou");
    }

    private static List<ChunkPos> chunks(BlockPos origin, VillageCanvas.Area area) {
        VillageCanvas.Area wide = area.grow(LEAF_REACH);
        return ChunkPos.rangeClosed(ChunkPos.containing(origin.offset(wide.x0(), 0, wide.z0())),
                ChunkPos.containing(origin.offset(wide.x1(), 0, wide.z1()))).toList();
    }

    private static void forceChunks(ServerLevel level, BlockPos origin, boolean on) {
        for (ChunkPos chunk : chunks(origin, planned.headquarters)) {
            level.setChunkForced(chunk.x(), chunk.z(), on);
        }
    }

    // ---------------------------------------------------------------- conferência

    private static boolean untouched(ServerLevel level, BlockPos origin, VillageCanvas.Area area) {
        AABB box = box(origin, area);
        for (Entity entity : level.getEntities((Entity) null, box, e -> e instanceof HangingEntity || e instanceof ArmorStand
                || e instanceof OwnableEntity pet && pet.getOwnerReference() != null)) {
            LOGGER.info("Terreno da sede em uso: {} em {}", entity.getType(), entity.blockPosition());
            return false;
        }
        // O portal da aurora mudou o sorteio das árvores na versão 0.1.6.
        return matches(level, origin, area, VillageLayout.draw(level.getSeed(), false, true))
                || matches(level, origin, area, VillageLayout.draw(level.getSeed(), false, false));
    }

    private static AABB box(BlockPos origin, VillageCanvas.Area area) {
        return new AABB(origin.getX() + area.x0(), origin.getY() + VillageCanvas.MIN_Y, origin.getZ() + area.z0(),
                origin.getX() + area.x1() + 1, origin.getY() + VillageCanvas.MAX_Y + 1, origin.getZ() + area.z1() + 1);
    }

    private static boolean matches(ServerLevel level, BlockPos origin, VillageCanvas.Area area, VillageCanvas old) {
        for (int z = area.z0(); z <= area.z1(); z++) {
            for (int x = area.x0(); x <= area.x1(); x++) {
                for (int y = VillageCanvas.MIN_Y; y <= VillageCanvas.MAX_Y; y++) {
                    BlockPos pos = origin.offset(x, y, z);
                    BlockState current = level.getBlockState(pos);
                    if (!same(old.stateAt(x, y, z), current)
                            || level.getBlockEntity(pos) instanceof Container container && !container.isEmpty()) {
                        LOGGER.info("Terreno da sede diferente em {}: {}", pos, current);
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /** Aceita o que muda sozinho: planta que nasce ou some, neve, e grama que vira terra ou o contrário. */
    private static boolean same(BlockState expected, BlockState current) {
        return expected.is(current.getBlock()) || isWild(expected) && isWild(current) || isSoil(expected) && isSoil(current);
    }

    private static boolean isWild(BlockState state) {
        return state.isAir() || state.canBeReplaced() && state.getFluidState().isEmpty() && !state.is(BlockTags.FIRE)
                || state.getBlock() instanceof VegetationBlock;
    }

    private static boolean isSoil(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT_PATH);
    }

    // ---------------------------------------------------------------- troca

    private static void replace(ServerLevel level, BlockPos origin, VillageCanvas.Area area) {
        AABB box = box(origin, area);
        for (NinjaNpc npc : level.getEntitiesOfClass(NinjaNpc.class, box.inflate(32), npc -> lostItsPlace(level, npc))) {
            npc.discard();
        }
        for (ServerPlayer player : level.getPlayers(player -> box.intersects(player.getBoundingBox()))) {
            BlockPos street = origin.offset((area.x0() + area.x1()) / 2, 1, VillageLayout.GATE_Z);
            player.teleportTo(street.getX() + 0.5, street.getY(), street.getZ() + 0.5);
        }
        Map<BlockPos, BlockState> canopies = canopies(level, origin, area);
        VillagePlacer.buildArea(level, planned, origin, area);
        canopies.forEach((pos, leaves) -> level.setBlock(pos, leaves, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
        trimLeaves(level, origin, area);
    }

    /** Folhas dentro do terreno que são de árvores plantadas fora dele, onde a sede não ocupa o lugar. */
    private static Map<BlockPos, BlockState> canopies(ServerLevel level, BlockPos origin, VillageCanvas.Area area) {
        Map<BlockPos, BlockState> found = new HashMap<>();
        VillageCanvas.Area inner = area.grow(-LEAF_REACH);
        for (int z = area.z0(); z <= area.z1(); z++) {
            for (int x = area.x0(); x <= area.x1(); x++) {
                for (int y = 1; y < 14 && !inner.contains(x, z); y++) {
                    BlockPos pos = origin.offset(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (state.is(BlockTags.LEAVES) && planned.get(x, y, z) == null
                            && BlockPos.betweenClosedStream(pos.offset(-4, -3, -4), pos.offset(4, 3, 4))
                            .anyMatch(p -> !area.contains(p.getX() - origin.getX(), p.getZ() - origin.getZ())
                                    && level.getBlockState(p).is(BlockTags.LOGS))) {
                        found.put(pos, state);
                    }
                }
            }
        }
        return found;
    }

    /** Tira as folhas que ficaram soltas do lado de fora, de árvores que estavam no terreno. */
    private static void trimLeaves(ServerLevel level, BlockPos origin, VillageCanvas.Area area) {
        VillageCanvas.Area wide = area.grow(LEAF_REACH);
        for (int z = wide.z0(); z <= wide.z1(); z++) {
            for (int x = wide.x0(); x <= wide.x1(); x++) {
                if (area.contains(x, z)) {
                    continue;
                }
                for (int y = 1; y < 14; y++) {
                    BlockPos pos = origin.offset(x, y, z);
                    if (level.getBlockState(pos).is(BlockTags.LEAVES) && BlockPos.betweenClosedStream(
                            pos.offset(-4, -3, -4), pos.offset(4, 3, 4)).noneMatch(p -> level.getBlockState(p).is(BlockTags.LOGS))) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    }
                }
            }
        }
    }

    /** Moradores das casas que saíram, e a liderança que ainda está no castelo. */
    private static boolean lostItsPlace(ServerLevel level, NinjaNpc npc) {
        BlockPos home = npc.getHomePosition().subtract(VillageData.get(level).origin().orElseThrow());
        boolean inside = VillageLayout.HEADQUARTERS.grow(1).contains(home.getX(), home.getZ());
        return npc.getLook() == NpcLook.LEADER ? !inside : inside && !npc.entityTags().contains(VillagePlacer.STAFF_TAG);
    }

    /** Quem estava longe durante a troca é dispensado quando o lugar em que parou é carregado. */
    @SubscribeEvent
    static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() && event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof NinjaNpc npc
                && level == level.getServer().overworld() && VillageData.get(level).hasHeadquarters()
                && VillageData.get(level).origin().isPresent() && lostItsPlace(level, npc)) {
            event.setCanceled(true);
        }
    }
}

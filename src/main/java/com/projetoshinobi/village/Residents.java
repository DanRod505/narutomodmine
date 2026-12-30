package com.projetoshinobi.village;

import java.util.List;

import com.mojang.logging.LogUtils;
import com.projetoshinobi.ProjetoShinobi;
import com.projetoshinobi.npc.NinjaNpc;
import com.projetoshinobi.npc.NpcLook;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Moradores com nome próprio na planta V2. Coordenadas a partir de {@link NorthAxis#BASE}. */
@EventBusSubscriber(modid = ProjetoShinobi.MOD_ID)
final class Residents {
    /** Pontos nas ruas de Streets, um para cada ninja, na ordem de {@link NpcLook#NINJAS}. */
    private static final int[][] STREET = {
            {12, 103}, {-30, 109}, {55, 101}, {-76, 91}, {99, 65}, {-105, 65}, {0, 88}, {111, 25}};

    /** Quem chegou depois da primeira leva. A direção é o lado para onde a pessoa olha ao aparecer. */
    private record Newcomer(NpcLook look, String name, int x, int y, int z, int radius, float yaw) {}

    /** Mundos V2 já criados também recebem estes, uma vez, quando o lugar é carregado. */
    private static final List<Newcomer> NEWCOMERS = List.of(
            // M10, entre a mesa e a cadeira, de frente para a porta.
            new Newcomer(NpcLook.TSUNADE, Names.TSUNADE, 11, 29, 29, 1, 90),
            // A04, no meio do tatame, de frente para a entrada.
            new Newcomer(NpcLook.ROCK_LEE, Names.ROCK_LEE, -91, 1, 29, 4, 90));

    private final ServerLevel level;
    private int count;

    private Residents(ServerLevel level) {
        this.level = level;
    }

    static int settle(ServerLevel level) {
        Residents residents = new Residents(level);
        residents.add(-20, 123, NpcLook.TEUCHI, Names.TEUCHI, 1);
        residents.add(-129, -27, NpcLook.IRUKA, Names.IRUKA, 3);
        residents.add(6, 135, NpcLook.IZUMO, Names.IZUMO, 4);
        for (int i = 0; i < STREET.length; i++) {
            NpcLook ninja = NpcLook.NINJAS.get(i);
            residents.add(STREET[i][0], STREET[i][1], ninja, Names.ninja(ninja), 16);
        }
        for (Newcomer newcomer : NEWCOMERS) {
            if (welcome(level, newcomer)) {
                residents.count++;
            }
        }
        return residents.count;
    }

    private void add(int x, int z, NpcLook look, String name, int radius) {
        NinjaNpc npc = VillagePlacer.resident(level, NorthAxis.BASE.offset(x, 1, z), look, name, radius);
        if (npc != null && level.addFreshEntity(npc)) {
            count++;
        }
    }

    /** Só acrescenta a pessoa. Nenhum bloco muda, e quem for removido depois não volta. */
    private static boolean welcome(ServerLevel level, Newcomer who) {
        NinjaNpc npc = VillagePlacer.resident(level, NorthAxis.BASE.offset(who.x, who.y, who.z), who.look, who.name, who.radius);
        if (npc == null) {
            return false;
        }
        npc.setYRot(who.yaw);
        npc.setYBodyRot(who.yaw);
        npc.setYHeadRot(who.yaw);
        if (!level.addFreshEntity(npc)) {
            return false;
        }
        VillageData.get(level).markResident(who.look.getSerializedName());
        return true;
    }

    @SubscribeEvent
    static void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 100 != 0) {
            return;
        }
        ServerLevel level = event.getServer().overworld();
        VillageData data = VillageData.get(level);
        if (!data.isNorthAxis()) {
            return;
        }
        for (Newcomer who : NEWCOMERS) {
            BlockPos place = NorthAxis.BASE.offset(who.x, who.y, who.z);
            if (!data.hasResident(who.look.getSerializedName()) && level.isLoaded(place)
                    && level.areEntitiesLoaded(ChunkPos.pack(place))
                    && VillagePlacer.standingSpot(level, place) != null && welcome(level, who)) {
                LogUtils.getLogger().info("Planta V2: {} chegou à vila", who.look.getSerializedName());
            }
        }
    }
}

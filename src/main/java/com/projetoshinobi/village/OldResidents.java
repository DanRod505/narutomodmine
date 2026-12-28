package com.projetoshinobi.village;

import com.projetoshinobi.ProjetoShinobi;
import com.projetoshinobi.npc.NinjaNpc;
import com.projetoshinobi.npc.NpcLook;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * Mundos criados até a versão 0.1.1: o cozinheiro, o professor da academia e um guarda do portão principal
 * viram Teuchi, Iruka e Izumo quando são carregados do save.
 * Os primeiros guardas de rua a carregar viram os ninjas com nome próprio.
 * A 0.1.2 chamava o Teuchi por outro nome, e ele também é trocado.
 */
@EventBusSubscriber(modid = ProjetoShinobi.MOD_ID)
final class OldResidents {
    private OldResidents() {}

    @SubscribeEvent
    static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!event.loadedFromDisk() || !(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof NinjaNpc npc)) {
            return;
        }
        String name = nameKey(npc);
        if (Names.OLD_COOK.equals(name) || Names.OLD_RAMEN_OWNER.equals(name)) {
            become(npc, NpcLook.TEUCHI, Names.TEUCHI);
        } else if (Names.OLD_SENSEI.equals(name)) {
            become(npc, NpcLook.IRUKA, Names.IRUKA);
        } else if (npc.getLook() == NpcLook.GUARD_B && keepsMainGate(level, npc)) {
            become(npc, NpcLook.IZUMO, Names.IZUMO);
        } else if (npc.getLook().isGuard() && npc.getHomeRadius() == VillageLayout.WALKER_RADIUS) {
            VillageData data = VillageData.get(level);
            if (data.origin().isPresent() && data.ninjas() < NpcLook.NINJAS.size()) {
                NpcLook ninja = NpcLook.NINJAS.get(data.ninjas());
                become(npc, ninja, Names.ninja(ninja));
                data.setNinjas(data.ninjas() + 1);
            }
        }
    }

    private static void become(NinjaNpc npc, NpcLook look, String nameKey) {
        npc.setLook(look);
        npc.setCustomName(Component.translatable(nameKey));
    }

    private static String nameKey(NinjaNpc npc) {
        return npc.getCustomName() != null && npc.getCustomName().getContents() instanceof TranslatableContents contents
                ? contents.getKey() : "";
    }

    /** O raio 2 separa quem tem posto fixo de quem só passa pela rua. */
    private static boolean keepsMainGate(ServerLevel level, NinjaNpc npc) {
        BlockPos origin = VillageData.get(level).origin().orElse(null);
        return origin != null && npc.getHomeRadius() == 2 && npc.getHomePosition()
                .distManhattan(origin.offset(VillageLayout.GATE_POST_X, 1, VillageLayout.GATE_POST_Z)) <= 7;
    }
}

package com.projetoshinobi.client;

import com.projetoshinobi.ProjetoShinobi;
import com.projetoshinobi.registry.ModEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = ProjetoShinobi.MOD_ID, value = Dist.CLIENT)
public final class ProjetoShinobiClient {
    private ProjetoShinobiClient() {}

    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.NINJA_NPC.get(), NinjaNpcRenderer::new);
    }

    @SubscribeEvent
    static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(NinjaNpcModel.LAYER, NinjaNpcModel::createLayer);
        event.registerLayerDefinition(NinjaNpcModel.PLAYER_SKIN_LAYER, NinjaNpcModel::createPlayerSkinLayer);
    }
}

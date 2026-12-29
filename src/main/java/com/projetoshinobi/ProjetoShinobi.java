package com.projetoshinobi;

import com.projetoshinobi.registry.ModBlocks;
import com.projetoshinobi.registry.ModEntities;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(ProjetoShinobi.MOD_ID)
public class ProjetoShinobi {
    public static final String MOD_ID = "projetoshinobi";

    public ProjetoShinobi(IEventBus modBus) {
        ModBlocks.register(modBus);
        ModEntities.register(modBus);
    }
}

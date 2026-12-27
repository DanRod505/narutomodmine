package com.projetoshinobi.registry;

import java.util.function.Supplier;

import com.projetoshinobi.ProjetoShinobi;
import com.projetoshinobi.npc.NinjaNpc;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    private static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(ProjetoShinobi.MOD_ID);

    public static final Supplier<EntityType<NinjaNpc>> NINJA_NPC = ENTITIES.registerEntityType(
            "ninja_npc", NinjaNpc::new, MobCategory.MISC,
            builder -> builder.sized(0.6F, 1.9F).eyeHeight(1.62F).clientTrackingRange(8));

    private ModEntities() {}

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        bus.addListener(EntityAttributeCreationEvent.class,
                event -> event.put(NINJA_NPC.get(), NinjaNpc.createAttributes().build()));
    }
}

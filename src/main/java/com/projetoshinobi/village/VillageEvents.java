package com.projetoshinobi.village;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.projetoshinobi.ProjetoShinobi;
import com.projetoshinobi.npc.NpcLook;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.LevelData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = ProjetoShinobi.MOD_ID)
public final class VillageEvents {
    private VillageEvents() {}

    /** Mundo novo: ergue a vila da planta V2 no Mundo Ninja, ou a vila anterior nos outros tipos, antes de o jogador entrar. Vila antiga: recebe o símbolo do clã, uma vez. */
    @SubscribeEvent
    static void onServerStarted(ServerStartedEvent event) {
        ServerLevel level = event.getServer().overworld();
        VillageData data = VillageData.get(level);
        if (data.origin().isPresent()) {
            if (!data.hasClanSymbol()) {
                ClanSymbol.addToOldVillage(level, data.origin().get());
                data.markClanSymbol();
            }
        } else if (level.getGameTime() == 0) {
            if (NinjaWorld.matches(level)) {
                NorthAxis.build(level);
                data.markNorthAxis();
                data.setNinjas(NpcLook.NINJAS.size());
                level.setRespawnData(LevelData.RespawnData.of(level.dimension(), NorthAxis.SPAWN, 180, 0));
                level.getGameRules().set(GameRules.RESPAWN_RADIUS, 0, level.getServer());
            } else {
                create(level, VillagePlacer.findSite(level, level.getRespawnData().pos()));
            }
        }
    }

    private static void create(ServerLevel level, BlockPos origin) {
        VillageData data = VillageData.get(level);
        VillagePlacer.build(level, origin);
        data.setOrigin(origin);
        data.setNinjas(NpcLook.NINJAS.size());
        data.markClanSymbol();
        data.markHeadquarters(true);
        data.markMansion();
        level.setRespawnData(LevelData.RespawnData.of(level.dimension(), data.spawn().orElseThrow(), 180, 0));
        level.getGameRules().set(GameRules.RESPAWN_RADIUS, 0, level.getServer());
    }

    @SubscribeEvent
    static void onRegisterCommands(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> vila = Commands.literal("vila")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("ir").executes(context -> {
                    CommandSourceStack source = context.getSource();
                    ServerLevel level = source.getServer().overworld();
                    BlockPos spawn = VillageData.get(level).spawn().orElse(null);
                    if (spawn == null) {
                        source.sendFailure(Component.translatable("comando.projetoshinobi.sem_vila"));
                        return 0;
                    }
                    ServerPlayer player = source.getPlayerOrException();
                    player.teleportTo(level, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5,
                            java.util.Set.of(), 180, 0, true);
                    return 1;
                }))
                .then(Commands.literal("construir").executes(context -> {
                    CommandSourceStack source = context.getSource();
                    ServerLevel level = source.getServer().overworld();
                    if (VillageData.get(level).origin().isPresent()) {
                        source.sendFailure(Component.translatable("comando.projetoshinobi.ja_existe"));
                        return 0;
                    }
                    create(level, VillagePlacer.findSite(level, BlockPos.containing(source.getPosition())));
                    source.sendSuccess(() -> Component.translatable("comando.projetoshinobi.pronta",
                            Component.translatable(Names.VILLAGE)), true);
                    return 1;
                }));
        vila.then(Commands.literal("sede")
                .executes(context -> {
                    context.getSource().sendSuccess(() -> Component.translatable("comando.projetoshinobi.sede_aviso"), false);
                    return 1;
                })
                .then(Commands.literal("confirmar").executes(context -> {
                    ServerLevel level = context.getSource().getServer().overworld();
                    VillageData data = VillageData.get(level);
                    if (data.origin().isEmpty() || data.hasHeadquarters() || data.isNorthAxis()) {
                        context.getSource().sendFailure(Component.translatable(data.origin().isEmpty()
                                ? "comando.projetoshinobi.sem_vila" : "comando.projetoshinobi.sede_existe"));
                        return 0;
                    }
                    OldVillageHeadquarters.force();
                    return 1;
                })));
        vila.then(Commands.literal("mansao")
                .executes(context -> mansion(context.getSource(), false))
                .then(Commands.literal("confirmar").executes(context -> mansion(context.getSource(), true))));
        vila.then(Commands.literal("placas")
                .executes(context -> RoomSigns.command(context.getSource(), false))
                .then(Commands.literal("confirmar").executes(context -> RoomSigns.command(context.getSource(), true))));
        vila.then(Commands.literal("interiores")
                .executes(context -> Interiors.command(context.getSource(), false))
                .then(Commands.literal("confirmar").executes(context -> Interiors.command(context.getSource(), true))));
        event.getDispatcher().register(vila);
    }

    /** Sem confirmação, só explica onde a mansão fica e o que ela apaga. */
    private static int mansion(CommandSourceStack source, boolean confirmed) {
        ServerLevel level = source.getServer().overworld();
        VillageData data = VillageData.get(level);
        if (data.origin().isEmpty() || data.hasMansion()) {
            source.sendFailure(Component.translatable(data.origin().isEmpty()
                    ? "comando.projetoshinobi.sem_vila" : "comando.projetoshinobi.mansao_existe"));
            return 0;
        }
        BlockPos origin = data.origin().get();
        if (confirmed) {
            ImportedMansion.addToOldVillage(level, origin);
            data.markMansion();
            source.sendSuccess(() -> Component.translatable("comando.projetoshinobi.mansao_pronta"), true);
        } else {
            VillageCanvas.Area area = ImportedMansion.CHANGED;
            source.sendSuccess(() -> Component.translatable("comando.projetoshinobi.mansao_aviso",
                    origin.getX() + area.x0(), origin.getX() + area.x1(),
                    origin.getZ() + area.z0(), origin.getZ() + area.z1()), false);
        }
        return 1;
    }

    /** Monstros não nascem sozinhos dentro da muralha nem no terreno da mansão. */
    @SubscribeEvent
    static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        if (event.getSpawnType() == EntitySpawnReason.NATURAL
                && event.getEntity().getType().getCategory() == MobCategory.MONSTER
                && event.getLevel().getLevel() instanceof ServerLevel level
                && level.dimension() == net.minecraft.world.level.Level.OVERWORLD
                && VillageData.get(level).contains(BlockPos.containing(event.getX(), event.getY(), event.getZ()))) {
            event.setSpawnCancelled(true);
        }
    }

    /** As águas termais curam devagar. */
    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 40 == 0 && player.isInWater()
                && player.level().dimension() == net.minecraft.world.level.Level.OVERWORLD
                && VillageData.get(player.level()).inHotSprings(player.blockPosition())) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, true, false, true));
        }
    }
}

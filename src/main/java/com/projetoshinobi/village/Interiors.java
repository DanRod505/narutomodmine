package com.projetoshinobi.village;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.zip.GZIPInputStream;

import com.mojang.logging.LogUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Mobília e luz da mansão e da Academia. O desenho é feito em um rascunho e comparado com a construção original; no mundo
 * só muda o bloco que ainda está como a construção, ou uma versão anterior da mobília, deixou. Assim serve para mundos
 * novos e para os que já existem.
 */
final class Interiors {
    /** O que cada versão já publicada pôs no mundo. Ao publicar outra mobília, guarde a lista dela aqui também. */
    private static final String[] RELEASED = {"0.1.15", "0.1.16", "0.1.18", "0.1.19", "0.1.20", "0.1.21", "0.1.22"};

    private Interiors() {}

    record Result(int changed, int kept, int art) {}

    static void decorate(NorthAxis draft) {
        MansionInterior.decorate(draft);
        AcademyInterior.decorate(draft);
        MansionAccess.build(draft);
        Decorator.settle(draft.blocks());
    }

    static Result apply(ServerLevel level, boolean install) {
        NorthAxis draft = NorthAxis.draft(level);
        Map<BlockPos, BlockState> before = new HashMap<>(draft.blocks());
        decorate(draft);
        BlockState air = Blocks.AIR.defaultBlockState();
        Set<BlockPos> hanging = new HashSet<>();
        for (HangingEntity entity : level.getEntitiesOfClass(HangingEntity.class, new AABB(NorthAxis.BASE).inflate(170, 60, 80))) {
            if (entity instanceof ItemFrame frame && Plaques.oldDeskTile(level, frame)) {
                if (install) frame.discard();
            } else {
                hanging.add(entity.getPos());
                hanging.add(entity.getPos().relative(entity.getDirection().getOpposite()));
            }
        }
        Map<BlockPos, Set<Block>> released = released();
        Set<BlockPos> all = new HashSet<>(draft.blocks().keySet());
        all.addAll(released.keySet());
        int changed = 0;
        int kept = 0;
        for (BlockPos pos : all) {
            BlockState state = draft.blocks().getOrDefault(pos, air);
            BlockState old = before.getOrDefault(pos, air);
            Set<Block> earlier = released.getOrDefault(pos, Set.of());
            BlockState current;
            if (state.equals(old) && earlier.isEmpty() || (current = level.getBlockState(pos)).equals(state)) {
                continue;
            }
            // Abrir as portas do gabinete não é uma alteração a ser desfeita.
            if (state.is(Blocks.DARK_OAK_DOOR) && current.is(Blocks.DARK_OAK_DOOR)) continue;
            boolean filled = level.getBlockEntity(pos) instanceof Container box && !box.isEmpty();
            if (!current.equals(old) && !earlier.contains(current.getBlock()) || filled || hanging.contains(pos)) {
                kept++;
                continue;
            }
            changed++;
            if (install) {
                level.setBlock(pos, state, VillagePlacer.FLAGS);
            }
        }
        LogUtils.getLogger().info("Interiores: {} blocos novos, {} mantidos como estavam", changed, kept);
        return new Result(changed, kept, MansionArt.apply(level, install));
    }

    private static Map<BlockPos, Set<Block>> released() {
        Map<BlockPos, Set<Block>> blocks = new HashMap<>();
        for (String version : RELEASED) {
            String path = "/data/projetoshinobi/interiores/" + version + ".gz";
            try (var in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(Interiors.class.getResourceAsStream(path))))) {
                Block[] palette = new Block[in.readUnsignedShort()];
                for (int i = 0; i < palette.length; i++) {
                    palette[i] = BuiltInRegistries.BLOCK.getValue(Identifier.parse(in.readUTF()));
                }
                for (int left = in.readInt(); left > 0; left--) {
                    BlockPos pos = NorthAxis.BASE.offset(in.readShort(), in.readShort(), in.readShort());
                    blocks.computeIfAbsent(pos, p -> new HashSet<>()).add(palette[in.readUnsignedShort()]);
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return blocks;
    }

    static int command(CommandSourceStack source, boolean install) {
        ServerLevel level = source.getServer().overworld();
        if (!VillageData.get(level).isNorthAxis()) {
            source.sendFailure(Component.translatable("comando.projetoshinobi.placas.fora"));
            return 0;
        }
        NorthAxis.loadBuildings(level);
        if (!MansionArt.loaded(level)) {
            source.sendFailure(Component.translatable("comando.projetoshinobi.interiores.carregando"));
            return 0;
        }
        Result result = apply(level, install);
        if (install) {
            RoomSigns.routes(level, true);
            NorthAxis.finishBuildings(level);
        }
        String key = "comando.projetoshinobi.interiores." + (install ? "fim" : "previa");
        source.sendSuccess(() -> Component.translatable(key, result.changed, result.kept, result.art), install);
        return result.changed + result.art;
    }
}

package com.projetoshinobi.village;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.mojang.logging.LogUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Mobília e luz da mansão e da Academia. O desenho é feito em um rascunho e comparado com a construção original; no mundo
 * só muda o bloco que ainda está como a construção deixou. Assim serve para mundos novos e para os que já existem.
 */
final class Interiors {
    private Interiors() {}

    record Result(int changed, int kept) {}

    static void decorate(NorthAxis draft) {
        MansionInterior.decorate(draft);
        AcademyInterior.decorate(draft);
    }

    static Result apply(ServerLevel level, boolean install) {
        NorthAxis draft = NorthAxis.draft(level);
        Map<BlockPos, BlockState> before = new HashMap<>(draft.blocks());
        decorate(draft);
        BlockState air = Blocks.AIR.defaultBlockState();
        Set<BlockPos> hanging = new HashSet<>();
        for (HangingEntity entity : level.getEntitiesOfClass(HangingEntity.class, new AABB(NorthAxis.BASE).inflate(170, 60, 80))) {
            hanging.add(entity.getPos());
        }
        int changed = 0;
        int kept = 0;
        for (var entry : draft.blocks().entrySet()) {
            BlockPos pos = entry.getKey();
            BlockState state = entry.getValue();
            BlockState old = before.getOrDefault(pos, air);
            BlockState current;
            if (state.equals(old) || (current = level.getBlockState(pos)).equals(state)) {
                continue;
            }
            boolean filled = level.getBlockEntity(pos) instanceof Container box && !box.isEmpty();
            if (!current.equals(old) || filled || hanging.contains(pos)) {
                kept++;
                continue;
            }
            changed++;
            if (install) {
                level.setBlock(pos, state, VillagePlacer.FLAGS);
            }
        }
        LogUtils.getLogger().info("Interiores: {} blocos novos, {} mantidos como estavam", changed, kept);
        return new Result(changed, kept);
    }

    static int command(CommandSourceStack source, boolean install) {
        ServerLevel level = source.getServer().overworld();
        if (!VillageData.get(level).isNorthAxis()) {
            source.sendFailure(Component.translatable("comando.projetoshinobi.placas.fora"));
            return 0;
        }
        NorthAxis.loadBuildings(level);
        Result result = apply(level, install);
        if (install) {
            NorthAxis.finishBuildings(level);
        }
        String key = "comando.projetoshinobi.interiores." + (install ? "fim" : "previa");
        source.sendSuccess(() -> Component.translatable(key, result.changed, result.kept), install);
        return result.changed;
    }
}

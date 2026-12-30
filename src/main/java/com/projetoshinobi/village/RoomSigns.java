package com.projetoshinobi.village;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

/** Códigos permanentes da planta V2. Veja docs/mundo/salas.md antes de mudar um acesso. */
final class RoomSigns {
    private RoomSigns() {}

    private static final String PREFIX = "placa.projetoshinobi.sala.";

    // Coordenadas absolutas da parede de apoio. A placa fica um bloco à frente.
    private record Spot(String code, int x, int y, int z, Direction face, Block support) {
        SignText text() {
            String key = PREFIX + code.toLowerCase(Locale.ROOT);
            if (code.startsWith("via")) {
                return new SignText().setColor(DyeColor.ORANGE).setHasGlowingText(true)
                        .setMessage(0, Component.translatable(PREFIX + "escada"))
                        .setMessage(1, Component.literal("------------"))
                        .setMessage(2, Component.translatable(key))
                        .setMessage(3, Component.literal(face == Direction.WEST ? ">>>" : "<<<"));
            }
            String floor = y == 99 ? "terreo" : y == 112 ? "meio" : "alto";
            return new SignText().setColor(DyeColor.ORANGE).setHasGlowingText(true)
                    .setMessage(0, Component.literal("- " + code + " -"))
                    .setMessage(1, Component.translatable(key + ".0"))
                    .setMessage(2, Component.translatable(key + ".1"))
                    .setMessage(3, Component.translatable(PREFIX + floor));
        }
    }

    private static final Spot[] SPOTS = {
        new Spot("M01", 458, 99, 476, Direction.SOUTH, Blocks.SMOOTH_QUARTZ),
        new Spot("M01", 470, 99, 472, Direction.NORTH, Blocks.DARK_OAK_PLANKS),
        new Spot("M01", 454, 99, 440, Direction.SOUTH, Blocks.SPRUCE_LOG),
        new Spot("M02", 451, 99, 451, Direction.EAST, Blocks.GOLD_BLOCK),
        new Spot("M02", 477, 99, 451, Direction.WEST, Blocks.GOLD_BLOCK),
        new Spot("M03", 444, 99, 438, Direction.SOUTH, Blocks.DARK_OAK_PLANKS),
        new Spot("M03", 484, 99, 438, Direction.SOUTH, Blocks.DARK_OAK_PLANKS),
        new Spot("M04", 444, 99, 430, Direction.EAST, Blocks.DARK_OAK_PLANKS),
        new Spot("M04", 439, 99, 436, Direction.NORTH, Blocks.DARK_OAK_PLANKS),
        new Spot("M05", 484, 99, 430, Direction.WEST, Blocks.DARK_OAK_PLANKS),
        new Spot("M05", 489, 99, 436, Direction.NORTH, Blocks.DARK_OAK_PLANKS),
        new Spot("M06", 455, 99, 423, Direction.SOUTH, Blocks.BOOKSHELF),
        new Spot("M06", 473, 99, 423, Direction.SOUTH, Blocks.BOOKSHELF),
        new Spot("M07", 454, 112, 439, Direction.NORTH, Blocks.SPRUCE_LOG),
        new Spot("M07", 474, 112, 439, Direction.SOUTH, Blocks.SPRUCE_LOG),
        new Spot("M08", 444, 112, 430, Direction.EAST, Blocks.DARK_OAK_PLANKS),
        new Spot("M08", 439, 112, 436, Direction.NORTH, Blocks.DARK_OAK_PLANKS),
        new Spot("M09", 484, 112, 430, Direction.WEST, Blocks.DARK_OAK_PLANKS),
        new Spot("M09", 489, 112, 436, Direction.NORTH, Blocks.DARK_OAK_PLANKS),
        new Spot("M10", 472, 127, 428, Direction.SOUTH, Blocks.RED_CONCRETE),
        new Spot("M10", 476, 127, 431, Direction.SOUTH, Blocks.RED_CONCRETE),
        new Spot("A01", 346, 99, 435, Direction.NORTH, Blocks.RED_TERRACOTTA),
        new Spot("A01", 353, 99, 411, Direction.WEST, Blocks.WHITE_CONCRETE),
        new Spot("A02", 345, 99, 390, Direction.EAST, Blocks.WHITE_CONCRETE),
        new Spot("A03", 353, 99, 390, Direction.WEST, Blocks.WHITE_CONCRETE),
        new Spot("A04", 365, 99, 438, Direction.WEST, Blocks.WHITE_TERRACOTTA),
        new Spot("A04", 365, 99, 446, Direction.EAST, Blocks.WHITE_TERRACOTTA),
        new Spot("A05", 330, 99, 432, Direction.EAST, Blocks.WHITE_TERRACOTTA),
        new Spot("A05", 330, 99, 437, Direction.WEST, Blocks.WHITE_TERRACOTTA),
        new Spot("A06", 345, 112, 411, Direction.EAST, Blocks.WHITE_CONCRETE),
        new Spot("A07", 345, 112, 390, Direction.EAST, Blocks.WHITE_CONCRETE),
        new Spot("A08", 353, 112, 390, Direction.WEST, Blocks.WHITE_CONCRETE),
        new Spot("A09", 345, 112, 403, Direction.EAST, Blocks.WHITE_CONCRETE),
        new Spot("A10", 353, 112, 403, Direction.WEST, Blocks.WHITE_CONCRETE),
        new Spot("A11", 345, 125, 411, Direction.EAST, Blocks.WHITE_CONCRETE),
        new Spot("A12", 345, 125, 390, Direction.EAST, Blocks.WHITE_CONCRETE),
        new Spot("A12", 345, 125, 403, Direction.EAST, Blocks.WHITE_CONCRETE),
        new Spot("A13", 353, 125, 390, Direction.WEST, Blocks.WHITE_CONCRETE),
        new Spot("A13", 353, 125, 403, Direction.WEST, Blocks.WHITE_CONCRETE)
    };

    /** Cada placa e a parede que a segura. A decoração não pode ocupar esses lugares. */
    static Set<BlockPos> cells() {
        Set<BlockPos> cells = new HashSet<>();
        for (Spot spot : SPOTS) {
            BlockPos wall = new BlockPos(spot.x, spot.y, spot.z);
            cells.add(wall);
            cells.add(wall.relative(spot.face));
        }
        return cells;
    }

    // Os apoios destas placas são construídos pela reforma, depois da decoração.
    private static final Spot[] ROUTES = {
        new Spot("M11", 460, 127, 438, Direction.WEST, Blocks.STRIPPED_SPRUCE_LOG),
        new Spot("M10", 460, 127, 443, Direction.WEST, Blocks.STRIPPED_DARK_OAK_LOG),
        new Spot("via1", 459, 99, 435, Direction.SOUTH, Blocks.STRIPPED_DARK_OAK_LOG),
        new Spot("via2", 459, 112, 435, Direction.SOUTH, Blocks.STRIPPED_DARK_OAK_LOG),
        new Spot("via3", 460, 127, 432, Direction.WEST, Blocks.OCHRE_FROGLIGHT),
        new Spot("via4", 425, 99, 427, Direction.WEST, Blocks.OCHRE_FROGLIGHT),
        new Spot("via5", 495, 99, 427, Direction.WEST, Blocks.OCHRE_FROGLIGHT),
        new Spot("via3", 425, 112, 427, Direction.WEST, Blocks.OCHRE_FROGLIGHT),
        new Spot("via3", 495, 112, 427, Direction.WEST, Blocks.OCHRE_FROGLIGHT)
    };

    static int routes(ServerLevel level, boolean install) {
        return apply(level, install, ROUTES);
    }

    static int apply(ServerLevel level, boolean install) {
        return apply(level, install, SPOTS) + routes(level, install);
    }

    private static int apply(ServerLevel level, boolean install, Spot[] spots) {
        int count = 0;
        for (Spot spot : spots) {
            BlockPos wall = new BlockPos(spot.x, spot.y, spot.z);
            BlockPos pos = wall.relative(spot.face);
            if (!level.getBlockState(wall).is(spot.support) || !level.isEmptyBlock(pos)) continue;
            var state = Blocks.DARK_OAK_WALL_SIGN.defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, spot.face);
            if (!state.canSurvive(level, pos) || !level.getEntitiesOfClass(HangingEntity.class, new AABB(pos)).isEmpty()) continue;
            if (install) {
                if (!level.setBlock(pos, state, Block.UPDATE_CLIENTS)) continue;
                if (!(level.getBlockEntity(pos) instanceof SignBlockEntity sign)) continue;
                sign.setText(spot.text(), true);
                sign.setWaxed(true);
            }
            count++;
        }
        return count;
    }

    static int command(CommandSourceStack source, boolean install) {
        ServerLevel level = source.getServer().overworld();
        if (!VillageData.get(level).isNorthAxis()) {
            source.sendFailure(Component.translatable("comando.projetoshinobi.placas.fora"));
            return 0;
        }
        int count = apply(level, install);
        String key = "comando.projetoshinobi.placas." + (install ? "fim" : "previa");
        source.sendSuccess(() -> Component.translatable(key, count, SPOTS.length + ROUTES.length - count), install);
        return count;
    }
}

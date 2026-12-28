package com.projetoshinobi.village;

import java.util.List;

import com.mojang.logging.LogUtils;
import com.projetoshinobi.ProjetoShinobi;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

/**
 * O símbolo que o Dalton desenhou para o clã do distrito da aurora: painel, estandartes e portal.
 * As texturas saem de tools/arte/simbolo_aurora.png pelo script tools/aplicar_simbolo.py.
 */
final class ClanSymbol {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceKey<BannerPattern> PATTERN =
            ResourceKey.create(Registries.BANNER_PATTERN, id("simbolo_aurora"));
    private static final ResourceKey<PaintingVariant> MURAL =
            ResourceKey.create(Registries.PAINTING_VARIANT, id("simbolo_aurora_mural"));
    private static final ResourceKey<PaintingVariant> GATE =
            ResourceKey.create(Registries.PAINTING_VARIANT, id("simbolo_aurora_portal"));

    private ClanSymbol() {}

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ProjetoShinobi.MOD_ID, path);
    }

    /** Fundo liso no painel de 11x11, com o símbolo dos dois lados. x e y são o canto do painel. */
    static void panel(Frame f, int x, int y, int z) {
        for (int dy = 1; dy < 10; dy++) {
            for (int dx = 1; dx < 10; dx++) {
                f.setSymbol(x + dx, y + dy, z, Blocks.PINK_CONCRETE.defaultBlockState());
            }
        }
        f.painting(x + 5, y + 5, z + 1, Direction.SOUTH, MURAL);
        f.painting(x + 5, y + 5, z - 1, Direction.NORTH, MURAL);
    }

    /** Estandartes nas colunas da fachada da sede. */
    static void hall(Frame main) {
        int middle = main.width / 2;
        for (int x : new int[] {4, 8, 12, main.width - 13, main.width - 9, main.width - 5}) {
            main.banner(x, Buildings.FLOOR_HEIGHT + 3, main.depth);
        }
        main.banner(middle - 3, 3, main.depth);
        main.banner(middle + 3, 3, main.depth);
    }

    /** Um estandarte em cada canto da frente da casa. */
    static void house(Frame f) {
        f.banner(0, 3, f.depth);
        f.banner(f.width - 1, 3, f.depth);
    }

    /** Portal na entrada da rua do distrito, com o símbolo virado para a avenida e para dentro. */
    static void gate(Frame f, Style s) {
        BlockState post = s.log().defaultBlockState();
        for (int y = 1; y <= 6; y++) {
            f.setSymbol(0, y, 0, post);
            f.setSymbol(8, y, 0, post);
        }
        for (int x = 0; x <= 8; x++) {
            f.setSymbol(x, 7, 0, Frame.lying(s.log(), Direction.Axis.X));
            if (x < 2 || x > 6) {
                f.setSymbol(x, 8, 0, s.roofSlab().defaultBlockState());
            }
        }
        for (int y = 8; y <= 10; y++) {
            f.setSymbol(2, y, 0, post);
            f.setSymbol(6, y, 0, post);
            for (int x = 3; x <= 5; x++) {
                f.setSymbol(x, y, 0, Blocks.PINK_CONCRETE.defaultBlockState());
            }
        }
        for (int x = 1; x <= 7; x++) {
            f.setSymbol(x, 11, 0, s.roofFull().defaultBlockState());
            f.setSymbol(x, 11, 1, Buildings.stairs(s.roof(), Direction.NORTH));
            f.setSymbol(x, 11, -1, Buildings.stairs(s.roof(), Direction.SOUTH));
            f.setSymbol(x, 12, 0, s.roofSlab().defaultBlockState());
        }
        f.painting(4, 9, 1, Direction.SOUTH, GATE);
        f.painting(4, 9, -1, Direction.NORTH, GATE);
    }

    /** Estampa os estandartes já colocados e pendura os quadros. */
    static void hang(ServerLevel level, VillageCanvas canvas, BlockPos origin) {
        Holder<BannerPattern> pattern = level.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN).getOrThrow(PATTERN);
        // Tinta branca mantém as cores do desenho.
        BannerPatternLayers layers = new BannerPatternLayers(List.of(new BannerPatternLayers.Layer(pattern, DyeColor.WHITE)));
        DataComponentPatch patch = DataComponentPatch.builder().set(DataComponents.BANNER_PATTERNS, layers).build();
        for (BlockPos cell : canvas.symbolCells) {
            BlockPos pos = origin.offset(cell);
            BlockState wanted = canvas.get(cell.getX(), cell.getY(), cell.getZ());
            if (wanted != null && wanted.is(Blocks.WHITE_WALL_BANNER) && level.getBlockState(pos).is(Blocks.WHITE_WALL_BANNER)
                    && level.getBlockEntity(pos) instanceof BannerBlockEntity banner) {
                banner.applyComponents(DataComponentMap.EMPTY, patch);
                banner.setChanged();
            }
        }
        var variants = level.registryAccess().lookupOrThrow(Registries.PAINTING_VARIANT);
        for (VillageCanvas.PaintingSpot spot : canvas.paintings) {
            BlockPos pos = origin.offset(spot.x(), spot.y(), spot.z());
            Painting painting = new Painting(level, pos, spot.facing(), variants.getOrThrow(spot.variant()));
            if (!painting.survives() || !level.addFreshEntity(painting)) {
                LOGGER.warn("Sem lugar para o símbolo do clã em {}", pos);
            }
        }
    }

    /**
     * Vila de uma versão sem o símbolo: refaz o desenho em memória e leva para o mundo só as peças do símbolo.
     * Só ocupa lugar vazio, com planta ou do mosaico antigo, para não apagar o que o jogador construiu.
     */
    static void addToOldVillage(ServerLevel level, BlockPos origin) {
        VillageCanvas canvas = VillageLayout.draw(level.getSeed());
        int placed = 0;
        for (BlockPos cell : canvas.symbolCells) {
            BlockPos pos = origin.offset(cell);
            BlockState wanted = canvas.get(cell.getX(), cell.getY(), cell.getZ());
            BlockState current = level.getBlockState(pos);
            boolean mosaic = wanted != null && wanted.is(Blocks.PINK_CONCRETE)
                    && (current.is(Blocks.ORANGE_CONCRETE) || current.is(Blocks.YELLOW_CONCRETE));
            boolean open = current.canBeReplaced() && current.getFluidState().isEmpty()
                    || current.is(BlockTags.LEAVES) || current.is(BlockTags.FLOWERS);
            if (wanted != null && (mosaic || open) && wanted.canSurvive(level, pos)) {
                level.setBlock(pos, wanted, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                placed++;
            }
        }
        hang(level, canvas, origin);
        LOGGER.info("Símbolo do clã colocado na vila que já existia: {} blocos.", placed);
    }
}

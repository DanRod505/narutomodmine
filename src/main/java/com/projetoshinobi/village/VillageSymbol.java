package com.projetoshinobi.village;

import java.util.List;

import com.projetoshinobi.ProjetoShinobi;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

/**
 * O símbolo da vila, desenhado pelo Dalton: estandartes e painel da sede administrativa.
 * As texturas saem de tools/arte/simbolo_vila.png pelo script tools/aplicar_simbolo.py.
 */
final class VillageSymbol {
    private static final ResourceKey<BannerPattern> PATTERN = ResourceKey.create(Registries.BANNER_PATTERN,
            Identifier.fromNamespaceAndPath(ProjetoShinobi.MOD_ID, "simbolo_vila"));
    static final ResourceKey<PaintingVariant> FACADE = ResourceKey.create(Registries.PAINTING_VARIANT,
            Identifier.fromNamespaceAndPath(ProjetoShinobi.MOD_ID, "simbolo_vila_fachada"));

    private VillageSymbol() {}

    /** Estampa os estandartes já colocados. */
    static void hang(ServerLevel level, VillageCanvas canvas, BlockPos origin) {
        var pattern = level.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN).getOrThrow(PATTERN);
        // Tinta branca mantém as cores do desenho.
        DataComponentPatch patch = DataComponentPatch.builder().set(DataComponents.BANNER_PATTERNS,
                new BannerPatternLayers(List.of(new BannerPatternLayers.Layer(pattern, DyeColor.WHITE)))).build();
        for (BlockPos cell : canvas.villageBanners) {
            if (level.getBlockEntity(origin.offset(cell)) instanceof BannerBlockEntity banner) {
                banner.applyComponents(DataComponentMap.EMPTY, patch);
                banner.setChanged();
            }
        }
    }
}

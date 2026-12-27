package com.projetoshinobi.village;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Conjunto de materiais de um bairro. */
public record Style(Block floor, Block log, Block wall, Block roof, Block roofSlab, Block roofFull,
                    Block door, Block trapdoor, Block fence, Block window, Block carpet, Block accent) {

    /** Padrão da vila: madeira escura, parede clara e telha azul-petróleo. */
    public static final Style LANTERN = new Style(Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_LOG, Blocks.WHITE_TERRACOTTA,
            Blocks.DARK_PRISMARINE_STAIRS, Blocks.DARK_PRISMARINE_SLAB, Blocks.DARK_PRISMARINE,
            Blocks.DARK_OAK_DOOR, Blocks.DARK_OAK_TRAPDOOR, Blocks.DARK_OAK_FENCE,
            Blocks.WHITE_STAINED_GLASS_PANE, Blocks.CYAN_CARPET, Blocks.GOLD_BLOCK);

    public static final Style MARKET = new Style(Blocks.OAK_PLANKS, Blocks.SPRUCE_LOG, Blocks.SMOOTH_SANDSTONE,
            Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILE_SLAB, Blocks.DEEPSLATE_TILES,
            Blocks.SPRUCE_DOOR, Blocks.SPRUCE_TRAPDOOR, Blocks.SPRUCE_FENCE,
            Blocks.ORANGE_STAINED_GLASS_PANE, Blocks.ORANGE_CARPET, Blocks.OCHRE_FROGLIGHT);

    /** Clã dos ferreiros. */
    public static final Style FORGE = new Style(Blocks.POLISHED_ANDESITE, Blocks.POLISHED_BASALT, Blocks.LIGHT_GRAY_TERRACOTTA,
            Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, Blocks.POLISHED_BLACKSTONE_BRICKS,
            Blocks.CRIMSON_DOOR, Blocks.CRIMSON_TRAPDOOR, Blocks.CRIMSON_FENCE,
            Blocks.RED_STAINED_GLASS_PANE, Blocks.GRAY_CARPET, Blocks.SHROOMLIGHT);

    /** Clã da garça, dos curandeiros. */
    public static final Style HERON = new Style(Blocks.BIRCH_PLANKS, Blocks.STRIPPED_PALE_OAK_LOG, Blocks.SMOOTH_QUARTZ,
            Blocks.PRISMARINE_BRICK_STAIRS, Blocks.PRISMARINE_BRICK_SLAB, Blocks.PRISMARINE_BRICKS,
            Blocks.PALE_OAK_DOOR, Blocks.PALE_OAK_TRAPDOOR, Blocks.PALE_OAK_FENCE,
            Blocks.LIGHT_BLUE_STAINED_GLASS_PANE, Blocks.LIGHT_BLUE_CARPET, Blocks.SEA_LANTERN);

    /** Clã do bambuzal, dos arqueiros. */
    public static final Style BAMBOO = new Style(Blocks.BAMBOO_MOSAIC, Blocks.BAMBOO_BLOCK, Blocks.BAMBOO_PLANKS,
            Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, Blocks.SPRUCE_PLANKS,
            Blocks.BAMBOO_DOOR, Blocks.BAMBOO_TRAPDOOR, Blocks.BAMBOO_FENCE,
            Blocks.LIME_STAINED_GLASS_PANE, Blocks.GREEN_CARPET, Blocks.VERDANT_FROGLIGHT);

    /** Clã do amanhecer, dos artesãos do fogo. */
    public static final Style DAWN = new Style(Blocks.CHERRY_PLANKS, Blocks.MANGROVE_LOG, Blocks.PINK_TERRACOTTA,
            Blocks.RESIN_BRICK_STAIRS, Blocks.RESIN_BRICK_SLAB, Blocks.RESIN_BRICKS,
            Blocks.CHERRY_DOOR, Blocks.CHERRY_TRAPDOOR, Blocks.CHERRY_FENCE,
            Blocks.YELLOW_STAINED_GLASS_PANE, Blocks.PINK_CARPET, Blocks.OCHRE_FROGLIGHT);
}

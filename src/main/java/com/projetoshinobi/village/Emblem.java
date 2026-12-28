package com.projetoshinobi.village;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Brasões originais dos clãs, em mosaico de 9x9. '#' é a cor do símbolo e '+' o detalhe. */
public enum Emblem {
    /** Martelo sobre bigorna. */
    FORGE(Blocks.GRAY_CONCRETE, Blocks.LIGHT_GRAY_CONCRETE, Blocks.RED_CONCRETE,
            ".........", "..#####..", "..#####..", "....+....", "....+....", ".#######.", "...###...", "..#####..", "........."),
    /** Pena de garça. */
    HERON(Blocks.WHITE_CONCRETE, Blocks.LIGHT_BLUE_CONCRETE, Blocks.BLUE_CONCRETE,
            ".........", "......##.", "....##+#.", "...##+##.", "..##+##..", "..#+##...", "..+##....", ".+.......", "........."),
    /** Broto de bambu com duas folhas. */
    BAMBOO(Blocks.GREEN_CONCRETE, Blocks.LIME_CONCRETE, Blocks.YELLOW_CONCRETE,
            ".........", ".##.+....", ".####....", "...#+.##.", "....+###.", "....+#...", "..+++....", "....+....", "........."),
    /** Fundo liso: o símbolo deste clã é o desenho do Dalton, pendurado por {@link ClanSymbol}. */
    DAWN(Blocks.PINK_CONCRETE, Blocks.ORANGE_CONCRETE, Blocks.YELLOW_CONCRETE,
            ".........", ".........", ".........", ".........", ".........", ".........", ".........", ".........", ".........");

    private final Block background;
    private final Block shape;
    private final Block detail;
    private final String[] rows;

    Emblem(Block background, Block shape, Block detail, String... rows) {
        this.background = background;
        this.shape = shape;
        this.detail = detail;
        this.rows = rows;
    }

    /** Painel com moldura, 11 de largura por 11 de altura, de frente para o sul local. */
    public void panel(Frame f, int x, int y, int z, Style s) {
        for (int dy = 0; dy < 11; dy++) {
            for (int dx = 0; dx < 11; dx++) {
                Block block;
                if (dx == 0 || dx == 10 || dy == 0 || dy == 10) {
                    f.beam(x + dx, y + dy, z, s.log(), dx == 0 || dx == 10 ? Direction.Axis.Y : Direction.Axis.X);
                    continue;
                }
                block = switch (rows[9 - dy].charAt(dx - 1)) {
                    case '#' -> shape;
                    case '+' -> detail;
                    default -> background;
                };
                f.set(x + dx, y + dy, z, block);
            }
        }
        for (int dx = -1; dx <= 11; dx++) {
            f.set(x + dx, y + 11, z - 1, Buildings.stairs(s.roof(), Direction.SOUTH));
            f.set(x + dx, y + 11, z + 1, Buildings.stairs(s.roof(), Direction.NORTH));
            f.set(x + dx, y + 11, z, s.roofFull());
            f.set(x + dx, y + 12, z, s.roofSlab());
        }
    }
}

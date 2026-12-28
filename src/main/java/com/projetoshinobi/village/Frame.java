package com.projetoshinobi.village;

import com.projetoshinobi.npc.NpcLook;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Terreno de uma construção. Quem desenha usa coordenadas locais com a fachada sempre virada
 * para o sul (z = depth-1); o Frame gira tudo para o lado pedido.
 */
public class Frame {
    public final VillageCanvas canvas;
    public final int width;
    public final int depth;
    private final int originX;
    private final int originY;
    private final int originZ;
    private final Rotation rotation;

    /** originX/originZ: canto noroeste do terreno já girado. */
    public Frame(VillageCanvas canvas, int originX, int originY, int originZ, int width, int depth, Direction front) {
        this.canvas = canvas;
        this.originX = originX;
        this.originY = originY;
        this.originZ = originZ;
        this.width = width;
        this.depth = depth;
        this.rotation = switch (front) {
            case WEST -> Rotation.CLOCKWISE_90;
            case NORTH -> Rotation.CLOCKWISE_180;
            case EAST -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    /** Um terreno menor dentro deste, com a mesma orientação. */
    public Frame sub(int x, int y, int z, int subWidth, int subDepth) {
        int x1 = x + subWidth - 1;
        int z1 = z + subDepth - 1;
        int cornerX = Math.min(worldX(x, z), worldX(x1, z1));
        int cornerZ = Math.min(worldZ(x, z), worldZ(x1, z1));
        Direction front = rotation.rotate(Direction.SOUTH);
        return new Frame(canvas, cornerX, originY + y, cornerZ, subWidth, subDepth, front);
    }

    public int worldX(int x, int z) {
        return originX + switch (rotation) {
            case CLOCKWISE_90 -> depth - 1 - z;
            case CLOCKWISE_180 -> width - 1 - x;
            case COUNTERCLOCKWISE_90 -> z;
            default -> x;
        };
    }

    public int worldZ(int x, int z) {
        return originZ + switch (rotation) {
            case CLOCKWISE_90 -> x;
            case CLOCKWISE_180 -> depth - 1 - z;
            case COUNTERCLOCKWISE_90 -> width - 1 - x;
            default -> z;
        };
    }

    public void set(int x, int y, int z, BlockState state) {
        canvas.set(worldX(x, z), originY + y, worldZ(x, z), state.rotate(rotation));
    }

    public void set(int x, int y, int z, Block block) {
        set(x, y, z, block.defaultBlockState());
    }

    public void clear(int x, int y, int z) {
        canvas.clear(worldX(x, z), originY + y, worldZ(x, z));
    }

    public void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
        for (int y = y0; y <= y1; y++) {
            for (int z = z0; z <= z1; z++) {
                for (int x = x0; x <= x1; x++) {
                    set(x, y, z, state);
                }
            }
        }
    }

    public void fill(int x0, int y0, int z0, int x1, int y1, int z1, Block block) {
        fill(x0, y0, z0, x1, y1, z1, block.defaultBlockState());
    }

    public void clear(int x0, int y0, int z0, int x1, int y1, int z1) {
        for (int y = y0; y <= y1; y++) {
            for (int z = z0; z <= z1; z++) {
                for (int x = x0; x <= x1; x++) {
                    clear(x, y, z);
                }
            }
        }
    }

    /** Tronco deitado no eixo local pedido. */
    public void beam(int x, int y, int z, Block log, Direction.Axis axis) {
        set(x, y, z, lying(log, axis));
    }

    static BlockState lying(Block log, Direction.Axis axis) {
        return log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    /** Como set, mas a peça também vai para vilas construídas antes de o símbolo existir. */
    void setSymbol(int x, int y, int z, BlockState state) {
        set(x, y, z, state);
        canvas.symbolCells.add(new BlockPos(worldX(x, z), originY + y, worldZ(x, z)));
    }

    /** Estandarte do clã virado para a frente local; o pano desce até o bloco de baixo. */
    void banner(int x, int y, int z) {
        if (canvas.get(worldX(x, z), originY + y, worldZ(x, z)) == null
                && canvas.get(worldX(x, z), originY + y - 1, worldZ(x, z)) == null) {
            setSymbol(x, y, z, Blocks.WHITE_WALL_BANNER.defaultBlockState().setValue(WallBannerBlock.FACING, Direction.SOUTH));
        }
    }

    /** Estandarte com o símbolo da vila, preso no bloco atrás dele. */
    void villageBanner(int x, int y, int z, Direction facing) {
        set(x, y, z, Blocks.CYAN_WALL_BANNER.defaultBlockState().setValue(WallBannerBlock.FACING, facing));
        canvas.villageBanners.add(new BlockPos(worldX(x, z), originY + y, worldZ(x, z)));
    }

    /** Quadro preso no bloco atrás dele; x, y e z são o centro. */
    void painting(int x, int y, int z, Direction facing, ResourceKey<PaintingVariant> variant) {
        canvas.paintings.add(new VillageCanvas.PaintingSpot(worldX(x, z), originY + y, worldZ(x, z),
                rotation.rotate(facing), variant));
    }

    /** Placa de parede virada para a frente local, presa no bloco atrás dela. */
    public void wallSign(int x, int y, int z, String... lines) {
        wallSign(x, y, z, Direction.SOUTH, lines);
    }

    public void wallSign(int x, int y, int z, Direction facing, String... lines) {
        set(x, y, z, Blocks.DARK_OAK_WALL_SIGN.defaultBlockState()
                .setValue(net.minecraft.world.level.block.WallSignBlock.FACING, facing));
        canvas.signs.add(new VillageCanvas.SignSpot(worldX(x, z), originY + y, worldZ(x, z), lines));
    }

    public void npc(int x, int y, int z, NpcLook look, int radius, String nameKey) {
        canvas.npcs.add(new VillageCanvas.NpcSpot(worldX(x, z), originY + y, worldZ(x, z), look, radius, nameKey));
    }

    public void npc(int x, int y, int z, NpcLook look, int radius) {
        npc(x, y, z, look, radius, null);
    }

    /** Reserva o terreno inteiro mais uma margem, para nada mais ser construído em cima. */
    public void reserve(int margin) {
        int x0 = Math.min(worldX(0, 0), worldX(width - 1, depth - 1));
        int z0 = Math.min(worldZ(0, 0), worldZ(width - 1, depth - 1));
        int x1 = Math.max(worldX(0, 0), worldX(width - 1, depth - 1));
        int z1 = Math.max(worldZ(0, 0), worldZ(width - 1, depth - 1));
        canvas.reserve(x0 - margin, z0 - margin, x1 + margin, z1 + margin);
    }
}

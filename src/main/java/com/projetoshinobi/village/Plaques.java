package com.projetoshinobi.village;

import javax.imageio.ImageIO;
import java.io.IOException;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.MapItem;

/** Sinalização em mapas bloqueados, com a paleta de mapas do jogo. */
final class Plaques {
    private Plaques() {}

    // Duas insígnias na primeira linha e uma placa panorâmica na segunda.
    private static final int SIZE=256;
    private static final byte[] ART=readAtlas("/shinobi-placas.png");
    private static final byte[] SHOPS=readAtlas("/shinobi-lojas.png");

    private static byte[] readAtlas(String file) {
        byte[] colors=new byte[SIZE*SIZE];
        try(var stream=Plaques.class.getResourceAsStream(file)) {
            var img=ImageIO.read(stream);
            for(int y=0;y<SIZE;y++) for(int x=0;x<SIZE;x++) {
                int rgb=img.getRGB((2*x+1)*img.getWidth()/(2*SIZE),(2*y+1)*img.getHeight()/(2*SIZE));
                int best=Integer.MAX_VALUE;
                for(int i=4;i<248;i++) {
                    int candidate=MapColor.getColorFromPackedId(i);
                    int r=((rgb>>16)&255)-((candidate>>16)&255);
                    int g=((rgb>>8)&255)-((candidate>>8)&255);
                    int b=(rgb&255)-(candidate&255);
                    int dist=3*r*r+5*g*g+2*b*b;
                    if(dist<best) { best=dist; colors[y*SIZE+x]=(byte)i; }
                }
            }
        } catch(IOException ex) {throw new IllegalStateException(ex);}
        return colors;
    }

    private static byte pixel(int style,int x,int y) {
        return ART[(y+(style==3?128:0))*SIZE+x+(style==2?128:0)];
    }
    /** Só o mosaico original da mesa, nas posições e com as cores de cada mapa intactas. */
    static boolean oldDeskTile(ServerLevel level, ItemFrame frame) {
        BlockPos pos = frame.getPos().subtract(NorthAxis.BASE);
        int col = pos.getZ() - 27, row = 31 - pos.getY();
        if (pos.getX() != -3 || col < 0 || col >= 5 || row < 0 || row >= 2
                || frame.getDirection() != Direction.WEST || frame.getRotation() != 0
                || frame.hasCustomName() || frame.getItem().has(DataComponents.CUSTOM_NAME)) return false;
        var map = MapItem.getSavedData(frame.getItem(), level);
        if (map == null || !map.locked) return false;
        for (int j = 0; j < 128; j++) for (int i = 0; i < 128; i++) {
            if (map.colors[j * 128 + i] != pixel(3, (col * 128 + i) * 2 / 5, (row * 128 + j) / 2))
                return false;
        }
        return true;
    }

    static void place(ServerLevel level,BlockPos topLeft,Direction normal,int w,int h,int style) {
        Direction right=normal.getCounterClockWise();
        for(int col=0;col<w;col++) for(int row=0;row<h;row++) {
            var p=topLeft.relative(right,col).below(row);
            var stack=MapItem.create(level,p.getX(),p.getZ(),(byte)0,false,false);
            var map=MapItem.getSavedData(stack,level).locked();
            for(int j=0;j<128;j++) for(int i=0;i<128;i++)
                map.colors[j*128+i]=style>=4 ? SHOPS[((style-4)*64+(row*128+j)/(2*h))*SIZE+(col*128+i)*2/w]
                        :pixel(style,(col*128+i)*(style==3?2:1)/w,(row*128+j)/h);
            level.setMapData(stack.get(DataComponents.MAP_ID),map);
            map.setDirty();
            var frame=new ItemFrame(level,p,normal);
            frame.setItem(stack,false);
            level.addFreshEntity(frame);
        }
    }
}

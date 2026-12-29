package com.projetoshinobi.village;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.MapItem;

/** Sinalização em mapas bloqueados, com traços desenhados numa grade de 16 unidades. */
final class Plaques {
    private Plaques() {}

    private static final int[][] SHINOBI={
        {3,1,13,1,12,7,10,6},{8,1,7,4,4,7,2,7},{4,3,9,6},
        {3,10,1,13},{5,9,5,13,6,14,11,14,12,12},{7,8,9,10},{12,9,14,12}};
    private static final int[][] KAGE={
        {4,1,12,1,12,5,4,5,4,1},{4,3,12,3},{8,5,8,7},{1,7,15,7},
        {4,9,12,9,12,11,4,11,4,9},{8,11,8,15,7,15},{5,13,2,15},{11,13,14,15}};
    private static final int[][] LEAF={
        {14,1,10,4,6,4,3,8,1,13,8,13,12,12,14,9,13,6,10,4},
        {4,9,7,12},{9,7,7,8,8,10,10,10,11,8}};
    private static final int[][] BRUSH={{3,5,9,2},{3,9,10,6},{3,13,11,10}};

    private static boolean stroke(double x,double y,int[][] lines) {
        for(int[] path: lines) for(int i=2;i<path.length;i+=2) {
            double u=x-path[i-2],v=y-path[i-1],a=path[i]-path[i-2],b=path[i+1]-path[i-1];
            double t=Math.clamp((a*u+b*v)/(a*a+b*b),0,1);
            if(Math.hypot(u-t*a,v-t*b)<.58) return true;
        }
        return false;
    }

    private static byte pixel(int style,double x,double y) {
        int ink=29*4+2, red=28*4+2, cream=2*4+2, gold=18*4+2;
        if(style==0) return (byte)(stroke(x,y,SHINOBI)?red:cream);
        if(style==1) return (byte)(stroke(x,y,SHINOBI)?ink:red);
        if(style==2) return (byte)(stroke(x,y,LEAF)?ink:cream);
        x*=2.5;
        return (byte)(stroke(x,y,KAGE)||stroke(x-26,y,BRUSH)?ink:stroke(x-13,y,LEAF)?red:gold);
    }

    static void place(ServerLevel level,BlockPos topLeft,Direction normal,int w,int h,int style) {
        Direction right=normal.getCounterClockWise();
        for(int col=0;col<w;col++) for(int row=0;row<h;row++) {
            var p=topLeft.relative(right,col).below(row);
            var stack=MapItem.create(level,p.getX(),p.getZ(),(byte)0,false,false);
            var map=MapItem.getSavedData(stack,level).locked();
            for(int j=0;j<128;j++) for(int i=0;i<128;i++)
                map.colors[j*128+i]=pixel(style,(col*128+i)/(8.0*w),(row*128+j)/(8.0*h));
            level.setMapData(stack.get(DataComponents.MAP_ID),map);
            map.setDirty();
            var frame=new ItemFrame(level,p,normal);
            frame.setItem(stack,false);
            level.addFreshEntity(frame);
        }
    }
}

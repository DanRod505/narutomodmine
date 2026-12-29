package com.projetoshinobi.village;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Academia de três andares com pátio aberto para o sul. */
final class Academy {
    private final NorthAxis site;

    private Academy(NorthAxis site) { this.site=site; }
    private void set(int x,int y,int z,Block b) {site.put(x-115,y,z,b);}
    private void box(int x,int y,int z,int x1,int y1,int z1,Block b) {
        site.box(x-115,y,z,x1-115,y1,z1,b);
    }

    static void build(NorthAxis site) {
        var a=new Academy(site);
        a.court();
        for(int floor=0;floor<3;floor++) a.floor(floor*13);
        a.tower();
        for(int y:new int[]{0,13}) for(int i=0;i<13;i++) {
            int z=-10-i;
            a.box(-1,y+1,z,1,y+13,z,AIR);
            for(int x=-1;x<=1;x++) site.stair(x-115,y+i+1,z,SPRUCE_STAIRS,Direction.NORTH);
        }
    }

    private void floor(int y) {
        box(-25,y,-31,25,y,-5,JUNGLE_PLANKS);
        box(-25,y+1,-31,25,y+12,-31,WHITE_CONCRETE);
        box(-25,y+1,-5,25,y+12,-5,WHITE_CONCRETE);
        for(int sign:new int[]{-1,1}) {
            int x=sign*25;
            box(x,y+1,-30,x,y+12,-6,WHITE_CONCRETE);
            box(sign*4,y+1,-30,sign*4,y+12,-6,WHITE_CONCRETE);
            box(sign*4,y+1,-29,sign*4,y+4,-27,AIR);
            for(int z=-29;z<=-7;z++)
                for(int h=3;h<=11;h++)
                    set(x,y+h,z,z%4==0||h%4==0?GRAY_STAINED_GLASS:GLASS);
            for(int i=6;i<25;i++) {
                int u=i*sign;
                box(u,y+6,-5,u,y+9,-5,i%4==0?DARK_OAK_WOOD:LIGHT_BLUE_STAINED_GLASS);
                set(u,y+5,-4,MANGROVE_PLANKS);
                set(u,y+6,-4,MANGROVE_FENCE);
            }
            classroom(sign*14,y);
        }
        for(int i=0;i<4;i++) {
            int r=28-i;
            box(-r,y+10+i,-34+i,r,y+10+i,-2-i,i==0?MANGROVE_PLANKS:BRICKS);
            if(i<3) box(-24,y+10+i,-30,24,y+10+i,-6,AIR);
        }
        for(int side:new int[]{-4,4}) box(side,y+10,-30,side,y+12,-6,WHITE_CONCRETE);
        // Travessas e luz embutida sob os beirais.
        for(int z=-29;z<-5;z+=4) {
            box(-24,y+12,z,24,y+12,z,DARK_OAK_PLANKS);
            for(int x=-21;x<=21;x+=7) set(x,y+12,z,SEA_LANTERN);
        }
        box(-3,y+1,-5,3,y+6,-5,AIR);
    }

    private void classroom(int c,int y) {
        for(int x:new int[]{c-6,c,c+6}) set(x,y+7,-28,LIGHT);
        box(c-4,y+4,-30,c+4,y+8,-30,DARK_OAK_PLANKS);
        box(c-3,y+5,-30,c+3,y+7,-30,BLACK_CONCRETE);
        for(int x:new int[]{c-7,c+6})
            site.plaque(x-115,y+7,-30,Direction.SOUTH,2,2,0);
        for(int i=0;i<7;i++) {
            int z=-25+i*3,h=y+i;
            if(i>0) {
                box(c-9,y+1,z-1,c+9,h,z+1,JUNGLE_PLANKS);
                for(int x=c-9;x<=c+9;x++) site.stair(x-115,h,z-1,JUNGLE_STAIRS,Direction.SOUTH);
            }
            for(int dx:new int[]{-6,0,6}) {
                set(c+dx,h+4,z,LIGHT);
                int w=dx==0?2:1;
                box(c+dx-w,h+1,z,c+dx+w,h+1,z,BIRCH_PLANKS);
                box(c+dx-w,h+2,z,c+dx+w,h+2,z,SMOOTH_SANDSTONE_SLAB);
                for(int x=c+dx-w;x<=c+dx+w;x++)
                    site.stair(x-115,h+1,z+1,OAK_STAIRS,Direction.SOUTH);
            }
        }
    }

    private void tower() {
        int[] base={0,13,26,36}, radius={13,11,9,7};
        for(int k=0;k<4;k++) {
            int y=base[k],r=radius[k],h=k<3?base[k+1]-y:8;
            for(int x=-r-2;x<=r+2;x++) for(int z=-4;z<=9+r;z++) {
                int d=(int)round(hypot(x,z-7));
                if(d<=r) {
                    set(x,y,z,JUNGLE_PLANKS);
                    for(int j=1;j<h;j++) {
                        Block wall=j<=1||j>=h-5?MANGROVE_PLANKS:
                            j>=3&&j<=h-7&&x%4!=0&&z%4!=0?LIGHT_BLUE_STAINED_GLASS:WHITE_CONCRETE;
                        set(x,y+j,z,d==r?wall:AIR);
                    }
                    set(x,y+h,z,BIRCH_PLANKS);
                }
                if(d>=r&&d<=r+2) {
                    int t=y+h-3-(d-r);
                    set(x,t,z,d==r+2?MANGROVE_PLANKS:WAXED_CUT_COPPER);
                    if(d==r) box(x,t+1,z,x,y+h,z,MANGROVE_PLANKS);
                }
            }
            for(int x:new int[]{-3,3}) for(int z:new int[]{4,10})
                set(x,y+h-1,z,SEA_LANTERN);
            if(k<3) {
                box(-3,y,-5,3,y,3,JUNGLE_PLANKS);
                box(-3,y+1,-5,3,y+6,3,AIR);
            }
        }
        for(int x=-9;x<=9;x++) for(int z=-2;z<=16;z++) {
            int d=(int)round(hypot(x,z-7));
            if(d<=9) set(x,44+(9-d)/2,z,d%2==0?BRICKS:MANGROVE_PLANKS);
        }
        box(0,49,7,0,51,7,END_ROD);
        set(0,52,7,GOLD_BLOCK);
        box(-6,1,19,6,6,21,RED_TERRACOTTA);
        box(-7,7,18,7,7,22,WAXED_CUT_COPPER);
        box(-2,1,17,2,5,22,AIR);
        for(int x:new int[]{-5,-4,4,5}) box(x,3,21,x,4,21,LIGHT_BLUE_STAINED_GLASS);
        box(-2,6,21,1,13,22,MANGROVE_PLANKS);
        site.plaque(-117,13,23,Direction.SOUTH,4,4,2);
        site.plaque(-117,9,23,Direction.SOUTH,4,4,1);
    }

    private void court() {
        box(-27,0,-4,27,0,31,SMOOTH_SANDSTONE);
        box(-4,0,17,4,0,31,CUT_SANDSTONE);
        for(int s:new int[]{-1,1}) {
            for(int i=0;i<3;i++) {
                int x=s*(17+i*4);
                box(x,1,6,x,3,6,OAK_LOG);
                set(x,3,7,TARGET);
            }
            site.tree(s*24-115,0,24,9,false);
            site.lamp(s*9-115,0,26);
        }
    }
}
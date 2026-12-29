package com.projetoshinobi.village;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Academia de dois andares com pátio aberto para o sul. */
final class Academy {
    private final NorthAxis site;

    private Academy(NorthAxis site) { this.site=site; }
    private void set(int x,int y,int z,Block b) {site.put(x-115,y,z,b);}
    private void box(int x,int y,int z,int x1,int y1,int z1,Block b) {
        site.box(x-115,y,z,x1-115,y1,z1,b);
    }

    static void build(NorthAxis site) {
        var a=new Academy(site);
        a.wing(-23,23,-29,-7,2);
        a.wing(-23,-13,-6,21,1);
        a.wing(13,23,-6,21,1);
        a.rooms();
        a.court();
    }

    private void wing(int left,int right,int back,int front,int floors) {
        for(int f=0;f<floors;f++) {
            int y=f*9;
            box(left,y,back,right,y,front,BIRCH_PLANKS);
            for(int x=left;x<=right;x++) for(int z=back;z<=front;z++) {
                int dx=min(x-left,right-x),dz=min(z-back,front-z);
                if (dx!=0 && dz!=0) continue;
                boolean post=dx+dz==0 || (dx==0?z-back:x-left)%5==0;
                box(x,y+1,z,x,y+8,z,post?STRIPPED_MANGROVE_LOG:WHITE_TERRACOTTA);
                if (!post) box(x,y+3,z,x,y+5,z,LIGHT_BLUE_STAINED_GLASS);
                set(x,y+1,z,RED_TERRACOTTA);
                set(x,y+7,z,DARK_OAK_PLANKS);
                if (post) set(x,y+6,z,STRIPPED_OAK_LOG);
            }
            for(int x=left-2;x<=right+2;x++) for(int z=back-2;z<=front+2;z++) {
                int d=min(min(x-left,right-x),min(z-back,front-z));
                if(d<0) {
                    set(x,y+7,z,DARK_OAK_PLANKS);
                    set(x,y+8,z,RED_NETHER_BRICKS);
                }
                if(f==floors-1) {
                    int h=y+9+min(6,(d+2)/2);
                    set(x,h-1,z,DARK_OAK_PLANKS);
                    set(x,h,z,d<=-2||d>=10?DARK_PRISMARINE:RED_TERRACOTTA);
                    if(d%2==0 && d<10) set(x,h+1,z,BRICK_SLAB);
                    if(d>=10) set(x,h+1,z,DARK_PRISMARINE_SLAB);
                }
            }
            box(left,y+8,back,right,y+8,front,DARK_OAK_PLANKS);
            for(int x=left+3;x<right;x+=6) for(int z=back+3;z<front;z+=6) set(x,y+8,z,SEA_LANTERN);
        }
    }

    private void rooms() {
        box(-3,1,-8,3,5,-5,AIR);
        for(int sign:new int[]{-1,1}) {
            for(int x:new int[]{-18,18}) box(x-1,1,-7,x+1,5,-6,AIR);
            box(13*sign,1,4,13*sign,5,7,AIR);
            box(14*sign,1,0,14*sign,4,2,BOOKSHELF);
            for(int z=10;z<=17;z+=4) {
                box(sign*18-2,1,z,sign*18+2,1,z,SPRUCE_SLAB);
                for(int x=-2;x<=2;x+=2) site.stair(sign*18+x-115,1,z+2,SPRUCE_STAIRS,Direction.SOUTH);
            }
            for(int y:new int[]{0,9}) {
                int cx=13*sign;
                box(5*sign,y+1,-28,5*sign,y+7,-8,BIRCH_PLANKS);
                box(5*sign,y+1,-17,5*sign,y+4,-14,AIR);
                box(cx-5,y+2,-28,cx+5,y+5,-28,DARK_PRISMARINE);
                box(cx-3,y+1,-25,cx+3,y+1,-25,SPRUCE_PLANKS);
                set(cx,y+2,-25,LECTERN);
                for(int z=-21;z<=-12;z+=4) for(int dx=-4;dx<=4;dx+=4) {
                    box(cx+dx-1,y+1,z,cx+dx+1,y+1,z,SPRUCE_SLAB);
                    site.stair(cx+dx-115,y+1,z+2,OAK_STAIRS,Direction.SOUTH);
                }
                box(sign*22,y+1,-19,sign*22,y+5,-12,BOOKSHELF);
            }
        }
        box(-2,8,-24,2,9,-19,AIR);
        for (int i=0;i<9;i++) for(int x=-2;x<=2;x++)
            site.stair(x-115,i+1,-16-i,SPRUCE_STAIRS,Direction.NORTH);
        box(-2,0,-14,2,0,-7,RED_WOOL);
        // Frontão sobre o portal, com o ideograma de fogo.
        for(int x=-7;x<=7;x++) {
            int y=21-abs(x)/2;
            box(x,8,-6,x,y,-4,CRIMSON_PLANKS);
            box(x,y+1,-9,x,y+1,-2,DARK_PRISMARINE);
            set(x,y+2,-2,DARK_PRISMARINE_SLAB);
        }
        String[] fire={"....#....","....#....",".#..#..#.","..#.#.#..","....#....","...#.#...","..#...#..","##.....##"};
        for(int j=0;j<fire.length;j++) for(int x=-4;x<=4;x++)
            set(x,18-j,-3,fire[j].charAt(x+4)=='#'?BLACK_CONCRETE:SMOOTH_SANDSTONE);
        for(int s:new int[]{-1,1}) {
            box(s*5,1,-4,s*5,9,-4,DARK_OAK_LOG);
            box(s*5,9,-9,s*5,9,-4,DARK_OAK_LOG);
            set(s*5,6,-3,SHROOMLIGHT);
        }
        box(-7,8,-8,7,8,-3,DARK_PRISMARINE);
        box(-6,9,-7,6,9,-5,DARK_PRISMARINE_SLAB);
    }

    private void court() {
        box(-12,0,-6,12,0,28,SANDSTONE);
        box(-3,0,-6,3,0,32,SMOOTH_SANDSTONE);
        box(-12,0,4,12,0,7,SMOOTH_SANDSTONE);
        for(int s:new int[]{-1,1}) {
            for(int z=10;z<=20;z+=5){
                int x=s*9;
                box(x,1,z,x,2,z,OAK_LOG);
                set(x,3,z,TARGET);
            }
            site.tree(s*19-115,0,26,6,true);
            site.lamp(s*5-115,0,24);
            for(int i=4;i<=26;i++){
                box(i*s,1,31,i*s,4,31,SMOOTH_QUARTZ);
                set(i*s,5,31,DARK_PRISMARINE_SLAB);
            }
            box(26*s,1,-31,26*s,4,31,WHITE_TERRACOTTA);
            box(26*s,5,-31,26*s,5,31,DARK_PRISMARINE_SLAB);
            box(s*4,1,29,s*4,8,32,STRIPPED_MANGROVE_LOG);
            set(s*3,5,32,SHROOMLIGHT);
        }
        for (int s:new int[]{-1,1}) {
            for (int z:new int[]{-22,-14,-6,2,10,18}) site.tree(-115+s*30,0,z,7,false);
            for (int x=6;x<=14;x+=4) {
                set(x*s,1,26,MOSS_BLOCK);
                set(x*s,1,25,MOSS_BLOCK);
            }
        }
        box(-7,7,28,7,7,33,DARK_OAK_PLANKS);
        box(-7,8,28,7,8,33,DARK_PRISMARINE);
        box(-6,9,29,6,9,32,DARK_PRISMARINE);
        box(-5,10,30,5,10,31,DARK_PRISMARINE_SLAB);
    }
}

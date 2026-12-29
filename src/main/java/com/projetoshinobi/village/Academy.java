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
        a.rooms();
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
            if(y==0) classroom(sign*14,y);
            else box(sign*4,y+1,-12,sign*4,y+4,-10,AIR);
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

    private void desk(int x,int y,int z) {
        box(x-2,y+1,z,x+2,y+1,z,SPRUCE_PLANKS);
        box(x-2,y+2,z,x+2,y+2,z,OAK_SLAB);
        site.stair(x-115,y+1,z-2,SPRUCE_STAIRS,Direction.NORTH);
        set(x+2,y+2,z,BOOKSHELF);
    }

    private void rooms() {
        // Torre: atendimento de missões, diretoria e sala dos jounin.
        for(int s:new int[]{-1,1}) {
            desk(s*7,0,7);
            box(s*8,1,3,s*8,4,7,BOOKSHELF);
            for(int z=10;z<=14;z++) site.stair(s*7-115,1,z,OAK_STAIRS,s<0?Direction.WEST:Direction.EAST);
            box(s*4,14,8,s*4,14,12,RED_WOOL);
            box(s*5,14,8,s*5,15,12,RED_WOOL);
            box(s*4,14,1,s*4,17,5,BOOKSHELF);
            set(s*6,1,8,LECTERN);
        }
        box(-3,14,6,3,14,14,CYAN_CARPET);
        desk(0,13,4);
        box(-2,27,7,2,27,9,DARK_OAK_PLANKS);
        set(0,28,8,SEA_LANTERN);
        set(0,29,8,TINTED_GLASS);
        set(0,27,11,RED_WOOL);
        set(4,27,11,DECORATED_POT);

        // Andar intermediário: quatro salas com entradas independentes.
        for(int c:new int[]{-14,14}) {
            box(c-9,14,-19,c+9,24,-19,WHITE_CONCRETE);
            box(c-9,18,-19,c+9,18,-19,DARK_OAK_PLANKS);
            for(int z:new int[]{-24,-12}) set(c,19,z,LIGHT);
        }
        // Professores e entrevistas
        for(int x:new int[]{-20,-12}) for(int z:new int[]{-26,-22}) desk(x,13,z);
        box(-23,14,-30,-7,17,-30,BOOKSHELF);
        box(-20,14,-16,-10,14,-16,SPRUCE_PLANKS);
        box(-20,15,-16,-10,15,-16,OAK_SLAB);
        for(int x=-19;x<=-11;x+=4) site.stair(x-115,14,-17,SPRUCE_STAIRS,Direction.NORTH);
        site.stair(-130,14,-12,OAK_STAIRS,Direction.SOUTH);
        // Armazém de material esportivo
        for(int x=10;x<=22;x+=4) {
            box(x,14,-30,x+2,16,-28,BARREL);
            box(x,14,-23,x,15,-23,OAK_LOG);
            set(x,16,-23,TARGET);
            box(x+1,14,-22,x+2,14,-21,RED_WOOL);
        }
        // Enfermaria
        box(7,14,-18,22,15,-18,BIRCH_PLANKS);
        box(18,16,-18,22,17,-18,BOOKSHELF);
        box(7,14,-18,8,17,-18,IRON_BLOCK);
        for(int x:new int[]{13,19}) {
            box(x,14,-13,x+2,14,-8,SMOOTH_QUARTZ);
            box(x,15,-13,x+2,15,-12,WHITE_WOOL);
            box(x,15,-11,x+2,15,-8,LIGHT_BLUE_CARPET);
            box(x-1,14,-14,x-1,20,-11,CYAN_STAINED_GLASS);
            box(x-1,21,-14,x-1,21,-8,DARK_OAK_PLANKS);
        }
        // Prova chuunin: nove fileiras de três bancadas. Artes na ala leste.
        for(int c:new int[]{-14,14}) {
            box(c-6,29,-30,c+6,34,-30,DARK_OAK_PLANKS);
            box(c-5,30,-30,c+5,33,-30,BLACK_CONCRETE);
            for(int z=-25;z<=-9;z+=2) {
                if(c>0&&z%4!=-1) continue;
                for(int x=c-8;x<=c+8;x++) {
                    if(abs(c-x)==3) continue;
                    set(x,27,z,c<0?BIRCH_PLANKS:OAK_PLANKS);
                    site.stair(x-115,27,z+1,SPRUCE_STAIRS,Direction.SOUTH);
                    if(c>0&&(x-c)%6==0) set(x,28,z,LECTERN);
                }
                set(c,32,z,LIGHT);
            }
        }
        for(int i=0;i<7;i++) {
            box(8+i*2,27,-28,9+i*2,27,-28,new Block[]{RED_WOOL,ORANGE_WOOL,YELLOW_WOOL,LIME_WOOL,CYAN_WOOL,BLUE_WOOL,PURPLE_WOOL}[i]);
        }
    }

    private void wing(int left,int right,int back,int front,int h) {
        box(left,0,back,right,0,front,OAK_PLANKS);
        for(int x=left;x<=right;x++) for(int z=back;z<=front;z++) {
            if(x>left&&x<right&&z>back&&z<front) continue;
            boolean beam=(x-left)%5==0&&(z==back||z==front)||(z-back)%5==0&&(x==left||x==right);
            box(x,1,z,x,h,z,beam?DARK_OAK_WOOD:WHITE_TERRACOTTA);
            if(!beam) box(x,3,z,x,5,z,LIGHT_BLUE_STAINED_GLASS);
        }
        for(int j=0;j<4;j++)
            box(left-2+j,h+j,back-2+j,right+2-j,h+j,front+2-j,j==0?MANGROVE_PLANKS:BRICKS);
        for(int z=back+3;z<front;z+=5) {
            box(left,h-1,z,right,h-1,z,DARK_OAK_WOOD);
            set((left+right)/2,h-1,z,SEA_LANTERN);
        }
    }

    private void court() {
        box(-33,0,-4,33,0,49,SMOOTH_SANDSTONE);
        box(-4,0,17,4,0,50,CUT_SANDSTONE);
        for(int s:new int[]{-1,1}) {
            for(int z=-31;z<=50;z++) {
                int x=s*35;
                box(x,1,z,x,5,z,z%7==0?MANGROVE_WOOD:WHITE_TERRACOTTA);
                set(x,1,z,STONE_BRICKS);
                set(x,6,z,BRICKS);
            }
            for(int i=8;i<=35;i++) {
                box(i*s,1,50,i*s,4,50,i%7==1?MANGROVE_WOOD:WHITE_TERRACOTTA);
                set(i*s,5,50,BRICKS);
            }
            for(int i=0;i<3;i++) {
                int x=s*(17+i*4);
                box(x,1,6,x,3,6,OAK_LOG);
                set(x,3,7,TARGET);
            }
            site.lamp(s*9-115,0,26);
            site.lamp(s*7-115,0,50);
        }
        wing(-32,-19,13,24,8);
        box(-19,1,17,-19,4,20,AIR);
        for(int x=-31;x<=-22;x+=3) {
            box(x,1,14,x+1,3,15,BARREL);
            box(x,1,22,x+1,4,23,BOOKSHELF);
            set(x,4,15,GRINDSTONE);
        }
        set(-25,5,18,LIGHT);
        wing(16,32,13,43,13);
        box(16,1,23,16,5,29,AIR);
        for(int x:new int[]{18,29}) for(int z=16;z<=41;z+=5)
            box(x,1,z,x,12,z,STRIPPED_DARK_OAK_LOG);
        for(int z=17;z<41;z+=6) set(24,6,z,LIGHT);
        box(17,7,14,31,7,18,SPRUCE_PLANKS);
        box(17,8,18,28,8,18,OAK_FENCE);
        for(int i=0;i<7;i++) for(int x=30;x<=31;x++)
            site.stair(x-115,i+1,25-i,SPRUCE_STAIRS,Direction.NORTH);
        for(int x=20;x<=27;x++) for(int z=22;z<=36;z++)
            if(x==20||x==27||z==22||z==36) set(x,0,z,DARK_OAK_PLANKS);
        swing();
    }

    private void swing() {
        var leaf=OAK_LEAVES.defaultBlockState().setValue(
            net.minecraft.world.level.block.state.properties.BlockStateProperties.PERSISTENT,true);
        for(int x=-32;x<=-12;x++) for(int z=26;z<=46;z++) {
            double r=hypot(x+24,z-36);
            if(r<7+sin(x*z)) set(x,0,z,r<3?ROOTED_DIRT:MOSS_BLOCK);
        }
        box(-25,1,35,-23,12,37,OAK_WOOD);
        for(int i=0;i<5;i++) {
            box(-25-i,1,36,-24-i,5-i,36,OAK_WOOD);
            box(-24,1,36+i,-24,5-i,36+i,OAK_WOOD);
            box(-23+i,6+i,36,-21+i,8+i,36,OAK_WOOD);
        }

        for(int i=0;i<9;i++) {
            int x=-23+(int)round(7*cos(i*2.4)),z=36+(int)round(6*sin(i*2.4)),h=12+i%4;
            for(int t=0;t<=7;t++) set(-24+(x+24)*t/7,10+(h-10)*t/7,36+(z-36)*t/7,OAK_WOOD);
            for(int a=-5;a<=5;a++) for(int d=-5;d<=5;d++) for(int j=-3;j<=3;j++)
                if(a*a+d*d+2*j*j<23+3*sin(a+2*d+j)) site.put(x+a-115,h+j,z+d,leaf);
        }
        box(-23,9,36,-13,9,36,OAK_WOOD);
        for(int x=-18;x<=-16;x++) site.put(x-115,2,36,OAK_SLAB.defaultBlockState()
                .setValue(net.minecraft.world.level.block.SlabBlock.TYPE,net.minecraft.world.level.block.state.properties.SlabType.TOP));
        for(int x:new int[]{-18,-16}) box(x,3,36,x,8,36,IRON_CHAIN);
    }
}
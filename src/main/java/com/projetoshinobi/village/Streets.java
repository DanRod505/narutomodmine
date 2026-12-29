package com.projetoshinobi.village;

import java.util.Random;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Trecho central da planta V2. Origem em 464, 97, 416. */
final class Streets {
    private final NorthAxis b;
    private final Random rng=new Random(260190);
    private final int[][] grid=new int[321][191];
    private static final Block[] TILE={BRICKS,PRISMARINE_BRICKS,RED_TERRACOTTA,
        WAXED_WEATHERED_CUT_COPPER,RED_SANDSTONE,DEEPSLATE_TILES,GREEN_TERRACOTTA};
    private static final Block[] WALL={WHITE_TERRACOTTA,SMOOTH_SANDSTONE,
        WHITE_CONCRETE,SMOOTH_SANDSTONE,YELLOW_TERRACOTTA,TERRACOTTA};
    private static final Block[] CLOTH={RED_WOOL,CYAN_WOOL,ORANGE_WOOL,BLUE_WOOL,GREEN_WOOL};
    private Streets(NorthAxis b){this.b=b;}

    static void build(NorthAxis b) {
        Streets s=new Streets(b);
        s.layout();
        s.district();
    }

    private int at(int x,int z) {
        if(abs(x)>153 || z< -30 || z>144) return -1;
        return grid[x+160][z+40];
    }
    private void mark(int x,int z,int n){grid[x+160][z+40]=n;}
    private void reserve(int x,int z,int w,int d) {
        for(int i=x-w;i<=x+w;i++) for(int j=z-d;j<=z+d;j++)
            if(at(i,j)>=0) mark(i,j,-1);
    }

    private void road(int width,int... p) {
        for(int k=2;k<p.length;k+=2) {
            int a=p[k-2],c=p[k-1],dx=p[k]-a,dz=p[k+1]-c;
            int n=max(abs(dx),abs(dz));
            for(int j=0;j<=n;j++) {
                int x=a+(int)round(dx*j/(double)n),z=c+(int)round(dz*j/(double)n);
                for(int u=-width;u<=width;u++) for(int v=-width;v<=width;v++) {
                    if(u*u+v*v>width*width+1) continue;
                    if(at(x+u,z+v)>=0) mark(x+u,z+v,max(at(x+u,z+v),width));
                }
            }
        }
    }

    private void layout(){
        reserve(0,24,68,56);
        reserve(-115,9,35,41);
        for(int s:new int[]{-1,1}) {
            // Leito principal e primeiro anel, desviado ao redor da escola e do hospital.
            road(4,0,102,s*76,91,s*84,89,s*105,65,s*113,61,s*153,50);
            road(3,s*27,110,s*55,101,s*79,88,s*99,65,s*115,57);
            road(3,s*94,79,s*127,106,s*152,125);
            road(3,s*57,98,s*84,142);
            road(3,s*30,109,s*38,144);
            road(1,s*11,141,s*26,138,s*48,125,s*62,129,s*73,121,s*88,110,s*106,90,s*125,70,s*129,59);
            road(1,s*101,82,s*149,82,s*149,132,s*101,132,s*101,82);
            road(2,s*73,-30,s*73,83);
            road(1,s*112,61,s*114,82);
            road(1,s*72,58,s*95,58);
            road(1,s*44,104,s*49,119,s*71,137);
        }
        road(2,-148,55,-115,55,-88,55);
        road(3,-115,51,-115,64);
        road(3,82,-30,82,91);
        road(3,147,-30,147,51);
        road(3,82,23,111,25,147,23);
        road(2,82,-27,148,-27);
        road(2,82,40,110,44,147,51);
        road(1,106,25,106,57);
        road(1,128,24,131,51);
        road(1,90,57,110,58);
        road(7,0,80,0,144);
        for(int x=-153;x<=153;x++) for(int z=-30;z<=144;z++) {
            int t=at(x,z);
            if(t<0) continue;
            double radius=hypot(x,(z-103)*1.49);
            if(radius<=27) {
                b.put(x,0,z,radius>25||abs(radius-17)<.75?TERRACOTTA:SMOOTH_SANDSTONE);
                mark(x,z,4);
            } else if(abs(x)<=10 && z>=75) mark(x,z,7);
            else if(t>0) {
                b.put(x,0,z,t==1?PACKED_MUD:(x*17+z*7)%31==0?CUT_SANDSTONE:SMOOTH_SANDSTONE);
            } else {
                boolean edge=false;
                for(Direction d:Direction.Plane.HORIZONTAL)
                    if(at(x+d.getStepX(),z+d.getStepZ())>=3) edge=true;
                b.put(x,0,z,edge?STONE_BRICKS:rng.nextInt(10)==0?PACKED_MUD:SANDSTONE);
            }
        }
    }

    private boolean free(int x,int z,int r) {
        for(int i=x-r;i<=x+r;i++) for(int j=z-r;j<=z+r;j++)
            if(at(i,j)!=0) return false;
        return true;
    }

    private void district() {
        // Os marcos fixos têm prioridade sobre o preenchimento dos lotes comuns.
        hospital();
        for(int i=0;i<5;i++) house(77,-22+i*17,3,2+i%2,(i+2)%7,1,0);
        for(int x:new int[]{92,137}) house(x,16,4,2,1,0,0);
        house(-83,78,6,2,0,0,1);   // Yakiniku Q
        house(92,75,5,2,0,2,2);    // Sakura
        house(84,100,5,2,4,2,3);   // Doces
        house(-23,123,6,1,0,1,4);  // Ichiraku
        house(24,123,6,2,5,3,5);   // Ferramentas
        house(57,130,5,2,3,0,6);   // Floricultura
        house(-49,135,7,4,4,1,7);  // Apartamento
        for(int s:new int[]{-1,1}) {
            for(int z:new int[]{89,111}) b.tree(s*24,0,z,8,true);
            reserve(s*24,89,4,4);
            for(int z:new int[]{88,111}) b.lamp(s*17,0,z);
            b.lamp(11*s,0,136);
            for(int i=0;i<3;i++) {
                int x=s*(33+i*16), z=87-i*2;
                b.tree(x,0,z,7,i==1);
                reserve(x,z,3,3);
            }
        }
        // As saídas das lojas ficam livres até o meio da rua.
        reserve(-14,123,2,4);
        reserve(15,123,2,4);
        reserve(-83,87,3,2);
        reserve(57,139,3,2);
        // Lotes fixos pela seed, com espaço de circulação entre as fachadas.
        int count=0;
        for(int r=7;r>=3;r--) for(int pass=0;pass<12000;pass++) {
            int x=rng.nextInt(299)-149,z=rng.nextInt(172)-29;
            if(!free(x,z,r)) continue;
            int rot=0,nearest=14;
            for(int d=0;d<4;d++) for(int j=r+1;j<nearest;j++) {
                int u=x+(d==1?j:d==3?-j:0),v=z+(d==0?j:d==2?-j:0);
                if(at(u,v)>0){nearest=j;rot=d;}
            }
            if(nearest==14) continue;
            int floors=rng.nextInt(3)+2;
            if(r==3 || abs(x)<45 || abs(x+115)<18 && z<85) floors=min(2,floors);
            house(x,z,r,floors,rng.nextInt(TILE.length),rot,0);
            count++;
        }
        com.mojang.logging.LogUtils.getLogger().info("Planta V2: {} prédios complementares",count);
        for(int n=0;n<850;n++) {
            int x=rng.nextInt(299)-149,z=rng.nextInt(166)-24;
            if(!free(x,z,2)) continue;
            if(rng.nextInt(2)==0) b.tree(x,0,z,6+rng.nextInt(4),rng.nextInt(6)==0);
            else b.lamp(x,0,z);
            reserve(x,z,3,3);
        }
        for(int s:new int[]{-1,1}) {
            line(s,33,94);
            line(s,98,60);
        }
    }

    private void line(int s,int x,int z) {
        for(int i=x;i<=x+26;i++) {
            int v=z;
            if(at(s*i,v)<0) continue;
            int t=(i-x)%13;
            if(t==0 && at(s*i,v-2)>=0 && at(s*i,v+2)>=0) {
                b.box(s*i,1,v,s*i,10,v,SPRUCE_LOG);
                b.box(s*i,9,v-2,s*i,9,v+2,DARK_OAK_WOOD);
                b.put(s*i,8,v+2,LANTERN);
            }
            for(int side:new int[]{-1,1}) if(at(s*i,v+side)>=0)
                b.put(s*i,10,v+side,BLACK_STAINED_GLASS_PANE.defaultBlockState()
                    .setValue(BlockStateProperties.WEST,true).setValue(BlockStateProperties.EAST,true));
        }
    }

    private int cx,cz,turn;
    private int x(int u,int v){return cx+switch(turn){case 1->v;case 2->-u;case 3->-v;default->u;};}
    private int z(int u,int v){return cz+switch(turn){case 1->-u;case 2->-v;case 3->u;default->v;};}
    private void p(int u,int y,int v,Block type){b.put(x(u,v),y,z(u,v),type);}
    private void column(int u,int y,int v,int h,Block type){b.box(x(u,v),y,z(u,v),x(u,v),h,z(u,v),type);}

    private void house(int x,int z,int r,int floors,int color,int facing,int kind) {
        cx=x;cz=z;turn=facing;
        reserve(x,z,r+1,r+1);
        boolean round=kind==7||kind==0&&rng.nextInt(3)!=0;
        Block tile=TILE[color],wall=kind==2?WHITE_TERRACOTTA:kind==7?YELLOW_TERRACOTTA:
                kind==0?WALL[rng.nextInt(WALL.length)]:SMOOTH_SANDSTONE;
        Block timber=rng.nextBoolean()?SPRUCE_PLANKS:DARK_OAK_PLANKS;
        int h=floors*6;
        for(int u=-r-1;u<=r+1;u++) for(int v=-r-1;v<=r+1;v++) {
            int a=abs(u),d=abs(v),m=max(a,d);
            int radius=round?(int)round(hypot(u,v)):m;
            if(radius>r+1) continue;
            if(radius==r+1) {
                for(int y=6;y<=h;y+=6) p(u,y,v,tile);
                continue;
            }
            for(int y=0;y<h;y+=6) {
                p(u,y,v,y==0?OAK_PLANKS:BIRCH_PLANKS);
                if(radius==r) {
                    boolean post=(!round&&min(a,d)==r)||min(a,d)%4==2;
                    column(u,y+1,v,y+5,post?timber:wall);
                    if(!post) column(u,y+2,v,y+3,LIGHT_BLUE_STAINED_GLASS);
                    p(u,y+5,v,timber);
                    if(y==0) p(u,1,v,STONE_BRICKS);
                }
            }
            p(u,h,v,tile);
            if(radius==r) p(u,h+1,v,round?tile:STONE_BRICK_SLAB);
            if(round&&radius<r) p(u,h+1,v,SMOOTH_SANDSTONE);
        }
        for(int y=0;y<h;y+=6) {
            p(0,y+5,0,SEA_LANTERN);
            for(int u=-2;u<=2;u++) p(u,y+1,-r+2,u==-2?BARREL:u==2?BOOKSHELF:SPRUCE_SLAB);
            if(y>0 || kind==0) {
                for(int u=-2;u<=2;u++) {
                    p(u,y,r+1,tile);
                    p(u,y+1,r+1,SPRUCE_SLAB);
                }
                p(-2,y+1,r+1,SPRUCE_PLANKS);
                p(-2,y+2,r+1,POTTED_POPPY);
            }
        }
        // Escada de mão junto ao fundo, com abertura nos pisos e acesso à cobertura.
        Direction dir=new Direction[]{Direction.SOUTH,Direction.EAST,Direction.NORTH,Direction.WEST}[turn];
        for(int y=1;y<=h+1;y++) {
            p(0,y,-r,timber);
            b.put(x(0,1-r),y,z(0,1-r),LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,dir));
        }
        int door=kind==4?3:1;
        for(int u=-door;u<=door;u++) column(u,1,r,3,AIR);
        for(int u=-2;u<=2;u++) p(u,4,r+1,tile);
        p(2,3,r+1,LANTERN);
        if(kind>=1&&kind<=6||kind==0&&r>=4&&rng.nextInt(3)==0) shop(r,kind);
        int label=switch(kind){case 4->4;case 1->5;case 5->6;case 6->7;default->0;};
        if(label>0) {
            for(int i=-4;i<=3;i++) column(i,5,r+1,6,timber);
            b.plaque(x(-4,r+2),6,z(-4,r+2),dir,8,2,label);
        }
        Block metal=rng.nextBoolean()?WAXED_CUT_COPPER:POLISHED_ANDESITE;
        column(r+1,1,0,h+2,metal);
        p(r,h+2,0,metal);
        p(r-1,h+2,0,metal);
        if(r>=4 && kind==0 && (abs(cx+cz)%3==1)) {
            for(int i=-r;i<=r;i++) for(int j=-r;j<=r;j++) {
                int m=round?(int)round(hypot(i,j)):max(abs(i),abs(j));
                if(m<r && (i!=0||j>1-r)) p(i,h+1+(r-m)/2,j,tile);
            }
            column(0,h+2+r/2,0,h+4+r/2,IRON_BARS);
        } else if(r>=5&&(round||rng.nextBoolean())) {
            int ox=-1,oz=1;
            for(int u=-2;u<=2;u++) for(int v=-2;v<=2;v++) {
                if(u*u+v*v>6) continue;
                column(ox+u,h+2,oz+v,h+5,WHITE_TERRACOTTA);
                p(ox+u,h+3,oz+v,metal);
                p(ox+u,h+6,oz+v,tile);
            }
            column(-1,h+7,1,h+8,IRON_BARS);
        } else {
            column(2,h+1,0,h+3,BRICKS);
            p(2,h+4,0,STONE_BRICK_SLAB);
        }
        if(round && kind!=0) {
            for(int u=-r;u<=r;u++) for(int v=-r;v<=r;v++)
                if((int)round(hypot(u,v))==r&& (u!=0||v!=-r)) p(u,h+2,v,SPRUCE_SLAB);
        }
    }

    private void shop(int r,int kind) {
        Block cloth=switch(kind) {
            case 1,4->RED_WOOL;case 2,3->PINK_WOOL;case 5->BLUE_WOOL;case 6->GREEN_WOOL;
            default->CLOTH[rng.nextInt(CLOTH.length)];
        };
        for(int i=-3;i<=3;i++) {
            p(i,4,r+1,cloth);
            p(i,4,r,i%2==0?WHITE_WOOL:cloth);
            if(abs(i)>1) p(i,3,r+1,abs(i)==3?RED_STAINED_GLASS:WHITE_WOOL);
            if(kind==4&&i<3) {
                p(i,1,r-1,STRIPPED_SPRUCE_LOG);
                p(i,2,r-1,OAK_SLAB);
                if(i%2==0) p(i,1,r,RED_CARPET);
            }
        }
        for(int sign:new int[]{-1,1}) {
            p(3*sign,2,r+1,SHROOMLIGHT);
            p(3*sign,1,r+1,SPRUCE_FENCE);
            for(int v=-1;v<=2;v++) p(sign*(r-2),1,v,SPRUCE_PLANKS);
            p(sign*(r-2),2,0,switch(kind){
                case 1->SMOKER;case 3->CAKE;case 4->FURNACE;case 5->ANVIL;case 6->POTTED_POPPY;default->BARREL;
            });
            if(kind==6||kind==2) for(int v=-2;v<=2;v++){
                p(sign*(r+1),1,v,OAK_PLANKS);
                p(sign*(r+1),2,v,v%2==0?POTTED_DANDELION:POTTED_POPPY);
            }
        }
    }

    private void hospital(){
        reserve(115,-2,26,21);
        for(int wing=-1;wing<=1;wing++){
            int center=115+wing*16, r=wing==0?12:9, h=wing==0?30:18;
            for(int u=-r-1;u<=r+1;u++) for(int v=-r-1;v<=r+1;v++){
                int d=(int)round(hypot(u,v));
                if(d>r+1) continue;
                int x=center+u,z=-2+v;
                for(int y=0;y<=h;y+=6) {
                    if(d<=r) b.put(x,y,z,SMOOTH_QUARTZ);
                    if(y>0&&d>=r) b.put(x,y,z,PRISMARINE_BRICKS);
                    if(d!=r||y==h) continue;
                    b.box(x,y+1,z,x,y+5,z,WHITE_CONCRETE);
                    if(min(abs(u),abs(v))%4!=2) b.box(x,y+2,z,x,y+4,z,LIGHT_BLUE_STAINED_GLASS);
                }
            }
            for(int y=0;y<h;y+=6) {
                b.put(center,y+5,-2,SEA_LANTERN);
                for(int dx:new int[]{-4,4}) {
                    b.box(center+dx,y+1,-5,center+dx+1,y+1,-2,WHITE_WOOL);
                    b.box(center+dx,y+2,-4,center+dx+1,y+2,-2,LIGHT_BLUE_CARPET);
                }
            }
            for(int y=1;y<=h;y++){
                b.put(center,y,-2-r,WHITE_CONCRETE);
                b.put(center,y,-1-r,LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
            }
        }
        for(int y=1;y<18;y+=6) b.box(97,y,0,133,y+3,2,AIR);
        b.box(112,1,8,118,4,12,AIR);
        b.box(109,5,9,121,5,15,PRISMARINE_BRICKS);
        for(int x:new int[]{109,121}) b.box(x,1,15,x,4,15,QUARTZ_PILLAR);
        b.box(111,8,10,119,16,11,WHITE_CONCRETE);
        b.box(114,9,12,116,15,12,RED_CONCRETE);
        b.box(112,11,12,118,13,12,RED_CONCRETE);
        b.box(112,0,11,118,0,24,SMOOTH_SANDSTONE);
    }
}

package com.projetoshinobi.village;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;

import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Primeiro trecho da planta 1024. Coordenadas locais em blocos, +Z para sul. */
final class NorthAxis {
    static final long SEED = 260190L;
    static final BlockPos BASE = new BlockPos(464, 97, 416);
    static final BlockPos SPAWN = BASE.offset(0, 1, 127);
    private static final VillageCanvas.Area NORTH = new VillageCanvas.Area(-185,-174,185,124);
    private static final VillageCanvas.Area SOUTH = new VillageCanvas.Area(-38,125,38,405);
    private final ServerLevel world;
    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

    private NorthAxis(ServerLevel world) {
        this.world = world;
    }

    static boolean contains(BlockPos p) {
        int x = p.getX() - BASE.getX(), z = p.getZ() - BASE.getZ();
        return p.getY() >= BASE.getY() - 6 && ((abs(x) <= 153 && z >= -40 && z <= 118)
                || abs(x) <= 12 && z >= 80 && z <= 397);
    }

    static void build(ServerLevel level) {
        var b = new NorthAxis(level);
        LogUtils.getLogger().info("Planta V2: preparando a montanha e o eixo norte");
        VillagePlacer.generate(level, BASE, NORTH);
        VillagePlacer.generate(level, BASE, SOUTH);
        b.terrain();
        Monument.carve(b);
        ImportedMansion.placeFacingSouth(level, BASE.offset(0,0,24));
        Office.build(b);
        b.avenue();
        Academy.build(b);
        VillagePlacer.finishLight(level, BASE, NORTH);
        VillagePlacer.finishLight(level, BASE, SOUTH);
        LogUtils.getLogger().info("Planta V2: eixo norte pronto");
    }

    void put(int x, int y, int z, Block b) {
        put(x,y,z,b.defaultBlockState());
    }

    void put(int x, int y, int z, BlockState state) {
        world.setBlock(pos.setWithOffset(BASE,x,y,z),state,VillagePlacer.FLAGS);
    }

    void box(int x, int y, int z, int endX, int endY, int endZ, Block b) {
        for (int i=x; i<=endX; i++)
            for (int j=z; j<=endZ; j++)
                for (int k=y; k<=endY; k++) put(i,k,j,b);
    }

    void plaque(int x,int y,int z,Direction face,int w,int h,int style) {
        Plaques.place(world,BASE.offset(x,y,z),face,w,h,style);
    }

    void stair(int x,int y,int z,Block b,Direction facing) {
        put(x,y,z,b.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,facing));
    }

    // O boulevard atravessa o espigão das cerejeiras e desce para a ponte.
    private static int grade(int z) {
        return max(0, min(21,min((z-131)/4,(312-z)/4)));
    }

    private void terrain() {
        for (int x=-185; x<=185; x++) {
            for (int z=-174; z<=405; z++) {
                int edge = max(abs(x)-153,z-92);
                if (z>=75) edge = min(edge,max(abs(x)-13,z-397));
                if (edge>=32 || (z>124 && abs(x)>38)) continue;
                int wx=BASE.getX()+x,wz=BASE.getZ()+z;
                int old=VillagePlacer.naturalGround(world,wx,wz,pos)-BASE.getY();
                int top=world.getHeight(Heightmap.Types.WORLD_SURFACE,wx,wz)-BASE.getY();
                int target=grade(z);
                if (z>=286 && z<=377 && abs(x)<=13 && old<target-4) {
                    if (top>target) box(x,target+1,z,x,top,z,AIR);
                    continue;
                }
                if (z<-37) target=Monument.surface(x,z,old);
                double blend=min(1.0,max(0,edge)/(z>124?25.0:32.0));
                target=(int)round(target+(old-target)*blend);
                if (blend>=1 || (z<-157 && old==target)) continue;
                if (top>target) box(x,target+1,z,x,top,z,AIR);
                if (target>old) box(x,old+1,z,x,target-1,z,STONE);
                put(x,target,z,GRASS_BLOCK);
                VillagePlacer.fillBelow(world,wx,BASE.getY()+target-1,wz,pos);
            }
        }
    }

    void tree(int x,int y,int z,int height,boolean pink) {
        BlockState leaves=(pink?CHERRY_LEAVES:OAK_LEAVES).defaultBlockState()
                .setValue(BlockStateProperties.PERSISTENT,true);
        box(x,y+1,z,x,y+height,z,pink?CHERRY_LOG:SPRUCE_LOG);
        for (int i=-4;i<=4;i++) for (int j=-4;j<=4;j++) for (int k=-2;k<=3;k++) {
            if (i*i+j*j+2*k*k<=17+(i*13+j*7+x+z)%4 && (i!=0||j!=0||k>0))
                put(x+i,y+height+k,z+j,leaves);
        }
    }

    void lamp(int x,int y,int z) {
        put(x,y+1,z,CHISELED_STONE_BRICKS);
        box(x,y+2,z,x,y+4,z,DARK_OAK_LOG);
        put(x,y+5,z,SHROOMLIGHT);
        put(x,y+6,z,DARK_OAK_SLAB);
    }

    private void avenue() {
        for (int z=75;z<=397;z++) {
            int h=grade(z);
            boolean bridge=z>=286 && z<=377;
            for (int x=-12;x<=12;x++) {
                int dx=abs(x);
                if (bridge && dx<=11) {
                    box(x,h-2,z,x,h-1,z,STONE_BRICKS);
                    if ((z-286)%13<=1 && (dx>=7 || dx<2)) box(x,-51,z,x,h-2,z,STONE_BRICKS);
                }
                if (dx>10) continue;
                Block b=dx==7?POLISHED_ANDESITE:dx>=8?STONE_BRICKS:dx==6?CUT_SANDSTONE:
                        bridge?SPRUCE_PLANKS:(z%12==0?SANDSTONE:SMOOTH_SANDSTONE);
                if (grade(z-1)<h || grade(z+1)<h) {
                    stair(x,h,z,dx>=7?STONE_BRICK_STAIRS:SMOOTH_SANDSTONE_STAIRS,
                            grade(z-1)<h?Direction.SOUTH:Direction.NORTH);
                } else put(x,h,z,b);
                if (bridge && dx==10) {
                    put(x,h+1,z,RED_NETHER_BRICKS);
                    put(x,h+2,z,DARK_OAK_SLAB);
                }
            }
            if ((z-117)%16==0 && z>=117 && z<395) {
                for (int s:new int[]{-1,1}) {
                    lamp(9*s,h,z);
                    if (!bridge && z<284) tree(s*13,h,z+1,7,z>141);
                }
            }
        }
        // Praça, via da Academia e conexão do portão com a avenida.
        for (int x=-147;x<=73;x++) for (int z=50;z<=121;z++) {
            double r=hypot(x,(z-103)*1.49);
            if (r<=27) put(x,0,z,r>25||abs(r-17)<.8?TERRACOTTA:SMOOTH_SANDSTONE);
            else if (x<=-25 && abs(z-(103+min(0,x+25)*.40))<4 && x>=-116
                    || abs(x+115)<=4 && z<=68)
                put(x,0,z,SMOOTH_SANDSTONE);
        }
        box(-119,0,31,-111,0,57,SMOOTH_SANDSTONE);
        for (int s:new int[]{-1,1}) {
            for (int z:new int[]{89,116}) {
                tree(s*23,0,z,8,true);
                lamp(s*18,0,z);
            }
            for (int z=84;z<121;z+=12) tree(s*42,0,z,7,false);
            for (int z=-24;z<=78;z+=15) tree(s*71,0,z,8,z>45);
            for (int x=16;x<=154;x+=13) tree(x*s,0,-36,8+x%4,false);
            for (int x=54;x<=117;x+=9) tree(x*s,0,88+(x%5),7+x%4,false);
            for (int z=-24;z<65;z+=9) tree(139,0,z,9+z%3,false);
            for (int z=-26;z<=65;z+=16) tree(94,0,z,8,true);
            for (int x=10;x<=32;x+=3) {
                box(s*x,1,82,s*x,1,83,MOSS_BLOCK);
                put(s*x,2,82,POPPY);
            }
            for (int z=97;z<=107;z+=10) {
                box(28*s,1,z-3,28*s,1,z+3,SPRUCE_SLAB);
                lamp(30*s,0,z);
            }
            for (int z=226;z<=280;z+=10) tree(s*13,grade(z),z,8,true);
        }
        for (int i=0;i<5;i++) {
            int x=-37-i*16;
            tree(x,0,112-i*6,7,i%2==0);
            lamp(x,0,105-i*6);
        }
    }
}

package com.projetoshinobi.village;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Primeiro trecho da planta 1024. Coordenadas locais em blocos, +Z para sul. */
final class NorthAxis {
    /** Aumente a cada etapa nova da construção. O save guarda a etapa com que o mundo foi criado. */
    static final int STAGE = 10;
    static final BlockPos BASE = new BlockPos(464, 97, 416);
    static final BlockPos SPAWN = BASE.offset(0, 1, 127);
    private static final VillageCanvas.Area NORTH = new VillageCanvas.Area(-185,-174,185,176);
    private static final VillageCanvas.Area SOUTH = new VillageCanvas.Area(-38,177,38,405);
    /** A Academia e a mansão. */
    private static final VillageCanvas.Area BUILDINGS = new VillageCanvas.Area(-152,-36,72,84);
    private final ServerLevel world;
    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
    /** Quando existe, os blocos vão para este rascunho, em posições absolutas, e o mundo não muda. */
    private final @Nullable Map<BlockPos, BlockState> draft;

    private final Set<BlockPos> frames = new HashSet<>();

    private NorthAxis(ServerLevel world, @Nullable Map<BlockPos, BlockState> draft) {
        this.world = world;
        this.draft = draft;
    }

    /** A mansão e a Academia como saem da construção, sem tocar no mundo. Dos letreiros, guarda só o lugar. */
    static NorthAxis draft(ServerLevel level) {
        var b = new NorthAxis(level, new HashMap<>());
        ImportedMansion.placeFacingSouth(b);
        Office.build(b);
        Academy.build(b);
        return b;
    }

    Map<BlockPos, BlockState> blocks() {
        return draft;
    }

    /** Onde ficam as molduras dos letreiros. */
    Set<BlockPos> frames() {
        return frames;
    }

    static void loadBuildings(ServerLevel level) {
        VillagePlacer.generate(level, BASE, BUILDINGS);
    }

    static void finishBuildings(ServerLevel level) {
        VillagePlacer.finishLight(level, BASE, BUILDINGS);
    }

    static boolean contains(BlockPos p) {
        int x = p.getX() - BASE.getX(), z = p.getZ() - BASE.getZ();
        return p.getY() >= BASE.getY() - 6 && ((abs(x) <= 153 && z >= -40 && z <= 144)
                || abs(x) <= 12 && z >= 80 && z <= 397);
    }

    static void build(ServerLevel level) {
        var b = new NorthAxis(level, null);
        LogUtils.getLogger().info("Planta V2: preparando a montanha e o eixo norte");
        VillagePlacer.generate(level, BASE, NORTH);
        VillagePlacer.generate(level, BASE, SOUTH);
        b.terrain();
        Monument.carve(b);
        ImportedMansion.placeFacingSouth(b);
        Office.build(b);
        b.avenue();
        Academy.build(b);
        Streets.build(b);
        Interiors.apply(level, true);
        RoomSigns.apply(level, true);
        VillagePlacer.finishLight(level, BASE, NORTH);
        VillagePlacer.finishLight(level, BASE, SOUTH);
        int people = Residents.settle(level);
        LogUtils.getLogger().info("Planta V2: eixo norte pronto, com {} moradores", people);
    }

    void put(int x, int y, int z, Block b) {
        put(x,y,z,b.defaultBlockState());
    }

    void put(int x, int y, int z, BlockState state) {
        if (draft != null) {
            draft.put(BASE.offset(x,y,z), state);
            return;
        }
        world.setBlock(pos.setWithOffset(BASE,x,y,z),state,VillagePlacer.FLAGS);
    }

    void box(int x, int y, int z, int endX, int endY, int endZ, Block b) {
        for (int i=x; i<=endX; i++)
            for (int j=z; j<=endZ; j++)
                for (int k=y; k<=endY; k++) put(i,k,j,b);
    }

    void plaque(int x,int y,int z,Direction face,int w,int h,int style) {
        if (draft != null) {
            for (int col=0; col<w; col++) for (int row=0; row<h; row++)
                frames.add(BASE.offset(x,y-row,z).relative(face.getCounterClockWise(),col));
            return;
        }
        Plaques.place(world,BASE.offset(x,y,z),face,w,h,style);
    }

    void stair(int x,int y,int z,Block b,Direction facing) {
        put(x,y,z,b.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,facing));
    }

    // O boulevard atravessa o espigão das cerejeiras e desce para a ponte.
    private static int grade(int z) {
        return max(0, min(21,min((z-143)/4,(312-z)/4)));
    }

    private void terrain() {
        for (int x=-185; x<=185; x++) {
            for (int z=-174; z<=405; z++) {
                int edge = max(abs(x)-153,z-144);
                if (z>=75) edge = min(edge,max(abs(x)-13,z-397));
                if (edge>=32 || (z>176 && abs(x)>38)) continue;
                int wx=BASE.getX()+x,wz=BASE.getZ()+z;
                int old=VillagePlacer.naturalGround(world,wx,wz,pos)-BASE.getY();
                int top=world.getHeight(Heightmap.Types.WORLD_SURFACE,wx,wz)-BASE.getY();
                int target=grade(z);
                if (z>=286 && z<=377 && abs(x)<=13 && old<target-4) {
                    if (top>target) box(x,target+1,z,x,top,z,AIR);
                    continue;
                }
                if (z<-37) target=Monument.surface(x,z,old);
                double blend=min(1.0,max(0,edge)/(z>176?25.0:32.0));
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
                    if (!bridge && z>144 && z<284) tree(s*13,h,z+1,7,z>141);
                }
            }
        }
        for(int z=226;z<=280;z+=10) for(int s:new int[]{-1,1})
            tree(s*13,grade(z),z,8,true);
        for(int s:new int[]{-1,1}) {
            for(int x=16;x<=154;x+=13) tree(x*s,0,-36,8+x%4,false);
            for(int x=10;x<=32;x+=3) {
                box(s*x,1,82,s*x,1,83,MOSS_BLOCK);
                put(s*x,2,82,POPPY);
            }
        }
    }
}
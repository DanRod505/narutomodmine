package com.projetoshinobi.village;

import static net.minecraft.world.level.block.Blocks.*;

/** No piso superior, o gabinete olha para oeste. A escada antiga continua no lado norte. */
final class Office {
    private Office() {}

    static void build(NorthAxis b) {
        // Preserva o acesso à cobertura e a estrutura externa do arquivo.
        b.box(-14,29,20,14,40,38,AIR);
        for(int x=-14;x<=15;x++) for(int z=20;z<=38;z++) {
            if(Math.hypot(x,z-29)<17.5) b.put(x,28,z,BIRCH_PLANKS);
        }
        for(int u=-12;u<=12;u++) {
            int edge=(int)Math.round(Math.sqrt(19*19-u*u));
            for(int x=edge-2;x<=edge+1;x++) {
                b.box(x,29,29+u,x,40,29+u,AIR);
                if(x==edge || x==edge-1){
                    b.box(x,29,29+u,x,30,29+u,SMOOTH_SANDSTONE);
                    b.box(x,31,29+u,x,38,29+u,u%5==0?STRIPPED_SPRUCE_LOG:GLASS);
                    b.box(x,39,29+u,x,40,29+u,DARK_OAK_PLANKS);
                }
            }
        }
        for(int u=-9;u<=9;u++) {
            b.box(-10,28,29+u,11,28,29+u,Math.abs(u)==9?STRIPPED_OAK_LOG:LIME_TERRACOTTA);
            int inset=Math.max(0,Math.abs(u)-6);
            b.box(-2+inset,29,29+u,1+inset,31,29+u,STRIPPED_MANGROVE_LOG);
            b.box(-2+inset,32,29+u,1+inset,32,29+u,DARK_OAK_SLAB);
        }
        b.box(4,29,27,6,30,31,SMOOTH_QUARTZ);
        b.box(6,31,27,6,34,31,WHITE_WOOL);
        b.box(6,35,28,6,35,30,SMOOTH_QUARTZ_SLAB);
        for(int s:new int[]{-1,1}) {
            b.box(4,31,29+2*s,5,31,29+2*s,SPRUCE_SLAB);
            b.box(-1,32,29+5*s,1,32,29+6*s,s>0?DARK_PRISMARINE:STRIPPED_OAK_LOG);
            b.box(-1,33,29+5*s,1,33,29+6*s,SMOOTH_QUARTZ_SLAB);
            b.put(1,33,29+5*s,BOOKSHELF);
            for(int i=0;i<5;i++){
                b.box(-4,29+i,29+s*9,-3,29+i,29+s*9,
                        i%2==0?BONE_BLOCK:s>0?DARK_OAK_PLANKS:DARK_PRISMARINE);
                b.put(-5,29+i,29+s*9,i%2==0?BONE_BLOCK:STRIPPED_SPRUCE_LOG);
            }
            for(int j=-1;j<=1;j++) {
                b.box(j*6,40,29+s*7,j*6+1,40,29+s*7,SEA_LANTERN);
            }
            b.box(-10,29,29+7*s,-6,29,29+7*s,SPRUCE_SLAB);
        }
        b.box(-2,29,27,-2,31,31,STRIPPED_OAK_LOG);
        for(int z=23;z<=35;z+=3) {
            b.put(-4,32,z,LIGHT);
            b.put(3,34,z,LIGHT);
        }
        // A base antiga continua no rascunho para migrar saves. O selo agora faz parte da mesa.
    }
}

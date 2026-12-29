package com.projetoshinobi.village;

import java.util.Random;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Cinco relevos em pedra, numa falésia estratificada. */
final class Monument {
    private Monument() {}

    private static int front(int x) {
        return -74 - x*x/1000 + (int)round(3*sin(x*.11)+2*sin(x*.27));
    }

    private static int crest(int x) {
        return (int)round(121 - x*x*.0011 + 3*cos(x*.091) + 2*sin(x*.31));
    }

    static int surface(int x,int z,int old) {
        int f=front(x);
        double back=clamp((z+174)/45.0,0,1);
        int terrace=(int)round(crest(x)+2*sin(z*.25)+sin((z+x)*.19));
        int top=(int)round(old+(terrace-old)*back);
        // A crista afunila nas duas extremidades.
        double taper=clamp((abs(x)-132.0)/38.0,0,1);
        top=(int)round(top*(1-taper)+max(0,old)*taper);
        if (z<=f) return top;
        return max(0,(int)((f-z+16)*1.6));
    }

    private static Block rock(int x,int y) {
        int line=(int)(y+sin(x*.10)*2+sin(x*.03)*4);
        return switch (floorMod(line,23)) {
            case 0,1 -> GRANITE;
            case 2,3,4,5,6 -> TERRACOTTA;
            case 16,17 -> PACKED_MUD;
            default -> TERRACOTTA;
        };
    }

    static void carve(NorthAxis b) {
        Random rng=new Random(260190);
        for (int x=-152;x<=152;x++) {
            int f=front(x);
            int lip=surface(x,f,0);
            for (int y=0;y<=lip;y++) {
                int edge=f+(int)round(1.4*sin(y*.18+x*.06)+cos(y*.43)+max(0,49-y)*(.48+.15*cos(x*.23)));
                if (y<47 && y%7==0 && rng.nextInt(7)==0) {
                    b.put(x,y,edge+1,MOSS_BLOCK);
                }
                b.box(x,y,f-3,x,y,edge,rock(x,y));
                if (y%17==0 && rng.nextInt(8)==0)
                    b.put(x,y,edge+1,MOSS_BLOCK);
            }
        }
        for (int x=-130;x<=130;x+=6+rng.nextInt(4)) {
            int z=front(x)-8-rng.nextInt(9);
            b.tree(x,surface(x,z,0),z,6+rng.nextInt(6),false);
        }
        for (int x=-145;x<=145;x+=5+rng.nextInt(4)) {
            int z=front(x)+24+rng.nextInt(6);
            b.tree(x,0,z,9+rng.nextInt(6),false);
        }

        int[] heights={76,58,85,54,78};
        for (int i=0;i<5;i++) portrait(b,i,(i-2)*52,heights[i]);
        for(int x:new int[]{-82,-47,11}) {
            int z=-115;
            int h=crest(x)+13;
            int r=x==-82?14:10;
            for (int i=-r-1;i<=r+1;i++) for(int k=-r-1;k<=r+1;k++) {
                double d=hypot(i,k);
                if (d<r) b.box(x+i,h-21,z+k,x+i,h,z+k,SMOOTH_QUARTZ);
                if (d<r+1) b.put(x+i,h,z+k,ORANGE_TERRACOTTA);
                if (d<r) b.put(x+i,h+1,z+k,SMOOTH_QUARTZ);
            }
        }
    }

    // Perfis da silhueta em coordenadas do baixo-relevo. Y positivo para cima.
    private static final int[][] HAIR = {
        {-22,-25,-25,9,-22,20,-12,26,0,27,13,24,21,18,24,7,22,-26,17,-18,15,9,-15,9,-17,-17},
        {-23,5,-27,21,-19,17,-22,30,-11,23,-13,35,-3,27,0,37,7,25,13,34,15,24,24,31,22,18,26,23,21,5,15,10,-15,10},
        {-20,0,-25,15,-19,12,-22,24,-14,19,-14,31,-5,23,-5,32,3,24,10,31,11,21,21,26,19,14,25,17,20,0,15,8,13,16,0,12,-13,16,-16,8},
        {-21,-21,-25,6,-27,20,-20,17,-23,30,-10,26,-3,33,5,26,20,30,18,21,25,22,22,4,19,-19,15,-8,14,10,10,5,6,15,6,-1,-4,16,-10,8,-16,1,-17,-14},
        {-18,-29,-24,-11,-24,12,-19,23,-12,28,-6,29,0,25,7,29,16,27,22,20,24,11,21,-20,15,-30,15,2,8,18,0,16,-8,18,-15,1}
    };

    private static boolean inside(int[] points,int x,int y) {
        boolean in=false;
        for(int i=0,j=points.length-2;i<points.length;j=i,i+=2) {
            int a=points[i+1],b=points[j+1];
            if((a>y)!=(b>y) && x<points[i]+(double)(points[j]-points[i])*(y-a)/(b-a)) in=!in;
        }
        return in;
    }

    private static double bump(double x,double y,double w,double h) {
        return exp(-x*x/(w*w)-y*y/(h*h));
    }

    private static void portrait(NorthAxis b,int id,int cx,int cy) {
        int plane=-73-cx*cx/1000;
        for (int x=-26;x<=26;x++) for (int y=-32;y<=37;y++) {
            int u=abs(x);
            boolean hair=inside(HAIR[id],x,y);
            double width=(id==4?16.0:18.0)-max(0,-y-6)*(id==1?.36:.47);
            double face=1-x*x/(width*width)-y*y/615.0;
            boolean ears=u>=15 && u<=20 && y>=-9 && y<3;
            boolean guard=id==1 && u>=15 && u<=20 && y>=-20 && y<=11;
            boolean band=(id==0||id==1) && y>=8-u/10 && y<=15-u/10 && u<=19;
            boolean beard=id==2 && y<-18 && y>=-31+u*2;
            if (!hair&&!ears&&!guard&&!band&&!beard&&face<0) continue;
            double d=8;
            Block stone=SANDSTONE;
            if(face>=0) {
                d=7+13*sqrt(face)+3*bump(u-8,y-5,8,2)+2*bump(u-9,y+5,5,4)
                        -3*bump(u-8,y,6,3)+6*bump(x,y+3,2.4,9)+3*bump(x,y+7,4,2)
                        +2*bump(x,y+17,7,4);
                stone=face<.18?SANDSTONE:SMOOTH_SANDSTONE;
                // Sobrancelha, órbita, pálpebra e olho sem pupila, como pedra talhada.
                int arch=4+min(2,(u-2)/4);
                if (u>=2&&u<=14&&abs(y-arch)<=1) {stone=PACKED_MUD;d+=1;}
                int lid=(u-4)/5;
                if (u>=4&&u<=12&&abs(y-lid)<=2) {
                    stone=abs(y-lid)==2||u==4||u==12?PACKED_MUD:CUT_SANDSTONE;
                    if (y==lid+2) stone=BROWN_TERRACOTTA;
                }
                if(u>=2&&u<=3&&y==-8) stone=PACKED_MUD;
                if(u<=6&&y==-13+(u>4?-1:0)) stone=BROWN_TERRACOTTA;
                if(u<=4&&y==-16) stone=SANDSTONE;
                if(id==0&&u>7&&u<14&&y==u-16) stone=PACKED_MUD;
                if(id==1&&u>6&&u<14&&abs(y+u-4)<1) stone=TERRACOTTA;
                if(id==2&&u>=4&&u<=9&&y==-12+(u-4)/2) stone=PACKED_MUD;
                if(id==4&&u+abs(y-10)<=2) stone=BROWN_TERRACOTTA;
            }
            if(hair) {
                double groove=id==4||id==0?cos((u+y*.12)*1.2):cos(atan2(y,x)*15);
                d=13+min(8,max(0,26-hypot(x,y*.74)))+groove*1.6;
                stone=groove<-.74?PACKED_MUD:id==0?CUT_SANDSTONE:SMOOTH_SANDSTONE;
                if (id==3&&u<=12) d+=3;
            }
            if(guard){d=15-u*.15;stone=u==15?PACKED_MUD:CUT_SANDSTONE;}
            if(band){d=22-u*u*.022;stone=y==8-u/10||y==15-u/10?PACKED_MUD:SMOOTH_SANDSTONE;}
            if(beard){d=15+cos(x*1.3)*1.5;stone=u%3==0?PACKED_MUD:SANDSTONE;}
            int end=plane+(int)round(d);
            b.box(cx+x,cy+y,front(cx+x)-4,cx+x,cy+y,end-1,SANDSTONE);
            b.put(cx+x,cy+y,end,stone);
        }
    }
}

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
        return (int)round(120 - x*x*.00045 + 13*exp(-pow((abs(x)-138)/12.0,2)) + 6*cos(x*.091) + 3*sin(x*.31) + 12*pow(sin(x*.061),8));
    }

    static int surface(int x,int z,int old) {
        int f=front(x);
        double back=clamp((z+174)/45.0,0,1);
        int terrace=(int)round(crest(x)+2*sin(z*.25)+sin((z+x)*.19));
        int top=(int)round(old+(terrace-old)*back);
        // A crista afunila nas duas extremidades.
        double taper=clamp((abs(x)-146.0)/27.0,0,1);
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
                // Espigões verticais prolongam a escarpa até a base dos relevos.
                double ridge=sin(x*.34+y*.028)+.55*cos(x*.61-y*.041)+.4*sin(x*.14+y*.09);
                double foot=clamp((lip-y)/16.0,0,1);
                edge=max(edge,f+(int)round(foot*(11+ridge*3.2+max(0,52-y)*.22)));
                if (y<47 && y%7==0 && rng.nextInt(7)==0) {
                    b.put(x,y,edge+1,MOSS_BLOCK);
                }
                b.box(x,y,f-3,x,y,edge,rock(x,y));
                if(y>12 && y<lip-2) {
                    double seam=ridge+.25*sin(y*.4+x*.9);
                    b.put(x,y,edge,seam>1.35?DRIPSTONE_BLOCK:seam>.45?PACKED_MUD:
                            seam< -1.25?BROWN_TERRACOTTA:rock(x,y));
                }
                if (y%17==0 && rng.nextInt(8)==0)
                    b.put(x,y,edge+1,MOSS_BLOCK);
            }
        }
        for (int x=-130;x<=130;x+=17+rng.nextInt(12)) {
            int z=front(x)-8-rng.nextInt(9);
            b.tree(x,surface(x,z,0),z,6+rng.nextInt(6),false);
        }
        for (int x=-145;x<=145;x+=5+rng.nextInt(4)) {
            int z=front(x)+24+rng.nextInt(6);
            b.tree(x,0,z,9+rng.nextInt(6),false);
        }

        int[] heights={78,62,86,60,81};
        for (int i=0;i<5;i++) portrait(b,i,(i-2)*52,heights[i]);
        trail(b);
        for(int x:new int[]{-82,-47,11}) {
            int z=-107;
            int h=crest(x)+17;
            int r=x==-82?14:10;
            for (int i=-r-1;i<=r+1;i++) for(int k=-r-1;k<=r+1;k++) {
                double d=hypot(i,k);
                if (d<r) b.box(x+i,h-21,z+k,x+i,h,z+k,SMOOTH_QUARTZ);
                if (d<r+1) b.put(x+i,h,z+k,ORANGE_TERRACOTTA);
                if (d<r) b.put(x+i,h+1,z+k,SMOOTH_QUARTZ);
            }
        }
    }

    // Escadaria em zigue-zague no lado oeste, com três patamares.
    private static void trail(NorthAxis b) {
        for(int t=0;t<81;t++) {
            int x=-148+(t/27%2==0?t%27:26-t%27);
            int y=19+t/2;
            int z=-60+t/27*2;
            b.box(x,y-1,front(x)+1,x,y,z,DRIPSTONE_BLOCK);
            b.box(x,y,z-3,x,y,z,SMOOTH_SANDSTONE);
            b.box(x,y+1,z-3,x,y+4,z,AIR);
            b.put(x,y+1,z,OAK_FENCE);
            if(t%9==0) b.put(x,y+2,z,LANTERN);
        }
        for(int x:new int[]{-139,-92,-46,75,123}) {
            int y=x==-139?11:13+abs(x%11),z=front(x)+31;
            b.box(x-5,y-2,z-19,x+5,y,z,PACKED_MUD);
            b.box(x-4,y+1,z-6,x+4,y+5,z,WHITE_TERRACOTTA);
            for(int i=-3;i<=3;i+=3) b.box(x+i,y+2,z,x+i+1,y+3,z,GRAY_STAINED_GLASS);
            for(int j=0;j<3;j++) b.box(x-5,y+6+j,z-7+j,x+5,y+6+j,z+1-j,BRICKS);
        }
    }

    // Perfis da silhueta em coordenadas do baixo-relevo. Y positivo para cima.
    private static final int[][] HAIR = {
        {-22,-25,-25,9,-22,20,-12,26,0,27,13,24,21,18,24,7,22,-26,17,-18,15,9,-15,9,-17,-17},
        {-23,5,-27,21,-19,17,-22,30,-11,23,-13,35,-3,27,0,37,7,25,13,34,15,24,24,31,22,18,26,23,21,5,15,10,-15,10},
        {-20,0,-25,15,-19,12,-22,24,-14,19,-14,31,-5,23,-5,32,3,24,10,31,11,21,21,26,19,14,25,17,20,0,15,8,13,16,0,12,-13,16,-16,8},
        {-19,-19,-23,2,-25,18,-19,15,-23,26,-12,23,-7,30,1,26,14,28,12,23,23,23,20,15,25,16,20,-16,16,-21,15,5,11,13,12,4,2,16,5,-3,-5,15,-12,5,-11,13,-16,-1,-17,-15},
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
        int plane=-72-cx*cx/1000;
        // Ombros de rocha, afunilados junto à mandíbula e abertos no sopé.
        for(int x=-26;x<=26;x++) for(int h=6;h<cy+26;h++) {
            double v=cy-h;
            double flute=sin(.61*x+.042*v)+.65*sin(.29*x-.14*v);
            int end=plane+(int)round(14+flute*1.55+max(0,v-21)*.13+5*bump(x,0,15,1));
            int start=front(cx+x);
            if(end<start) continue;
            Block mineral=flute<-.8?TERRACOTTA:flute<.15?DRIPSTONE_BLOCK:PACKED_MUD;
            b.box(cx+x,h,start,cx+x,h,end,mineral);
        }
        for (int x=-26;x<=26;x++) for (int y=-32;y<=37;y++) {
            int u=abs(x);
            boolean hair=inside(HAIR[id],x,y);
            double width=(id==4?16.8:id==0?19.3:18.4)-max(0,-y-7)*(id==0?.24:id==4?.55:.39);
            double face=1-x*x/(width*width)-y*y/(id==4?680.0:id==1?570.0:640.0);
            boolean ears=u>=15 && u<=20 && y>=-9 && y<3;
            boolean guard=id==1 && u>=15 && u<=20 && y>=-20 && y<=11;
            boolean band=(id==0||id==1) && y>=8-u/10 && y<=15-u/10 && u<=19;
            boolean beard=id==2 && y<-18 && y>=-31+u*2;
            if (!hair&&!ears&&!guard&&!band&&!beard&&face<0) continue;
            double d=13;
            Block stone=SANDSTONE;
            if(face>=0) {
                d=12+11*sqrt(face)+2.3*bump(u-8,y-5,8,2)+2*bump(u-9,y+5,5,4)
                        -3*bump(u-8,y,6,3)+(id==4?4.5:6.5)*bump(x,y+3,2.8,9)+3*bump(x,y+7,4,2)
                        +2*bump(x,y+17,7,4);
                stone=face<.18?SANDSTONE:SMOOTH_SANDSTONE;
                // Sobrancelha, órbita, pálpebra e olho sem pupila, como pedra talhada.
                double slope=id==2?.44:id==4?.27:id==0?.09:.21;
                int arch=(int)round(4+(min(11,u)-7)*slope-max(0,u-11)*.45);
                if (u>=2&&u<=14&&abs(y-arch)<=(id==4?0:1)) {
                    stone=y==arch?BROWN_TERRACOTTA:PACKED_MUD;
                    d+=.7;
                }
                int lid=(int)round((u-8)*slope*.62);
                double almond=pow((u-8)/5.1,2)+pow((y-lid)/2.5,2);
                if (almond<=1.4) {
                    stone=almond>.79?(y>=lid?BROWN_TERRACOTTA:PACKED_MUD):BONE_BLOCK;
                    d+=1.5*(1-almond);
                }
                if(u<=4&&y==-8+u/3) {stone=u==0?PACKED_MUD:BROWN_TERRACOTTA;d-=1;}
                if(u<=6&&y==-13-(u>=5?1:0)+(id==2&&u<=2?1:0)) {
                    stone=BROWN_TERRACOTTA;d-=1;
                }
                if(u<=4&&y==-15) {stone=PACKED_MUD;d+=.5;}
                if(id==3&&u>8&&u<15&&(y==u-16||y==u-19)) stone=PACKED_MUD;
                if(id==0&&u>7&&u<14&&y==u-16) stone=PACKED_MUD;
                if(id==1&&u>6&&u<14&&abs(y+u-4)<1) stone=TERRACOTTA;
                if(id==2&&u>=4&&u<=9&&y==-12+(u-4)/2) stone=PACKED_MUD;
                if(id==4&&u+abs(y-10)<=2) stone=BROWN_TERRACOTTA;
            }
            if(hair) {
                double groove=id==4||id==0?cos((u+y*.15+sin(y*.18))*1.0):cos(atan2(y+8,x)*11+.07*x);
                d=15+min(9,max(0,31-hypot(x,y*.74)))+groove*1.25;
                stone=groove<-.74?PACKED_MUD:id==0?CUT_SANDSTONE:SMOOTH_SANDSTONE;
                if (id==3&&u<=12) d+=3;
            }
            if(guard){d=23-u*.16;stone=u==15?PACKED_MUD:CUT_SANDSTONE;}
            if(band){d=26-u*u*.019;stone=y==8-u/10||y==15-u/10?PACKED_MUD:SMOOTH_SANDSTONE;}
            if(beard){d=21+cos(x*1.3)*1.5;stone=u%3==0?PACKED_MUD:SANDSTONE;}
            int end=plane+(int)round(d-x*cx*.0013);
            b.box(cx+x,cy+y,front(cx+x)-4,cx+x,cy+y,end-1,SANDSTONE);
            b.put(cx+x,cy+y,end,stone);
            // Remove apenas a rocha que invadiria o perfil talhado.
            int outer=max(front(cx+x)+20,plane+23);
            if(end<outer) b.box(cx+x,cy+y,end+1,cx+x,cy+y,outer,AIR);
            if(x%6==0 && y%6==0 && y<9) b.put(cx+x,cy+y,end+1,LIGHT);
        }
    }
}

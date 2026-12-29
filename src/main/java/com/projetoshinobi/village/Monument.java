package com.projetoshinobi.village;

import java.util.Random;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Cinco relevos originais em pedra, numa falésia estratificada. */
final class Monument {
    private Monument() {}

    private static int front(int x) {
        return -74 - x*x/1000 + (int)round(3*sin(x*.11)+2*sin(x*.27));
    }

    private static int crest(int x) {
        return (int)round(116 - x*x*.0011 + 3*cos(x*.091) + 2*sin(x*.31));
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
            case 0,1 -> BROWN_TERRACOTTA;
            case 2,3,4,5,6 -> TERRACOTTA;
            case 16,17 -> PACKED_MUD;
            default -> DRIPSTONE_BLOCK;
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
        for (int i=0;i<5;i++) portrait(b,i,(i-2)*53,76-abs(i-2)*3);
    }

    private static double hill(double x,double y,double w,double h) {
        return exp(-x*x/(w*w)-y*y/(h*h));
    }

    private static void portrait(NorthAxis b,int id,int cx,int cy) {
        int plane=-71-cx*cx/1000;
        for (int x=-25;x<=25;x++) for (int y=-37;y<=32;y++) {
            double u=abs(x);
            double jaw=(id==2?20:id==4?17.5:18.7)-max(0,-y-8)*(id==2?.31:.46);
            double shape=1-x*x/(jaw*jaw)-y*y/625.0;
            double radius=hypot(x,(y-3)*.86);
            double wave=sin(atan2(y-3,x)*(9+id)+id);
            double hairline=14+sin(x*.30+id)*2 - (id==2?abs(x)*.37:0);
            boolean side=u>=16 && y>-(id==0||id==4?27:7);
            boolean hair=(side || y>=hairline) && radius<22.5+wave*(id==1?3:1.6);
            if ((id==0||id==4) && u>=16 && u<=21+2*cos(y*.3) && y>-26) hair=true;
            if (id==0) hair=(u>=16 && u<=22 && y>=-31 || y>=11 && radius<23);
            if (id==2) hair=(y>=13 && radius<22 || u>=17 && u<21 && y>=-8 && y<=14);
            if (id==3) hair=radius<22+2*sin(x*.48) && y>=11+.28*x;
            if (id==4) hair=(u>15 && u<=21 && y>=-29 && y<=18) || (radius<23 && y>=17-u*.65);
            boolean neck=y<-15 && u<min(23,10+(-y-16)*.69);
            boolean ear=u>16 && u<=20 && y>=-7 && y<=2;
            if (shape<0 && !hair && !neck && !ear) continue;
            int depth=7;
            Block stone=SMOOTH_SANDSTONE;
            if (neck) {
                depth=(int)(max(1,12+(y+18)*.61)+2*cos(x*.085));
                stone=y<-31+u*.15?rock(cx+x,cy+y):PACKED_MUD;
            }
            if (ear) {depth=10;stone=SANDSTONE;}
            if (shape>=0) {
                double relief=9+12*sqrt(shape);
                relief+=3*hill(u-8,y-5,8,2)+2*hill(u-10,y+5,5,4);
                relief-=3*hill(u-8,y-1,5,2);
                relief+=6*hill(x,y+3,2.5,8)+3*hill(x,y+7,4,2)+2*hill(x,y+17,7,4);
                depth=(int)round(relief);
                stone=shape<.22?SANDSTONE:SMOOTH_SANDSTONE;
                double brow=4.4+(u-5)*.21;
                if (u>=3 && u<=13 && abs(y-brow)<1.1) {stone=PACKED_MUD;depth++;}
                if (u>=4 && u<=12 && y==1+(int)((u-4)*.18)) stone=BROWN_TERRACOTTA;
                if (u==8 && y==0) stone=PACKED_MUD;
                if (u>=2 && u<=3 && y==-8) stone=PACKED_MUD;
                if (u<=6 && y==-13+(id==4&&u>4?1:0)) stone=PACKED_MUD;
                if (id==3 && u<4 && y>7 && y<=13 && u==abs(y-10)) stone=PACKED_MUD;
                if (id==2 && y<-12 && u<12 && u>4 && y<-19+u*.52) stone=SANDSTONE;
            }
            if (hair) {
                depth=10+(int)(9*max(0,1-radius/31)+1.8*wave+cos(x*.9+y*.2));
                stone=wave<-.45?PACKED_MUD:(id%2==1?CUT_SANDSTONE:SANDSTONE);
            }
            if (id==0 && y>=8 && y<=13 && u<=17) {
                depth=22-(int)(u*u*.021);
                stone=y==8||y==13?PACKED_MUD:CUT_SANDSTONE;
            }
            if (id==2 && y<=-9 && y>-31+u*.42 && u<=14 && (u>6 || y<=-15)){
                depth=19-(int)(u*u*.025)+((x+15)%3);
                stone=y<-17?CUT_SANDSTONE:PACKED_MUD;
            }
            if (id==1 && u>6 && u<12 && abs(y+6+u-9)<=1) stone=TERRACOTTA;
            if (id==4 && y>=6 && y<=11 && abs(y-9)+u<=3) stone=PACKED_MUD;
            int end=plane+depth;
            b.box(cx+x,cy+y,front(cx+x)-4,cx+x,cy+y,end-1,SANDSTONE);
            b.put(cx+x,cy+y,end,stone);
        }
    }
}

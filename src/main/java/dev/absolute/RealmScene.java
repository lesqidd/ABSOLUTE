package dev.absolute;

import java.util.ArrayList;
import java.util.List;

// Coordinates relative to the centre of the Null Realm pad. No world edits.
final class RealmScene {
    enum Surface { VOID, BRICK, GILT, LAMP, SHARD }
    record Piece(Surface surface,double x,double y,double z,double width,double height,
                 double depth,double yaw,double roll){}
    static final int DISK=7;
    static final int OPEN=60, CLOSE=34, SPAN=24;
    record Crack(double side,double forward){}
    static int breakAt(int school){return 4+school*6;}
    static int extent(int age,int school){
        return (int)Math.round(SPAN*Mechanics.smooth((age-breakAt(school))/20d));
    }
    static Crack crack(int school,int sample){
        double angle=school*2*Math.PI/7;
        double distance=sample*.65;
        double bend=.32*Math.sin(sample*1.37+school*2)*Math.min(1,sample/3d);
        return new Crack(Math.sin(angle)*distance+Math.cos(angle)*bend,
            Math.cos(angle)*distance-Math.sin(angle)*bend);
    }
    static double closing(int age){return 3*(1-Mechanics.smooth(age/(double)CLOSE));}
    static final List<Piece> PIECES=build();
    static double seam(int tick){return 3*Mechanics.smooth((tick-8)/52d);}
    static double wave(int age){return 16*Mechanics.smooth(age/34d);}
    static double emberY(int tick,int i){return 4+Math.floorMod(tick+37*i,140)*.08;}
    private static List<Piece> build(){
        List<Piece> pieces=new ArrayList<>();
        // Overlapping dark squares create a 28-sided eclipse with a thin corona.
        double side=7*Math.sqrt(2);
        for(int i=0;i<DISK;i++)
            pieces.add(new Piece(Surface.VOID,0,23,-26,side,side,.32+i*.01,0,i*Math.PI/(2*DISK)));
        for(int i=0;i<4;i++){
            double a=Math.PI/4+i*Math.PI/2;
            double base=4+i%3, h=6+i%2;
            int broken=i%2==0?1:-1;
            arch(pieces,a,0,base,9,.8,2.8,0,Surface.BRICK);
            arch(pieces,a,0,base-.75,5,.75,1.8,0,Surface.GILT);
            for(int sign:new int[]{-1,1}){
                double height=sign==broken?h*.43:h;
                arch(pieces,a,sign*3,base+.4+height/2,1.18,height,1.18,0,Surface.BRICK);
                arch(pieces,a,sign*3,base+.57+height,1.65,.34,1.65,0,Surface.GILT);
            }
            arch(pieces,a,-broken*1.95,base+h+1.3,4.4,.82,1.7,-broken*.07,Surface.BRICK);
            arch(pieces,a,broken*3.25,base+h-.35,.94,2,.94,-broken*.34,Surface.SHARD);
            arch(pieces,a,0,base+3,.85,.85,.85,Math.PI/4,Surface.LAMP);
        }
        return List.copyOf(pieces);
    }
    private static void arch(List<Piece> pieces,double a,double offset,double y,
                             double w,double h,double d,double roll,Surface surface){
        pieces.add(new Piece(surface,26*Math.sin(a)+offset*Math.cos(a),y,
            26*Math.cos(a)-offset*Math.sin(a),w,h,d,a,roll));
    }
}

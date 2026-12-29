package dev.absolute;

import java.util.ArrayList;
import java.util.List;

// Coordinates relative to the centre of the Null Realm pad. No world edits.
final class RealmScene {
    enum Surface { VOID, CORONA, BRICK, GILT, LAMP, SHARD }
    record Piece(Surface surface,double x,double y,double z,double width,double height,
                 double depth,double yaw,double roll){}
    static final int DISK=7;
    // Offsets lie in the tilted plane of the eclipse. The refusal closes it on beat one.
    record Fragment(double x,double y,double scale,double turn){}
    static Fragment fragment(int age,int refusal,int index){
        int elapsed=age-Math.max(0,refusal);
        double open=Mechanics.smooth((elapsed-index*2)/24d)
            *(1-Mechanics.smooth(refusal/15d));
        double phase=elapsed*Math.PI/100;
        double angle=index*2*Math.PI/DISK+phase;
        double radius=open*(7.4+.38*Math.sin(phase*2+index));
        return new Fragment(radius*Math.cos(angle),radius*Math.sin(angle),
            1-.78*open,open*(.52+.33*Math.sin(angle)));
    }
    static final int SKY=2*DISK, ARCH=9, PERIOD=12;
    static final int ELEVATION=18, NORTH=20;
    static final double TILT=Math.atan2(ELEVATION-1.6,NORTH), RADIUS=10;
    record Motion(double lift,double twist){}
    static Motion motion(int tick,int index){
        int arch=(index-SKY)/ARCH;
        double phase=tick*Math.PI/120+arch*Math.PI/2;
        double lift=.64*Math.sin(phase);
        return switch(PIECES.get(index).surface()){
            case SHARD -> new Motion(lift+.34*Math.cos(2*phase),.24*Math.sin(phase));
            case LAMP -> new Motion(lift-.42*Math.sin(2*phase),.32*Math.cos(phase));
            default -> new Motion(lift,0);
        };
    }
    static int activeArch(int tick){return tick%3==0?(tick/3)%4:-1;}
    record Spark(double x,double y,double z){}
    static Spark corona(int tick,int i){
        double a=i*Math.PI/28+tick*.004;
        double r=RADIUS+.85+.32*Math.cos(7*a-tick*.045);
        return new Spark(r*Math.cos(a),r*Math.sin(a)*Math.cos(TILT)-.4*Math.sin(TILT),
            r*Math.sin(a)*Math.sin(TILT)+.4*Math.cos(TILT));
    }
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
        double side=RADIUS*Math.sqrt(2);
        for(int i=0;i<DISK;i++)
            pieces.add(new Piece(Surface.VOID,0,ELEVATION,-NORTH,side,side,.32+i*.01,0,i*Math.PI/(2*DISK)));
        double rim=(RADIUS+.42)*Math.sqrt(2);
        for(int i=0;i<DISK;i++)
            pieces.add(new Piece(Surface.CORONA,0,ELEVATION+.35*Math.sin(TILT),-NORTH-.35*Math.cos(TILT),
                rim,rim,.1+i*.01,0,i*Math.PI/(2*DISK)));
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

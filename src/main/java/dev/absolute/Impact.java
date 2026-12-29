package dev.absolute;

import java.util.*;
import static java.lang.Math.*;

/** Only transient hit art. Gameplay and warning particles never use this budget. */
final class Impact {
    static final int LIFE=6, LIMIT=48, POINTS=7, PER_TICK=4, PER_VIEWER=3;
    record Hit(UUID target,CastEffect school,int tick,double x,double y,double z){}
    record Offset(double x,double y,double z){}
    private final List<Hit> active=new ArrayList<>();
    void forget(UUID target){active.removeIf(h->h.target().equals(target));}
    void clear(){active.clear();}
    void expire(int tick){active.removeIf(h->tick-h.tick()>LIFE);}
    void add(Hit h){
        expire(h.tick());
        forget(h.target());
        if(active.size()<LIMIT)active.add(h);
    }
    List<Hit> visible(UUID viewer,double x,double y,double z,int tick){
        List<Hit> near=new ArrayList<>(PER_VIEWER);
        for(Hit h:active){
            int age=tick-h.tick();
            if(age<0 || age>LIFE)continue;
            double dx=x-h.x(),dy=y-h.y(),dz=z-h.z();
            if(dx*dx+dy*dy+dz*dz>16*16)continue;
            if(h.target().equals(viewer)){
                if(near.size()==PER_VIEWER)near.removeLast();
                near.addFirst(h);
            }else if(near.size()<PER_VIEWER)near.add(h);
        }
        return near;
    }
    boolean empty(){return active.isEmpty();}
    // Stride three visits all seven spokes and starts on the three white accents.
    static int spoke(int age,int sample){return ((age*PER_TICK+sample)*3)%POINTS;}
    static int flash(int age,int index){
        if(age==0 && index%3==0)return 0;
        return age>=LIFE?2:1;
    }
    static int ringSamples(double radius){
        return radius>=4?48:Math.max(12,4*(int)Math.ceil(radius*3));
    }
    private static final Offset[][][] FRAMES=new Offset[CastEffect.values().length][LIFE+1][POINTS];
    static {
        for(CastEffect school:CastEffect.values())for(int age=0;age<=LIFE;age++)
            for(int i=0;i<POINTS;i++)FRAMES[school.ordinal()][age][i]=compute(school,age,i);
    }
    static Offset point(CastEffect school,int age,int i){return FRAMES[school.ordinal()][age][i];}
    private static Offset compute(CastEffect school,int age,int i){
        double u=age/(double)LIFE,a=2*PI*i/POINTS;
        double r=.34+.68*(1-(1-u)*(1-u)),h=.35+.45*sin(u*PI);
        return switch(school){
            case ENERGY -> new Offset(r*cos(a),h+.13*(i%2),r*sin(a));
            case GRAVITY -> new Offset((1.4-r)*cos(a),.14+.26*u,(1.4-r)*sin(a));
            case MATTER -> new Offset(.7*cos(a),.12+(.45+.22*(i%3))*sin(PI*u),.7*sin(a));
            case SPACE -> new Offset((i-3)*.28,.58+(i-3)*.14,(u-.5)*1.3);
            case TIME -> new Offset(.8*cos(a-1.7*u),.64+.38*sin(a-1.7*u),.35*sin(a));
            case DIMENSIONS -> new Offset(.7*cos(a+u*PI),.16+i*.14,.7*sin(a+u*PI));
            case CAUSALITY -> new Offset((i-3)*.28*(1-u),.17+.14*i,(i%2==0?1:-1)*(.68-.45*u));
        };
    }
}

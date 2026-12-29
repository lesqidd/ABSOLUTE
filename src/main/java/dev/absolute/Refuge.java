package dev.absolute;

// Coordinates are relative to the cast origin, projected onto its forward and side axes.
final class Refuge {
    final Combo type;
    final int start;
    private final int[] hits={0,0};
    private int nextSwing;
    Refuge(Combo type,int start){
        if(type!=Combo.REBUILD && type!=Combo.PRISON && type!=Combo.MONUMENT)
            throw new IllegalArgumentException("Unsupported structure");
        this.type=type;this.start=start;
    }
    int remaining(int tick){return Math.max(0,start+200-tick);}
    boolean active(int tick){return tick>=start+40 && remaining(tick)>0;}
    boolean protects(int tick,double forward,double side,double height){
        if(!active(tick)||Math.abs(height)>2)return false;
        if(type==Combo.REBUILD)return forward>=0&&forward<=24&&Math.abs(side)<=2;
        return type==Combo.MONUMENT && forward*forward+side*side<=9;
    }
    boolean open(int gate){return hits[gate]>=2;}
    boolean strike(int tick,int gate){
        if(type!=Combo.PRISON||!active(tick)||tick<nextSwing||open(gate))return false;
        hits[gate]++;nextSwing=tick+8;return true;
    }
    boolean captures(int tick,double forward,double side,double height){
        if(type!=Combo.PRISON||!active(tick)||!Hazards.zone(forward,height,side,6))return false;
        return Math.abs(side)>1.5||Math.abs(forward)<1||!open(forward<0?0:1);
    }
}

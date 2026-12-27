package dev.absolute;

enum Axiom {
    DORMANT, RESONATING, AWAKENED, FRAGMENTED, UNSTABLE, ABSOLUTE, BROKEN;
    static Axiom state(int tick,int stability,int finaleAge){
        if(finaleAge>=1060)return BROKEN;
        if(finaleAge>=700)return ABSOLUTE;
        if(tick<40)return DORMANT;
        if(tick<80)return RESONATING;
        if(tick<340)return FRAGMENTED;
        return stability<=25?UNSTABLE:AWAKENED;
    }
    static double ringAngle(int tick,int ring,int step){
        return step*Math.PI/14+(ring==0?1:-1)*(tick-200)*.032;
    }
}

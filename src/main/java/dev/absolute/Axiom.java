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
    // Odd ticks avoid competing with the two-tick orbit and rune updates.
    static int stoneIndex(int t){
        return t>=113 && t<=137 && (t-113)%4==0 ? (t-113)/4 : -1;
    }
    static double vesselHeight(int t){
        return 4*Mechanics.smooth((t-160)/36d)*(1-Mechanics.smooth((t-200)/34d));
    }
    static double threadRadius(double u){
        return 3-2.3*Mechanics.smooth(u);
    }
    static double stoneLift(int t,int i){
        double rise=Mechanics.smooth((t-164-2*i)/56d);
        double fall=Mechanics.smooth((t-320-2*(6-i))/64d);
        return (2.3+.25*Math.sin(i*2*Math.PI/7+t*.06))*rise*(1-fall);
    }
    static double orbitAngle(int t,int i){
        // Ramp up from rest, then ease into the slower combat orbit.
        double age=Math.max(0,t-80-2*i);
        double travel=age<20 ? age*age/40 : age-10;
        double brake=Math.clamp(t-340,0,60);
        return i*2*Math.PI/7+.045*travel-.036*(brake*brake/120+Math.max(0,t-400));
    }
    static double ringAngle(int tick,int ring,int step){
        return step*Math.PI/14+(ring==0?1:-1)*(tick-200)*.032;
    }
}

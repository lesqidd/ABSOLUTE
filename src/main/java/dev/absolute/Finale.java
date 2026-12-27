package dev.absolute;

final class Finale {
    private int start=-1;
    private int stored,until;
    boolean active(){return start>=0;}
    boolean begin(int tick){
        if(active())return false;
        start=tick;
        until=0; stored=0;
        return true;
    }
    int age(int tick){return active()?tick-start:-1;}
    boolean locked(int tick){return age(tick)>=700;}
    boolean complete(int tick){return age(tick)>=1200;}
    boolean strike(int tick){return age(tick)>=1060;}
    int seconds(int tick){return Math.max(0,(1219-age(tick))/20);}
    double radius(int tick){return Math.clamp((age(tick)-1060)*41.0/139,0,41);}
    void defer(int tick){stored=0;until=tick+60;}
    int reduce(int tick,int damage){
        if(tick>=until)return damage;
        int absorbed=Math.min(50-stored,damage/2);
        stored+=absorbed;
        return damage-absorbed;
    }
    int discharge(int tick){
        if(until==0||tick<until)return -1;
        until=0;return (stored+4)/5;
    }
    static boolean protectedAt(double x,double y,double z){
        return Math.abs(y)<=1.5 && x*x+z*z<=16;
    }
}

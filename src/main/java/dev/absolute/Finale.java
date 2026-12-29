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
    static final int INTRO=60;
    static final int SWING=1030, AUTO=1050, IMPACT=1060;
    static double bladeDrop(int age,int swing){
        return swing<0?0:Mechanics.smooth((age-swing)/(double)(IMPACT-swing));
    }
    static int destination(double x,double z){
        // Only point across an island edge when the fighter is on its bridge.
        if(Math.abs(x)>15 && (Math.abs(z)<=2 || Math.abs(x)>=23))return x>0?1:2;
        if(Math.abs(z)>15 && (Math.abs(x)<=2 || Math.abs(z)>=23))return z>0?3:4;
        return 0;
    }
    static String bearing(double x,double z,float yaw){
        double delta=Math.atan2(-x,z)-Math.toRadians(yaw);
        int sector=Math.floorMod((int)Math.round(delta*4/Math.PI),8);
        return "↑↗→↘↓↙←↖".substring(sector,sector+1);
    }
    static String guide(double x,double y,double z,float yaw,boolean realm){
        int[] pad=Journey.SHELTERS[realm?destination(x,z):0];
        double dx=pad[0]-x,dz=pad[1]-z;
        if(protectedAt(dx,y,dz))return "Sheltered • hold position";
        int distance=(int)Math.ceil(Math.hypot(dx,dz)-4);
        if(distance<=0)return "Exposed • return to ground level";
        return bearing(dx,dz,yaw)+" Shelter • "+distance+" blocks to ring";
    }
    int elapsed(int tick){return active()?tick-start:-1;}
    boolean intro(int tick){return active()&&elapsed(tick)<INTRO;}
    int age(int tick){return active()?Math.max(0,elapsed(tick)-INTRO):-1;}
    static boolean beat(int elapsed){return elapsed==15||elapsed==38;}
    static double spread(int elapsed,int index){
        return 1+5*Mechanics.smooth(elapsed/14d)*(1-Mechanics.smooth((elapsed-24-index*2)/23d));
    }
    boolean locked(int tick){return age(tick)>=700;}
    boolean complete(int tick){return age(tick)>=1200;}
    boolean strike(int tick){return age(tick)>=IMPACT;}
    int seconds(int tick){return Math.max(0,(1219-age(tick))/20);}
    double radius(int tick){return Math.clamp((age(tick)-IMPACT)*41.0/139,0,41);}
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

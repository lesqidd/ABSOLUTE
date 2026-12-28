package dev.absolute;

import static dev.absolute.Mechanics.smooth;

final class Collapse {
    static final int GATHER=30, FLIGHT=50, TOTAL=GATHER+FLIGHT;
    static final double RANGE=14, RADIUS=5;
    record Offset(double x,double y,double z){}
    static boolean canRedirect(int remaining,boolean used){
        return !used && remaining>FLIGHT && remaining<TOTAL;
    }
    static double progress(int age){return smooth((age-GATHER)/(double)FLIGHT);}
    static double height(int age){
        double u=progress(age);
        return 4.5-4*u+4*Math.sin(Math.PI*u);
    }
    static Offset shell(int age,int i){
        double v=2*(i+.5)/Debris.CAP-1;
        double a=i*2.4+age*.095;
        double radius=1.25-.72*smooth((age-58)/22d);
        double r=radius*Math.sqrt(1-v*v);
        return new Offset(r*Math.cos(a),v*radius,r*Math.sin(a));
    }
    static double gather(int age,int index){
        return smooth((age-2*(index%5))/(double)(GATHER-2*(index%5)));
    }
    static int reverseAge(int elapsed){return Debris.DURATION-2*Math.clamp(elapsed,0,40);}
    static int fractureAge(int age,double distance){
        int delay=(int)Math.clamp(Math.round(distance),0,24);
        return (int)Math.round(Math.max(0,age-delay)*Debris.DURATION/(double)(Debris.DURATION-delay));
    }
}

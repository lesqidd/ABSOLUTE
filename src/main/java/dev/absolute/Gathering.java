package dev.absolute;

/** A separate clock. Waiting must never advance combat, or trigger the transformation. */
final class Gathering {
    static final int STEP=16, DRAW=7*STEP, END=DRAW+48;
    private final int delay;
    private int elapsed;
    private boolean done;
    Gathering(int seconds){
        done=seconds<0;
        delay=Math.clamp(seconds,0,600)*20;
    }
    int advance(boolean occupied){
        if(done)return -1;
        if(!occupied){elapsed=0;return -1;}
        int age=elapsed++-delay;
        if(age==END)done=true;
        return Math.max(-1,age);
    }
    static int pulse(int age){
        return age>=0 && age<DRAW && age%STEP==0 ? age/STEP : -1;
    }
    record Point(double radius,double height,double offset){}
    static Point point(int tick,int school){
        double u=Math.clamp((tick-school*STEP)/(double)STEP,0,1);
        double v=Mechanics.smooth((tick-DRAW)/48d);
        double angle=2*Math.PI*v;
        return new Point((19-12*u)*(1-v),.16+u*(1.12+3.4*Math.sin(angle*.5)),
            Math.sin(Math.PI*u)*.6+(school%2==0?1:-1)*Math.sin(angle)*1.25);
    }
}

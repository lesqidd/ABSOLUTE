package dev.absolute;

final class Debris {
    static final int CAP=24, DURATION=80;
    record Pose(double lift,double drift,double rotation){}
    static Pose pose(int age,int index){
        double u=Math.clamp((age-index%5*2)/42d,0,1);
        double back=Mechanics.smooth((age-52-index%5*2)/20d);
        double arc=4*u*(1-u);
        return new Pose((.12+(1.4+index%4*.38)*arc)*(1-back),
            (1.2+index%3*.35)*u*(1-back),Math.PI*(.5+index%3)*u*(1-back));
    }
}

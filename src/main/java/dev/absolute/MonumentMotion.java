package dev.absolute;

final class MonumentMotion {
    static final int PIECES=18, END=216;
    record Pose(double x,double y,double z,double roll,double scale){}
    static String label(int age){
        if(age<40)return "Forming • "+((59-age)/20)+"s";
        if(age>=200)return "";
        return "Shelter • "+((219-age)/20)+"s";
    }
    static Pose pose(int age,int index){
        int column=index/3,layer=index%3;
        double a=column*Math.PI/3;
        double u=Math.clamp((age-2*column-4*layer)/22d,0,1);
        double scatter=1-u*u*(3-2*u);
        double fall=Math.clamp((age-200)/16d,0,1);
        double radius=3+scatter*(1.1+.45*layer)+fall*(.5+.3*layer);
        a+=(column%2==0?1:-1)*scatter*(.24+.12*layer);
        double y=(.5+layer)*(1-scatter)*(1-fall*fall)+Math.sin(Math.PI*u)*.8;
        return new Pose(radius*Math.cos(a),y,radius*Math.sin(a),
            (index%2==0?1:-1)*(scatter*1.4+fall*2),(.3+.7*u)*(1-fall));
    }
}

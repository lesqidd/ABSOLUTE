package dev.absolute;

enum CastEffect {
    ENERGY, GRAVITY, MATTER, SPACE, TIME, DIMENSIONS, CAUSALITY;
    static final int POINTS=18, TICKS=12;
    record Point(double side,double height,double forward){}
    String key(){return name().toLowerCase(java.util.Locale.ROOT);}
    static CastEffect of(Mechanics.Skill skill){return values()[skill.ordinal()/4];}
    // Alternate the first side of each pair so both halves of a gate show every tick.
    static int sampleIndex(int pair,int age){return 2*pair+((pair+age)&1);}
    private static final Point[][][] frames=new Point[values().length][TICKS+1][POINTS];
    static {
        for(CastEffect fx:values())for(int age=0;age<=TICKS;age++)
            for(int i=0;i<POINTS;i++)frames[fx.ordinal()][age][i]=fx.compute(i,age);
    }
    Point point(int i,int age){return frames[ordinal()][age][i];}
    private Point compute(int i,int age){
        double u=Mechanics.smooth(age/(double)TICKS);
        double a=2*Math.PI*i/POINTS;
        double x=Math.cos(a),y=Math.sin(a);
        int sign=i%2==0?-1:1;
        return switch(this){
            case ENERGY -> new Point(x*(1-u)*.7,1.13+y*(1-u)*.7,.38+u*.64);
            case GRAVITY -> new Point(x*(1.65-u),.14+.6*u,y*(1.65-u));
            case MATTER -> new Point(x*.87,.15+(1+i%3)*.48*u,y*.87);
            case SPACE -> new Point(sign*(.1+.68*u),1.1+(i/2-4)*.23,.72);
            case TIME -> {
                double r=i%3==0?1.02:.77, angle=a-Math.floor(age/3d)*.15;
                yield new Point(r*Math.cos(angle),1.2+r*Math.sin(angle),-.63);
            }
            case DIMENSIONS -> new Point(.8*Math.cos(a+sign*u*2),.26+(i/2)*.19,.8*Math.sin(a+sign*u*2));
            case CAUSALITY -> new Point(sign*(1-u)*.95,(i/2)*.19+.28,sign*(i/2-4)*.18);
        };
    }
}

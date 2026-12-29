package dev.absolute;

import static dev.absolute.Mechanics.smooth;

final class Awakening {
    record Point(double x,double y,double z){}
    static final int[] TINT={0xffbc54,0xb985ff,0x6de6a2,0x59dbff,0xffe88c,0xf089ff,0xff586e};
    // Local strokes, sampled by distance so corners never hold a dense cluster.
    private static final int[][] paths={
        {2,4,-3,0,1,0,-2,-4,3,1,0,1,2,4},
        {-4,3,0,-1,4,3,4,0,0,-4,-4,0,-4,3},
        {0,4,4,1,4,-2,0,-4,-4,-2,-4,1,0,4},
        {-1,4,-4,4,-4,-4,-1,-4,1,4,4,4,4,-4,1,-4},
        {-3,4,3,4,-3,-4,3,-4,-3,4},
        {-4,0,-1,4,2,0,-1,-4,-4,0,-2,0,1,4,4,0,1,-4,-2,0},
        {-4,0,-2,3,2,-3,4,0,2,3,-2,-3,-4,0}
    };
    private static final double[][] lengths=new double[7][];
    static {
        for(int i=0;i<7;i++){
            int[] p=paths[i];
            double[] d=lengths[i]=new double[p.length/2];
            for(int k=1;k<d.length;k++)d[k]=d[k-1]+Math.hypot(p[k*2]-p[k*2-2],p[k*2+1]-p[k*2-1]);
        }
    }
    // Keep one geometry sample for both halves. Odd indices include the stroke tip.
    static int sampleTick(int tick){return tick & ~1;}
    static int firstIndex(int tick){return 1-(tick & 1);}
    static int waveSamples(int layer){return layer==0?56:28;}
    static int strokeCount(int t,int i){
        int age=t-40-6*i;
        return age<0 || t>=140?0:Math.min(18,(age+2)*2);
    }
    static Point rune(int t,int i,int j){
        int[] path=paths[i];
        double[] len=lengths[i];
        double dist=len[len.length-1]*j/18;
        int k=1;
        while(k<len.length-1 && len[k]<dist)k++;
        double u=(dist-len[k-1])/(len[k]-len[k-1]);
        double a=i*2*Math.PI/7, fade=smooth((t-112)/28d);
        double scale=.175*(1-.82*fade);
        double x=scale*((1-u)*path[2*k-2]+u*path[2*k]);
        double z=3+scale*((1-u)*path[2*k-1]+u*path[2*k+1]);
        return new Point(z*Math.cos(a)-x*Math.sin(a),.075+.7*fade,z*Math.sin(a)+x*Math.cos(a));
    }
    // Shoulder space. Positive x points to the vessel's left.
    static Point shard(int t,int i,int drift,boolean left){
        double open=smooth((t-80-2*i)/32d);
        double plane=smooth((t-176)/54d);
        double fan=smooth((t-208)/58d)*(1-smooth((t-344)/52d));
        double a=Axiom.orbitAngle(t,i)+drift*.045*Math.sin(i+t*.09);
        double r=1.6+.65*smooth((t-140)/60d)-1.05*smooth((t-200)/80d);
        if(drift>=2)r+=.08*drift*Math.sin(i*3+t*.15);
        double arc=(i-3)*.46;
        double x=(1-fan)*r*Math.cos(a)+fan*2.14*Math.sin(arc);
        double y=(1-fan)*(1.4+plane*(.45+r*Math.sin(a)))+fan*(1.3+1.95*Math.cos(arc));
        double z=(1-plane)*r*Math.sin(a)-plane*.9-fan*.35;
        return new Point((left?1:-1)*.42*(1-open)+open*x,
            (1-open)*(.89+.104*i)+open*y,(1-open)*(.38+i*.055)+open*z);
    }
    // A curved extension of each shoulder shard, always behind the vessel.
    static double flare(int t){
        return smooth((t-234)/48d)*(1-smooth((t-322)/36d));
    }
    static Point ray(int t,int i,int sample,Point base){
        double u=(sample+1)/5d,spread=flare(t);
        double angle=(i-3)*.46;
        double reach=u*spread*(1.6+.4*Math.cos(angle*2)+.16*Math.sin(t*.1+i));
        double bend=angle*(1+.12*u*spread);
        return new Point(base.x()+reach*Math.sin(bend),
            base.y()+reach*Math.cos(bend),
            base.z()-.55*spread*u*u);
    }
    // Trace the six spans from the centre outwards, then retract from the edges.
    static int spanCount(int t,int span){
        int layer=Math.min(Math.abs(span-2),Math.abs(span-3));
        int age=Math.min(t-264,348-t)-layer*6;
        return Math.clamp(age/3,0,4);
    }
    static Point spanPoint(Point left,Point right,int span,int sample){
        double u=(sample+1)/5d;
        if(span<3)u=1-u;
        double bow=4*u*(1-u);
        return new Point(left.x()+(right.x()-left.x())*u,
            left.y()+(right.y()-left.y())*u+.22*bow,
            left.z()+(right.z()-left.z())*u-.36*bow);
    }
    // Each tail stops at its own launch point instead of wrapping to the previous cycle.
    static double strand(int t,int i,int tail){
        return (Math.floorMod(t-140+5*i,36)-2*tail)/35d;
    }
    static Point thread(int i,double u,double dx,double height,double dz){
        double bend=smooth(u),angle=i*2*Math.PI/7+u*u*Math.PI;
        double r=Axiom.threadRadius(u);
        return new Point(dx*bend+r*Math.cos(angle),.1+height*u,dz*bend+r*Math.sin(angle));
    }
    static int courtBeat(int t,int i){
        int age=t-370-2*i;
        return age==0?1:age==10?-1:0;
    }
    static double wave(int t,int layer){
        double u=Math.clamp((t-358-8*layer)/32d,0,1);
        return .75+(10-3*layer)*(1-Math.pow(1-u,2));
    }
}

package dev.absolute;

import static dev.absolute.Mechanics.smooth;

// Local coordinates relative to the vessel's feet and horizontal facing.
final class Regalia {
    static final int COUNT=12;
    record Pose(double side,double y,double forward,double yaw,float scale){}
    static String model(int i,boolean fractured){
        return (i<7?"spire":i<9?"mantle":i==9?"seal":"splinter")+(fractured?"_fractured":"");
    }
    static int start(int i){
        return i<7?280+i*4:i<9?308+(i-7)*2:i==9?320:312+(i-10)*2;
    }
    static Pose pose(int i,int t,int age,double strain,double crouch){
        double form=smooth((t-start(i))/20d);
        double loose=1-form;
        double shatter=smooth((age-700)/120d);
        double vanish=smooth((age-820)/80d);
        double pulse=Math.sin(.092*t+i*2.4);
        double x,y,z,yaw=0;
        if(i<7){
            double a=i*2*Math.PI/7+(t-340)*.018+loose*1.3;
            double r=(.39+.96*loose+strain*.065*pulse)*(1-vanish);
            x=r*Math.sin(a);z=r*Math.cos(a);
            y=2.18+.6*loose+(.035+.085*strain)*pulse-shatter*(.14+.025*i)+vanish*2;
            yaw=-a;
        }else if(i==9){
            x=0;y=1.17-.52*loose;z=.24+loose;
        }else{
            int sign=i==7||i==10?-1:1;
            boolean shoulder=i<9;
            x=sign*((shoulder?.425:.58)+loose*1.15+shatter*.16);
            y=(shoulder?1.43:1.04+.07*pulse)+loose*.5+(shoulder?0:strain*.1*pulse);
            z=shoulder?0:-.18;
        }
        return new Pose(x,y-crouch,z,yaw,(float)(form*(1-vanish)));
    }
    static double surge(int elapsed){
        if(elapsed<=0 || elapsed>=CastEffect.TICKS)return 0;
        return elapsed<=4?smooth(elapsed/4d):smooth((CastEffect.TICKS-elapsed)/8d);
    }
    static Pose respond(Pose base,int piece,int school,double power){
        if(power<=0 || school<0 || school>=7)return base;
        double x=base.side(),y=base.y(),z=base.forward(),yaw=base.yaw();
        if(piece<7){
            int distance=Math.min(Math.abs(piece-school),7-Math.abs(piece-school));
            double lift=distance==0?.46:distance==1?.16:.035;
            y+=lift*power;
            x*=1+.24*power;
            z*=1+.24*power;
        }else if(piece==9){
            z+=.095*power;
        }else{
            double sign=Math.signum(x);
            boolean shoulder=piece<9;
            x+=sign*power*(shoulder?.14:.24);
            y+=power*(shoulder?.09:-.08);
            z-=power*(shoulder?.06:.28);
            yaw+=sign*power*(shoulder?.28:.48);
        }
        return new Pose(x,y,z,yaw,base.scale());
    }
    static double auraDepth(int layer,double angle,int tick,double power){
        return (layer==0?1:-1)*(.13+.19*power)*Math.sin(2*angle+tick*.065)-.24*power;
    }
    static double ripple(int slot,int tick,double a){
        return switch(slot){
            case 0 -> .07*Math.sin(7*a-tick*.27);
            case 1 -> .17*Math.cos(2*a+tick*.08);
            case 2 -> .1*Math.signum(Math.sin(4*a));
            case 3 -> .16*Math.cos(3*a-tick*.09);
            case 4 -> .09*Math.sin(Math.floor(tick/10d)*1.6);
            case 5 -> .14*Math.sin(a+tick*.08);
            case 6 -> .12*Math.sin(5*a+tick*.15);
            default -> 0;
        };
    }
}

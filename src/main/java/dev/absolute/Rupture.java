package dev.absolute;

final class Rupture {
    static final int LANES=3, RANGE=26, FADE=8, CHARGE=12;
    static int delay(int lane){return 32+14*lane;}
    static int offset(int lane){return 5*(lane-1);}
    static double width(int lane,int remaining){
        double open=Math.clamp((delay(lane)-remaining)/12d,0,1);
        double close=Math.clamp(1+remaining/(double)FADE,0,1);
        return 1.15*open*close;
    }
    static double pip(int lane,int mark){return .5*(mark-lane*.5);}
}

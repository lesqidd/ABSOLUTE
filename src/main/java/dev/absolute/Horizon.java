package dev.absolute;

import java.util.HashSet;
import java.util.UUID;
import static java.lang.Math.*;

/** Gameplay and telegraph share one polar coordinate system about the cast. */
final class Horizon {
    static final int WARNING=36, TRAVEL=60, END=WARNING+TRAVEL;
    static final double HALF_GAP=PI/4;
    private final HashSet<UUID> struck=new HashSet<>();
    static double progress(int age){return clamp((age-WARNING)/(double)TRAVEL,0,1);}
    static double gap(int age){return (progress(age)-.5)*PI*.5;}
    static double radius(int age){return 2+14*progress(age);}
    static boolean dangerous(int age,double forward,double side,double height){
        if(age<WARNING || age>END || abs(height)>1.6)return false;
        double distance=hypot(forward,side);
        if(distance>16 || abs(distance-radius(age))>.65)return false;
        return forward*cos(gap(age))+side*sin(gap(age))<distance*cos(HALF_GAP)-1e-9;
    }
    boolean first(UUID player){return struck.add(player);}
}

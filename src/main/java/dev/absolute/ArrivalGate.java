package dev.absolute;

import java.util.*;

final class ArrivalGate {
    static final int HOLD=20, CAP=48;
    record Pad(int x,int z){}
    static Pad pad(int i){
        double a=2*Math.PI*i/CAP;
        return new Pad((int)Math.round(22*Math.sin(a)),(int)Math.round(22*Math.cos(a)));
    }
    static boolean inside(double x,double y,double z){
        return x*x+z*z<=4 && Math.abs(y)<.05;
    }
    private final Map<UUID,Integer> holds=new HashMap<>();
    int step(UUID id,int tick,boolean crouching){
        if(!crouching){holds.remove(id);return 0;}
        return tick-holds.computeIfAbsent(id,key->tick)+1;
    }
    void retain(Set<UUID> present){holds.keySet().retainAll(present);}
    void clear(){holds.clear();}
}

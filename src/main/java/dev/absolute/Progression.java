package dev.absolute;

final class Progression {
    private static final int[] HP={800,680,560,440,320,200,80};
    private int highest;
    final boolean phased;
    Progression(boolean phased){this.phased=phased;}
    int highest(){return highest;}
    void observe(int hp){
        while(highest+1<HP.length && hp<=HP[highest+1])highest++;
    }
    int threshold(int slot){return HP[slot==7?3:slot];}
    boolean unlocked(int slot,boolean finale){
        if(slot<0||slot>7)return false;
        return !phased||finale||(slot==7?3:slot)<=highest;
    }
}

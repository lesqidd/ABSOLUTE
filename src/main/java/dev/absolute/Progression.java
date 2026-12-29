package dev.absolute;

final class Progression {
    private static final int[] PERCENT={100,85,70,55,40,25,10};
    private int scale=-1;
    static int capacity(int fighters){return 800+120*(Math.clamp(fighters,5,30)-5);}
    int maximum(){return capacity(scale);}
    int roster(){return scale;}
    void freeze(int fighters){
        if(scale<0)scale=Math.max(0,fighters);
    }
    private int highest;
    final boolean phased;
    Progression(boolean phased){this.phased=phased;}
    int highest(){return highest;}
    void observe(int hp){
        while(highest+1<PERCENT.length && hp<=threshold(highest+1))highest++;
    }
    int threshold(int slot){return maximum()*PERCENT[slot==7?3:slot]/100;}
    boolean unlocked(int slot,boolean finale){
        if(slot<0||slot>7)return false;
        return !phased||finale||(slot==7?3:slot)<=highest;
    }
}

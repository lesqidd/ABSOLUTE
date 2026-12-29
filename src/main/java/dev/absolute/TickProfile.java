package dev.absolute;

import java.util.*;

final class TickProfile {
    static final int LIMIT=1200;
    private final long[] server=new long[LIMIT],update=new long[LIMIT],ends=new long[LIMIT];
    private final int[] effects=new int[LIMIT],displays=new int[LIMIT],fighters=new int[LIMIT];
    private int next,count;
    void clear(){count=next=0;}
    void sample(long paper,long task,int particles,int entities,int people,long now){
        server[next]=paper;update[next]=task;effects[next]=particles;
        displays[next]=entities;fighters[next]=people;ends[next]=now;
        next=(next+1)%LIMIT;count=Math.min(count+1,LIMIT);
    }
    static long percentile(long[] values,int n,int percent){
        if(n==0)return 0;
        long[] copy=Arrays.copyOf(values,n);Arrays.sort(copy);
        return copy[(n*percent+99)/100-1];
    }
    int size(){return count;}
    double seconds(){
        if(count<2)return 0;
        return (ends[(next+LIMIT-1)%LIMIT]-ends[count==LIMIT?next:0])/1e9;
    }
    private int peak(int[] values){return Arrays.stream(values,0,count).max().orElse(0);}
    long p95(){return percentile(update,count,95);}
    String report(){
        if(count==0)return "No completed tick samples.";
        double span=seconds();
        Runtime runtime=Runtime.getRuntime();
        return String.format(Locale.ROOT,
            "%d ticks / %.1fs / %.2f TPS | server p95/max %.3f/%.3f ms | update p95/max %.3f/%.3f ms | peak particles %d, displays %d, fighters %d | heap now %d MiB",
            count,span,span>0?(count-1)/span:0,percentile(server,count,95)/1e6,percentile(server,count,100)/1e6,
            p95()/1e6,percentile(update,count,100)/1e6,peak(effects),peak(displays),peak(fighters),
            (runtime.totalMemory()-runtime.freeMemory())/1048576);
    }
}

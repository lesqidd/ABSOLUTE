package dev.absolute;

import java.util.ArrayDeque;
import java.util.function.Predicate;

final class Timeline<T> {
    record Frame<T>(int tick, T pose, int health) {}
    private final ArrayDeque<Frame<T>> history=new ArrayDeque<>();
    private int freezeStart=-100;
    void sample(int tick,T pose,int hp){
        while(!history.isEmpty() && history.peekFirst().tick()<tick-100)history.removeFirst();
        if(pose!=null && (history.isEmpty() || tick>history.peekLast().tick()))
            history.addLast(new Frame<>(tick,pose,hp));
    }
    int size(){return history.size();}
    Frame<T> back(int now, Predicate<T> valid){
        for(Frame<T> f:history)
            if(now-f.tick()>=60 && now-f.tick()<=100 && valid.test(f.pose()))return f;
        return null;
    }
    void suspend(int tick){freezeStart=tick+20;}
    boolean frozen(int tick){return tick>=freezeStart && tick<freezeStart+30;}
    boolean warning(int tick){return tick>=freezeStart-20 && tick<freezeStart;}
}

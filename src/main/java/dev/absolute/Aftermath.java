package dev.absolute;

final class Aftermath {
    enum Beat { QUIET, EXTINGUISH, FALL, RELIC, TITLE, END }
    static final int FALL=56, IMPACT=FALL+20, TITLE=IMPACT+20;
    record Pose(double x,double y,double z) {}
    // Local pillar coordinates relative to the altar. Later shards accelerate to catch up.
    static Pose shardPose(int age,int index,double x,double y,double z){
        int start=10+5*index;
        double t=Math.clamp((age-start)/(double)(FALL-start),0,1);
        double arc=4*t*(1-t), remaining=1-t*t;
        return new Pose(x*remaining-z*.22*arc, y+(height(FALL)-y)*t+1.8*arc,
            z*remaining+x*.22*arc);
    }
    // Snapshot after scores are shown. Departures cannot put a player back in line.
    static final class Returns<T> {
        private final java.util.ArrayDeque<T> line;
        Returns(java.util.Collection<T> fighters){line=new java.util.ArrayDeque<>(fighters);}
        T next(java.util.Set<T> enrolled){
            while(!line.isEmpty()){
                T fighter=line.removeFirst();
                if(enrolled.contains(fighter))return fighter;
            }
            return null;
        }
    }
    private int age;
    int age(){return age;}
    int pillar(){return (age-10)/5;}
    Beat advance(){
        if(age>=160)return Beat.QUIET;
        age++;
        if(age>=10&&age<=40&&age%5==0)return Beat.EXTINGUISH;
        return switch(age){
            case FALL -> Beat.FALL;
            case IMPACT -> Beat.RELIC;
            case TITLE -> Beat.TITLE;
            case 160 -> Beat.END;
            default -> Beat.QUIET;
        };
    }
    static double height(int age){
        double t=Math.clamp((age-FALL)/(double)(IMPACT-FALL),0,1);
        return .32+2.6*(1-t*t);
    }
}

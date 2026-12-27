package dev.absolute;

final class Aftermath {
    enum Beat { QUIET, EXTINGUISH, FALL, RELIC, TITLE, END }
    private int age;
    int age(){return age;}
    int pillar(){return (age-10)/5;}
    Beat advance(){
        if(age>=160)return Beat.QUIET;
        age++;
        if(age>=10&&age<=40&&age%5==0)return Beat.EXTINGUISH;
        return switch(age){
            case 42 -> Beat.FALL;
            case 62 -> Beat.RELIC;
            case 82 -> Beat.TITLE;
            case 160 -> Beat.END;
            default -> Beat.QUIET;
        };
    }
    static double height(int age){
        double t=Math.clamp((age-42)/20d,0,1);
        return .32+2.6*(1-t*t);
    }
}

package dev.absolute;

import java.util.UUID;

final class Pillars {
    enum State { IDLE, CHARGING, VULNERABLE, INTERRUPTED, DISABLED }
    static final String[] NAMES={"Energy","Gravity","Matter","Space","Time","Dimensions","Causality"};
    private static final int[] TARGETS={3,2,2,2,3,3,2};
    private int active,progress,opens=440,deadline,flashUntil;
    private UUID first;
    int active(){return active;}
    int progress(){return progress;}
    int target(){return active==7?0:TARGETS[active];}
    boolean disabled(int school){return school<active;}
    int bonus(int school,int cooldown){return disabled(school)?cooldown/2:0;}
    int seconds(int now){return Math.max(0,deadline-now+19)/20;}
    State state(int school,int now){
        if(disabled(school))return State.DISABLED;
        if(school!=active)return State.IDLE;
        if(now<flashUntil)return State.INTERRUPTED;
        if(now<opens || (active==4 && (now-opens)%40>=20))return State.CHARGING;
        return State.VULNERABLE;
    }
    boolean advance(int now){
        if(deadline==0||now<deadline)return false;
        progress=deadline=0;first=null;opens=now+20;
        return true;
    }
    boolean hit(int now,UUID fighter,int living,boolean arrow,boolean sneaking){
        advance(now);
        if(active==7||state(active,now)!=State.VULNERABLE||living<1)return false;
        if(arrow!=(active==1) || (active==5&&!sneaking))return false;
        if(active==6&&living>1&&fighter.equals(first))return false;
        if(progress==0){
            if(active==3)deadline=now+120;
            if(active==6){deadline=now+80;first=fighter;}
        }
        progress++;
        flashUntil=now+12;
        if(progress==target()){
            active++;progress=deadline=0;first=null;
            opens=now+40;
        }else if(active==2||active==4)opens=now+40;
        return true;
    }
    String instruction(){
        return switch(active){
            case 0 -> "Strike the glowing conduit three times";
            case 1 -> "Shoot the suspended anchor twice with arrows";
            case 2 -> "Strike the core twice, waiting for its rebuild";
            case 3 -> "Strike the two linked seals within 6s";
            case 4 -> "Strike on three white pulses";
            case 5 -> "Sneak and strike each of three fractures";
            case 6 -> "Two strikes within 4s • different fighters unless solo";
            default -> "All seven pillars disabled";
        };
    }
}

package dev.absolute;

import java.util.*;

final class Mechanics {
    enum Skill {
        LANCE(80), PULSE(200), DOMINION(400), REFLECTION(320),
        PULL(160), REVERSE(320), SINGULARITY(560), BARRIER(360),
        DISASSEMBLE(160), ARSENAL(240), RECALL(500), BASTION(360),
        STEP(100), SEVER(280), FOLD(400), EXCHANGE(440),
        SUSPEND(400), REWIND(600), ECHO(360), HASTE(400),
        RIFT(280), EXILE(600), FRACTURE(500), SANCTUARY(480),
        REFUSAL(0), DEFER(400), CAUSAL(500), VERDICT(700);
        final int cooldown;
        Skill(int cooldown) { this.cooldown = cooldown; }
    }
    enum Phase { WAITING, AWAKENING, ENERGY, CLEARED }
    static double force(double distance, double radius) {
        if (distance<=0.8 || distance>radius) return 0;
        return Math.min(.34,(distance-.8)*.11);
    }
    static boolean shieldStops(boolean raised,boolean energyLane,double facingDotTravel){
        // Both vectors are horizontal unit vectors. A head-on beam travels against the look vector.
        return raised && energyLane && front(-facingDotTravel,1);
    }
    static boolean front(double dot, double distance) {
        return distance>0 && dot>=distance*.5;
    }
    final Progression progression;
    Mechanics(){this(false);}
    Mechanics(boolean phases){progression=new Progression(phases);}
    boolean unlocked(int slot){return progression.unlocked(slot,finale.active());}
    final Finale finale=new Finale();
    final Stability stability=new Stability();
    final Pillars pillars=new Pillars();
    private int barrierUntil;
    boolean barrier(){return clock<barrierUntil;}
    private Phase phase = Phase.WAITING;
    private final EnumMap<Skill,Integer> next = new EnumMap<>(Skill.class);
    private int clock, guardUntil, hp = 800, seals = 3;
    Phase phase() {return phase;}
    int tick() {return clock;}
    int hp() {return hp;}
    int seals() {return seals;}
    boolean awaken() {
        if (phase != Phase.WAITING) return false;
        phase = Phase.AWAKENING;
        return true;
    }
    void advance(){advance(0);}
    void advance(int fighters) {
        if (phase == Phase.WAITING || phase == Phase.CLEARED) return;
        if (++clock == 400){
            progression.freeze(fighters);
            hp=progression.maximum();
            phase=Phase.ENERGY;
        }
        stability.tick(clock,finale.age(clock));
        if(finale.complete(clock))phase=Phase.CLEARED;
    }
    int remaining(Skill skill) {return Math.max(0,next.getOrDefault(skill,0)-clock);}
    boolean cast(Skill skill) {
        if (phase != Phase.ENERGY || !unlocked(skill.ordinal()/4) || finale.intro(clock) || finale.locked(clock) || skill==Skill.REFUSAL || remaining(skill)>0) return false;
        if(!finale.active() && skill.cooldown>=300)stability.spend(5,clock);
        if(skill==Skill.BARRIER) barrierUntil=clock+60;
        next.put(skill,clock+skill.cooldown+pillars.bonus(skill.ordinal()/4,skill.cooldown));
        if(skill == Skill.REFLECTION) guardUntil=clock+40;
        return true;
    }
    boolean guarding(){return clock < guardUntil;}
    void interrupt(){
        if(phase==Phase.ENERGY && seals>0) seals--;
    }
    void restoreHp(int previous){
        if(phase==Phase.ENERGY && !finale.active())hp=Math.clamp(previous,hp,Math.min(progression.maximum(),hp+60));
    }
    void hit(boolean ranged){
        if(phase!=Phase.ENERGY || (ranged && guarding())) return;
        if(finale.active())return;
        hp=Math.max(0,hp-finale.reduce(clock,seals>0?10:25));
        progression.observe(hp);
        if(hp==0)finale.begin(clock);
    }
    static int awakeningPillar(int tick){
        return tick>=386 && tick<400 && tick%2==0 ? (tick-386)/2 : -1;
    }
    static final class HitTotals {
        private double lost,absorbed;
        void record(double hpBefore,double hpAfter,double shieldBefore,double shieldAfter){
            lost+=Math.max(0,hpBefore-hpAfter);
            absorbed+=Math.max(0,shieldBefore-shieldAfter);
        }
        String summary(){
            return String.format(Locale.ROOT,"%.2f HP lost • %.2f absorbed",lost,absorbed);
        }
    }
    static double practiceDamage(int points,double health){
        return Math.max(0,Math.min(Math.min(6,points),health-2));
    }
    record ShieldPoint(double side,double height,double forward){}
    private static final ShieldPoint[] SHIELD_ARC=new ShieldPoint[13];
    static {
        for(int i=-6;i<=6;i++){
            double a=i*Math.PI/18;
            SHIELD_ARC[i+6]=new ShieldPoint(.86*Math.sin(a),.15*Math.cos(3*a),.86*Math.cos(a));
        }
    }
    static ShieldPoint shieldArc(int i){return SHIELD_ARC[i+6];}
    static final double HALF_LANE=1.15;
    static double markerStart(int remaining){
        return Math.floorMod(-remaining,8)*.5;
    }
    static boolean lane(double forward, double sideways, double range) {
        return forward>=0 && forward<=range && Math.abs(sideways)<=HALF_LANE;
    }
    static boolean pulse(double distance, double feet, double radius) {
        return Math.abs(feet)<0.8 && Math.abs(distance-radius)<=0.6;
    }
    static double smooth(double value) {
        double t=Math.clamp(value,0,1);
        return t*t*(3-2*t);
    }
}

package dev.absolute;

import static dev.absolute.Mechanics.*;
import static dev.absolute.Mechanics.Skill.*;
public class MechanicsTest {
    static void check(boolean v){if(!v) throw new AssertionError();}
    public static void main(String[] args){
        Mechanics m=new Mechanics();
        m.advance();
        check(m.tick()==0 && !m.cast(PULSE));
        check(m.awaken() && !m.awaken());
        for(int i=0;i<399;i++)m.advance();
        m.interrupt();
        m.hit(false);
        check(m.seals()==3 && m.hp()==800 && !m.cast(LANCE));
        m.advance();
        check(m.cast(LANCE) && !m.cast(LANCE) && m.cast(REFLECTION));
        m.hit(true);
        check(m.hp()==800);
        m.hit(false);
        check(m.hp()==790);
        for(int i=0;i<40;i++)m.advance();
        m.hit(true);
        check(m.hp()==780 && m.remaining(LANCE)==40);
        for(int i=0;i<40;i++)m.advance();
        check(m.cast(LANCE));
        for(int i=0;i<8;i++)m.interrupt();
        m.hit(false);
        check(m.hp()==755 && m.seals()==0);
        for(int i=0;i<100;i++)m.hit(false);
        check(m.phase()==Phase.CLEARED && m.hp()==0 && !m.cast(DOMINION));
        check(lane(40,1,40) && !lane(-1,0,40) && !lane(41,0,40) && !lane(10,-1.2,40));
        check(pulse(3,0,3) && !pulse(3,1,3) && !pulse(1,0,3));
        check(smooth(-1)==0 && smooth(0.5)==0.5 && smooth(2)==1);
        check(new Mechanics().hp()==800);
        check(force(0,7)==0 && force(7.1,7)==0 && force(7,7)==.34);
        check(force(1,7)>0 && force(1,7)<force(3,7));
        check(front(.5,1) && !front(.49,1) && !front(-1,1) && !front(0,0));
        Mechanics g=new Mechanics();
        g.awaken();
        for(int i=0;i<400;i++)g.advance();
        for(Skill s:new Skill[]{PULL,REVERSE,SINGULARITY,BARRIER})check(g.cast(s)&&!g.cast(s));
        check(g.barrier() && !g.guarding());
        for(int i=0;i<60;i++)g.advance();
        check(!g.barrier() && g.remaining(PULL)==100 && g.remaining(SINGULARITY)==500);
        Matter matter=new Matter();
        check(!matter.cast(g,ARSENAL) && g.remaining(ARSENAL)==0);
        check(matter.cast(g,DISASSEMBLE) && !matter.cast(g,BASTION));
        advance(g,matter,24);
        check(matter.cast(g,BASTION) && !matter.block(g.tick()));
        advance(g,matter,12);
        for(int i=0;i<3;i++)check(matter.block(g.tick()));
        check(!matter.block(g.tick()));
        advance(g,matter,1);
        check(matter.form==Matter.Form.RETURN);
        advance(g,matter,24);
        check(matter.form==Matter.Form.EMPTY && !matter.cast(g,DISASSEMBLE));
        advance(g,matter,99);
        check(matter.cast(g,DISASSEMBLE));
        advance(g,matter,24);
        check(matter.cast(g,ARSENAL));
        check(Matter.travel(18,0)==0 && Matter.travel(25,0)==7 && Matter.travel(25,8)==0);
        check(Matter.travel(66,8)==32 && Matter.travel(67,8)==32);
        advance(g,matter,20);
        check(matter.cast(g,RECALL));
        advance(g,matter,24);
        check(matter.form==Matter.Form.EMPTY);
        advance(g,matter,100);
        check(matter.cast(g,DISASSEMBLE));
        advance(g,matter,348);
        check(matter.form==Matter.Form.EMPTY);
        check(Space.standable(64,"GRASS_BLOCK",true,true));
        check(!Space.standable(64,"MAGMA_BLOCK",true,true) && !Space.standable(64,"AIR",true,true));
        check(!Space.standable(64.5,"STONE",true,true) && !Space.standable(64,"STONE",false,true) && !Space.standable(64,"STONE",true,false));
        check(Space.gateHit(4,0,0) && !Space.gateHit(-1,0,0) && !Space.gateHit(4,2,0) && !Space.gateHit(4,0,2));
        for(Skill s:new Skill[]{STEP,SEVER,FOLD,EXCHANGE})check(g.cast(s) && !g.cast(s));
        System.out.println("PASS: Space landing, clearance, gate and cooldown checks");
        System.out.println("PASS: Matter invalid casts, cooldown, wall, volley, recall and timeout");
        System.out.println("PASS: force limits, barrier arc and four Gravity cooldowns");
        System.out.println("PASS: phase boundaries, cooldowns, guard, pillar, clear, geometry and reset");
    }
    static void advance(Mechanics m,Matter matter,int count){
        for(int i=0;i<count;i++){m.advance();matter.advance(m.tick());}
    }
}

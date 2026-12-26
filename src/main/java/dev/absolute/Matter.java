package dev.absolute;

import static dev.absolute.Mechanics.Skill;

// The same clock drives both visuals and gameplay. Each cast owns at most one formation.
final class Matter {
    enum Form { EMPTY, RISING, READY, VOLLEY, WALL, RETURN }
    Form form=Form.EMPTY;
    int began;
    int strength;
    int age(int now){return now-began;}
    boolean cast(Mechanics m,Skill skill){
        boolean valid=switch(skill){
            case DISASSEMBLE -> form==Form.EMPTY;
            case ARSENAL,BASTION -> form==Form.READY;
            case RECALL -> form==Form.READY || form==Form.WALL || form==Form.VOLLEY;
            default -> false;
        };
        if(!valid || !m.cast(skill))return false;
        form=switch(skill){
            case DISASSEMBLE -> Form.RISING;
            case ARSENAL -> Form.VOLLEY;
            case BASTION -> Form.WALL;
            default -> Form.RETURN;
        };
        began=m.tick();
        strength=form==Form.WALL?3:0;
        return true;
    }
    boolean block(int t){
        if(form!=Form.WALL || age(t)<12 || strength==0)return false;
        strength--;
        return true;
    }
    void advance(int t){
        int a=age(t);
        Form next=switch(form){
            case RISING -> a>=24?Form.READY:form;
            case READY -> a>=300?Form.RETURN:form;
            case VOLLEY -> a>=66?Form.RETURN:form;
            case WALL -> a>=120 || strength==0?Form.RETURN:form;
            case RETURN -> a>=24?Form.EMPTY:form;
            default -> form;
        };
        if(form!=next){form=next;began=t;}
    }
    static double travel(int age,int index){
        return Math.clamp(age-18-index*2,0,32);
    }
}

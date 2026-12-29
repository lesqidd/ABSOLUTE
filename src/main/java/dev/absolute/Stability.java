package dev.absolute;

final class Stability {
    enum Stage { ASCENDED, DISTORTED, FRACTURED, REJECTED, TERMINAL, COLLAPSE }
    private int value=100,nextRecovery,initial=-1;
    int value(){return value;}
    Stage stage(){
        return value>75?Stage.ASCENDED:value>50?Stage.DISTORTED:value>25?Stage.FRACTURED:
            value>10?Stage.REJECTED:value>0?Stage.TERMINAL:Stage.COLLAPSE;
    }
    void spend(int cost,int now){
        if(initial>=0||cost<=0)return;
        value=Math.max(1,value-cost);
        nextRecovery=now+160;
    }
    void tick(int now,int age){
        if(age>=0){
            if(initial<0)initial=value;
            value=(initial*Math.max(0,1060-age)+1059)/1060;
        }else if(value<100&&now>=nextRecovery){
            value++;nextRecovery=now+40;
        }
    }
    boolean permitsCombo(boolean finale){return finale||value>1;}
}

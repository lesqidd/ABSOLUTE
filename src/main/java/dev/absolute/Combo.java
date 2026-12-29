package dev.absolute;

enum Combo {
    HORIZON(0,1), SEVERANCE(0,3), RUPTURE(0,5), PARADOX(4,6),
    COLLAPSE(1,2), DISPLACEMENT(3,4), SEAM(2,3),
    REBUILD(2,4), PRISON(1,5), MONUMENT(2,6);
    final int a,b;
    Combo(int a,int b){this.a=a;this.b=b;}
    static Combo pair(int x,int y){
        for(Combo c:values())if(c.a==Math.min(x,y)&&c.b==Math.max(x,y))return c;
        return null;
    }
    static final class Window {
        private int first=-1,until,ready;
        int left(int now){return Math.max(0,ready-now);}
        boolean armed(int now){return first>=0 && now<until;}
        void cancel(){first=-1;}
        boolean arm(int slot,int now){
            if(left(now)>0||armed(now))return false;
            for(Combo c:values())if(c.a==slot||c.b==slot){
                first=slot;until=now+60;return true;
            }
            return false;
        }
        Combo commit(int slot,int now,boolean hasMemory){
            Combo c=armed(now)?pair(first,slot):null;
            cancel();
            if(c==null || (c==PARADOX&&!hasMemory))return null;
            ready=now+500;
            return c;
        }
    }
}

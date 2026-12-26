package dev.absolute;

final class RealmLayout {
    static boolean island(int x,int z){
        return x*x+z*z<=18*18 || satellite(x,z) || satellite(z,x)
            || Math.abs(x)<=2 && Math.abs(z)<=30 || Math.abs(z)<=2 && Math.abs(x)<=30;
    }
    static boolean satellite(int x,int z){
        int d=Math.abs(x)-30;
        return d*d+z*z<=49;
    }
    static boolean hazardous(double side,int wave){
        return Math.abs(side)<=10 && Math.floorMod((int)Math.floor((side+2)/4),2)==wave%2;
    }
    static boolean goal(double x,double z){
        return Math.hypot(x-30.5,z-4.5)<=1.25;
    }
}

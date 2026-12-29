package dev.absolute;

final class Hazards {
    static boolean seam(double forward,double side,double height){
        return forward>=0&&forward<=24&&Math.abs(side)<=2&&Math.abs(height)<=2
            && Math.abs(forward-12)>2;
    }
    static boolean zone(double dx,double dy,double dz,double radius){
        return Math.abs(dy)<=2 && dx*dx+dz*dz<=radius*radius;
    }
}

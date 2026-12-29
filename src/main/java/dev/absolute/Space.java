package dev.absolute;

final class Space {
    static boolean standable(double y,String floor,boolean feet,boolean head){
        if(!feet || !head || Math.abs(y-Math.rint(y))>.001)return false;
        return switch(floor){
            case "STONE","GRASS_BLOCK","DIRT","BEDROCK","OBSIDIAN","END_STONE",
                 "POLISHED_DEEPSLATE","COBBLESTONE","SMOOTH_STONE","STONE_BRICKS","AMETHYST_BLOCK" -> true;
            default -> false;
        };
    }
    // Coordinates relative to the gate's horizontal unit normal. The beam is
    // one block above the caster. The ellipse centre is 1.5 above the gate base.
    static double gateDistance(double forward,double side,double height,double aimForward,double aimSide){
        if(Math.abs(aimForward)<1e-6)return -1;
        double distance=forward/aimForward;
        if(distance<1 || distance>40)return -1;
        double x=(side-distance*aimSide)/1.4, y=(height+.5)/1.5;
        return x*x+y*y<=1+1e-10?distance:-1;
    }
}

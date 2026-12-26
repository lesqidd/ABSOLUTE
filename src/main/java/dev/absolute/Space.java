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
    static boolean gateHit(double forward,double height,double side){
        return forward>=1 && forward<=40 && Math.abs(height)<=1 && Math.abs(side)<=1.4;
    }
}

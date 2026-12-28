package dev.absolute;

import java.util.*;

final class EndCourt {
    enum Finish { STONE, GILT, INLAY, PILLAR, CROWN }
    // Local coordinates use the same radial axis as the combat target.
    record Piece(int school,Finish finish,double side,double height,double radius,
                 double width,double tall,double depth,double roll,double yaw){}
    static List<Piece> design(){
        List<Piece> pieces=new ArrayList<>();
        for(int i=0;i<7;i++){
            pieces.add(new Piece(i,Finish.GILT,0,.018,2.45,2.14,.03,.16,0,0));
            pieces.add(new Piece(i,Finish.STONE,0,.018,4.52,1.55,.03,3.65,0,0));
            for(int j=0;j<4;j++){
                int sign=(j+i)%2==0?1:-1;
                double r=8.85+3.46*j;
                pieces.add(new Piece(i,Finish.STONE,.14*sign,.018,r,1.84,.03,3.18,0,.09*sign));
                pieces.add(new Piece(i,Finish.INLAY,.14*sign,.045,r,.16,.02,2.82,0,.09*sign));
            }
            // Suspended shafts leave the Gravity anchor and moving seals unobstructed.
            double bottom=i==1?5.25:3.15,top=bottom+2.8+.42*(i%3);
            pieces.add(new Piece(i,Finish.PILLAR,0,(bottom+top)/2,7,.82,top-bottom,.82,0,0));
            for(int s:new int[]{-1,1}){
                double x=.58*s,h=.25,w=.28,t=1.65,roll=0;
                switch(i){
                    case 0 -> roll=-s*.43;                       // fork
                    case 1 -> {h=s*.38;w=1.95;t=.22;x=0;}      // stacked bars
                    case 2 -> {h=s*.38;w=t=.84;}                // stepped cubes
                    case 3 -> {x=.82*s;t=2.1;}                  // twin uprights
                    case 4 -> {x=0;roll=s*.58;t=2.2;}           // hourglass
                    case 5 -> {h=s*.55;roll=s*.78;w=t=.86;}     // offset diamonds
                    case 6 -> {x=.46*s;roll=s*.58;h=.62;}       // converging tips
                }
                pieces.add(new Piece(i,Finish.CROWN,x,top+h,7,w,t,.46,roll,0));
            }
        }
        // Build one radial layer at a time so all seven paths emerge together.
        int layers=pieces.size()/7;
        var ordered=new ArrayList<Piece>(pieces.size());
        for(int layer=0;layer<layers;layer++)
            for(int school=0;school<7;school++)ordered.add(pieces.get(school*layers+layer));
        return List.copyOf(ordered);
    }
}

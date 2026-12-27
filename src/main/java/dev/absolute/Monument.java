package dev.absolute;

import java.util.*;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.joml.Matrix4f;

/** A temporary memorial, reconstructed from the saved encounter. */
final class Monument {
    private final List<Display> parts=new ArrayList<>();
    private BukkitTask timeout;
    void clear(){
        if(timeout!=null)timeout.cancel();
        timeout=null;
        parts.forEach(Display::remove);
        parts.clear();
    }
    private void block(Location centre,double x,double y,double z,float w,float h,Material material){
        Location at=centre.clone().add(x-w/2,y,z-w/2);
        parts.add(at.getWorld().spawn(at,BlockDisplay.class,d->{
            d.setPersistent(false);
            d.setBlock(material.createBlockData());
            d.setTransformationMatrix(new Matrix4f().scale(w,h,w));
        }));
    }
    void show(Plugin plugin,Player p,Chronicle entry){
        clear();
        Location centre=p.getLocation().toBlockLocation().add(.5,0,.5);
        centre.setYaw(0);centre.setPitch(0);
        try {
            block(centre,0,0,0,2,.22f,Material.POLISHED_BLACKSTONE);
            block(centre,0,.22,0,1.45f,.08f,Material.GOLD_BLOCK);
            block(centre,0,.30,0,1.35f,.58f,Material.OBSIDIAN);
            block(centre,0,1.15,0,.43f,.43f,Material.SEA_LANTERN);
            for(int i=0;i<7;i++){
                double angle=2*Math.PI*i/7,x=3*Math.cos(angle),z=3*Math.sin(angle);
                block(centre,x,0,z,.64f,1.8f,Material.POLISHED_BLACKSTONE_BRICKS);
                block(centre,x,1.8,z,.68f,.1f,Material.GOLD_BLOCK);
                block(centre,x,1.9,z,.49f,.47f,i<entry.pillars()?Material.OBSIDIAN:Material.AMETHYST_BLOCK);
            }
            parts.add(centre.getWorld().spawn(centre.clone().add(0,2.25,0),TextDisplay.class,d->{
                d.setPersistent(false);
                d.setBillboard(Display.Billboard.CENTER);
                d.setLineWidth(310);
                d.text(Component.text("THE FALL OF DIVINITY\n",NamedTextColor.GOLD)
                    .append(Component.text(entry.summary()+"\n"+entry.stats()+"\nSurvivors • "+entry.names(true),NamedTextColor.WHITE))
                    .append(Component.text("\n/absolute history",NamedTextColor.AQUA)));
            }));
            timeout=Bukkit.getScheduler().runTaskLater(plugin,this::clear,1200);
        } catch(RuntimeException ex){clear();throw ex;}
    }
}

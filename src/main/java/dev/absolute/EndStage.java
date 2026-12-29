package dev.absolute;

import java.io.File;
import java.util.Random;
import org.bukkit.*;
import org.bukkit.entity.EnderDragon;
import org.bukkit.event.*;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;

// Disposable End dimension only. Keep the arena away from vanilla's fountain and platform.
final class EndStage extends ChunkGenerator implements Listener {
    static final String NAME="absolute_end_stage";
    static final String MARKER="absolute-end-rehearsal-v1";
    private World world;
    boolean owns(World w){return world!=null && w==world;}
    Location centre(){return new Location(world,256.5,81,.5);}
    boolean ready(){return world!=null && world.getEnvironment()==World.Environment.THE_END
        && world.getEntitiesByClass(EnderDragon.class).isEmpty() && NullRealm.clear(centre());}
    boolean prepare(){
        if(world!=null)return ready();
        File folder=new File(Bukkit.getWorldContainer(),NAME);
        if(Bukkit.getWorld("absolute_lab")==null || Bukkit.getWorld(NAME)!=null ||
            (folder.exists()&&!new File(folder,MARKER).isFile()))return false;
        World made=new WorldCreator(NAME).environment(World.Environment.THE_END)
            .generator(this).generateStructures(false).createWorld();
        if(made==null || made.getEnvironment()!=World.Environment.THE_END)return false;
        try{new File(made.getWorldFolder(),MARKER).createNewFile();}
        catch(java.io.IOException ex){Bukkit.getLogger().warning("Cannot mark End rehearsal world: "+ex);return false;}
        world=made;
        world.setSpawnLocation(256,81,0);
        world.setGameRule(GameRule.DO_MOB_SPAWNING,false);
        return ready();
    }
    @EventHandler(priority=EventPriority.HIGHEST)
    public void dragon(CreatureSpawnEvent event){
        if(event.getEntity() instanceof EnderDragon && owns(event.getLocation().getWorld()))
            event.setCancelled(true);
    }
    @Override public Location getFixedSpawnLocation(World w,Random r){return new Location(w,256.5,81,.5);}
    @Override public void generateNoise(WorldInfo info,Random random,int cx,int cz,ChunkData data){
        if(Math.abs(cx-16)>4||Math.abs(cz)>4)return;
        for(int i=0;i<16;i++)for(int j=0;j<16;j++){
            int x=cx*16+i-256,z=cz*16+j;
            int d=x*x+z*z;
            if(d>48*48)continue;
            int bottom=57+d/130+Math.floorMod(13*x+7*z,3);
            data.setRegion(i,bottom,j,i+1,80,j+1,Material.END_STONE);
            boolean ring=(d>=12 && d<=20)||(d>=156 && d<=172);
            data.setBlock(i,80,j,ring?Material.OBSIDIAN:d<=9?Material.POLISHED_DEEPSLATE:Material.END_STONE);
        }
    }
}

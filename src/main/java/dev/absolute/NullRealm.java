package dev.absolute;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.generator.*;
import org.bukkit.persistence.PersistentDataType;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.io.File;

final class NullRealm extends ChunkGenerator {
    static final String NAME="absolute_null_realm";
    private final NamespacedKey origin,originWorld,pending;
    private World world;
    private final Journey journal;
    private final ReturnWriter writer;
    private final Map<UUID,Journey.Return> cached=new HashMap<>();
    private final java.util.logging.Logger log;
    NullRealm(Absolute plugin){
        journal=new Journey(plugin.getDataFolder().toPath().resolve("returns"));
        pending=new NamespacedKey(plugin,"return_pending");
        try{
            int count=journal.discardInterrupted();
            if(count>0)plugin.getLogger().info("Discarded "+count+" interrupted return writes.");
        }catch(java.io.IOException ex){plugin.getLogger().warning("Return cleanup failed: "+ex);}
        writer=new ReturnWriter(journal);
        origin=new NamespacedKey(plugin,"lab_origin");
        originWorld=new NamespacedKey(plugin,"lab_origin_world");
        log=plugin.getLogger();
    }
    void shutdown(){
        if(!writer.drain())log.warning("Return writer still busy after shutdown wait. Keep return files for recovery.");
    }
    CompletableFuture<Void> preload(){
        List<CompletableFuture<Chunk>> chunks=new ArrayList<>();
        for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)
            chunks.add(world.getChunkAtAsync(x,z,true));
        return CompletableFuture.allOf(chunks.toArray(CompletableFuture[]::new));
    }
    boolean owns(World w){return world!=null && w==world;}
    boolean prepare(){return open() && verify();}
    CompletableFuture<Void> loadChecks(){
        return CompletableFuture.allOf(RealmLayout.CHECK_CHUNKS.stream()
            .map(c->world.getChunkAtAsync(c.x(),c.z(),true)).toArray(CompletableFuture[]::new));
    }
    boolean checksLoaded(){
        return world!=null && RealmLayout.CHECK_CHUNKS.stream().allMatch(c->world.isChunkLoaded(c.x(),c.z()));
    }
    boolean open(){
        if(world!=null)return Bukkit.getWorld(NAME)==world;
        if(Bukkit.getWorld("absolute_lab")==null || Bukkit.getWorld(NAME)!=null)return false;
        File folder=new File(Bukkit.getWorldContainer(),NAME);
        if(folder.exists() && !new File(folder,"absolute-rehearsal-v1").isFile())return false;
        world=new WorldCreator(NAME).generator(this).generateStructures(false).createWorld();
        if(world==null)return false;
        try{new File(world.getWorldFolder(),"absolute-rehearsal-v1").createNewFile();}
        catch(java.io.IOException e){throw new IllegalStateException(e);}
        world.setSpawnLocation(0,81,0);
        world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE,false);
        world.setGameRule(GameRule.DO_MOB_SPAWNING,false);
        world.setTime(18000);
        return true;
    }
    boolean verify(){
        for(var a:RealmLayout.LANDINGS)
            if(!clear(at(a.x(),a.z())))return false;
        var gap=RealmLayout.VOID_CHECK;
        return world.getBlockAt(gap.x(),80,gap.z()).getType().isAir();
    }
    @Override public void generateNoise(WorldInfo info, Random random,int cx,int cz,ChunkData data){
        if(Math.abs(cx)>3 || Math.abs(cz)>3)return;
        for(int i=0;i<16;i++)for(int j=0;j<16;j++){
            int x=cx*16+i,z=cz*16+j;
            if(!RealmLayout.island(x,z))continue;
            int base=76+Math.floorMod(x*31+z*17,4);
            data.setRegion(i,base,j,i+1,80,j+1,Material.BLACKSTONE);
            Material top=x==30 && z==4?Material.AMETHYST_BLOCK:
                (Math.abs(x)==2 || Math.abs(z)==2)?Material.OBSIDIAN:Material.POLISHED_DEEPSLATE;
            data.setBlock(i,80,j,top);
            if((x==0 || z==0) && (Math.abs(x)+Math.abs(z))%5==0)data.setBlock(i,79,j,Material.SEA_LANTERN);
        }
    }
    @Override public Location getFixedSpawnLocation(World w,Random r){return new Location(w,.5,81,.5);}
    Location at(int x,int z){return new Location(world,x+.5,81,z+.5);}
    static boolean clear(Location l){
        var b=l.getBlock();
        return l.getWorld().getWorldBorder().isInside(l) &&
            Space.standable(l.getY(),b.getRelative(0,-1,0).getType().name(),b.getType().isAir(),b.getRelative(0,1,0).getType().isAir());
    }
    boolean enter(Player p){
        return world!=null && enterAt(p,at(0,0));
    }
    Journey.Return labReturn(Player p){
        var data=p.getPersistentDataContainer();
        World lab=Bukkit.getWorld("absolute_lab");
        if(lab==null || !data.has(originWorld,PersistentDataType.STRING)
            || !lab.getUID().toString().equals(data.get(originWorld,PersistentDataType.STRING))
            || !data.has(origin,PersistentDataType.INTEGER_ARRAY))return null;
        int[] old=data.get(origin,PersistentDataType.INTEGER_ARRAY);
        return old.length==3?new Journey.Return(lab.getUID(),old[0],old[1],old[2]):null;
    }
    boolean enterAt(Player p,Location dest){
        if(!clear(dest)||p.isInsideVehicle()||!p.getPassengers().isEmpty())return false;
        Location from=p.getLocation().toCenterLocation().subtract(0,.5,0);
        if(!clear(from))return false;
        forget(p);
        remember(p,new Journey.Return(from.getWorld().getUID(),from.getBlockX(),from.getBlockY(),from.getBlockZ()));
        if(p.teleport(dest) && p.getWorld()==dest.getWorld() && p.getLocation().distanceSquared(dest)<=.25)return true;
        if(p.getWorld()==from.getWorld())clearCheckpoint(p);
        return false;
    }
    // A player save in the realm carries a fallback even if a later exit
    // removed the journal file before the lab position reached disk.
    void checkpoint(Player p){
        remember(p,Objects.requireNonNull(cached.get(p.getUniqueId())));
    }
    private void remember(Player p,Journey.Return r){
        var data=p.getPersistentDataContainer();
        data.set(originWorld,PersistentDataType.STRING,r.world().toString());
        data.set(origin,PersistentDataType.INTEGER_ARRAY,new int[]{r.x(),r.y(),r.z()});
    }
    private void clearCheckpoint(Player p){
        var data=p.getPersistentDataContainer();
        data.remove(origin);
        data.remove(originWorld);
        data.remove(pending);
    }
    boolean pending(Player p){return p.getPersistentDataContainer().has(pending);}
    void arrivedInLab(Player p){
        if(pending(p)){p.sendMessage("Return pending. Retry with /absolute realm exit.");return;}
        if(p.getPersistentDataContainer().has(origin))forget(p);
    }
    CompletableFuture<Void> store(Map<UUID,Journey.Return> positions){
        cached.putAll(positions);
        return writer.save(positions);
    }
    void uncache(Player p){cached.remove(p.getUniqueId());}
    void forget(Player p){
        clearCheckpoint(p);
        UUID id=p.getUniqueId();
        cached.remove(id);
        writer.remove(id).exceptionally(error->{log.warning("Return record retained for "+id);return null;});
    }
    boolean exit(Player p){
        World lab=Bukkit.getWorld("absolute_lab");
        if(lab==null)return false;
        var data=p.getPersistentDataContainer();
        int[] old=data.has(origin,PersistentDataType.INTEGER_ARRAY)?data.get(origin,PersistentDataType.INTEGER_ARRAY):null;
        boolean matching=!data.has(originWorld) || (data.has(originWorld,PersistentDataType.STRING)
            && lab.getUID().toString().equals(data.get(originWorld,PersistentDataType.STRING)));
        Location dest=matching && old!=null && old.length==3?new Location(lab,old[0]+.5,old[1],old[2]+.5):null;
        try{
            Journey.Return saved=cached.get(p.getUniqueId());
            if(saved==null && dest==null)saved=journal.read(p.getUniqueId());
            if(saved!=null){
                dest=saved.world().equals(lab.getUID())?new Location(lab,saved.x()+.5,saved.y(),saved.z()+.5):null;
            }
        }catch(java.io.IOException e){Bukkit.getLogger().warning("Invalid return record. Checking lab spawn.");dest=null;}
        if(dest==null||!clear(dest)){
            Location spawn=lab.getSpawnLocation();
            dest=null;
            for(int i=-5;i<=5 && dest==null;i++)for(int j=-5;j<=5;j++){
                int x=spawn.getBlockX()+i,z=spawn.getBlockZ()+j;
                Location test=new Location(lab,x+.5,lab.getHighestBlockYAt(x,z)+1,z+.5);
                if(clear(test)){dest=test;break;}
            }
        }
        data.set(pending,PersistentDataType.BYTE,(byte)1);
        if(dest==null)return false;
        Location expected=dest.clone();
        if(!p.teleport(dest) || p.getWorld()!=lab || p.getLocation().distanceSquared(expected)>.25){
            log.warning("Return cancelled or redirected for "+p.getUniqueId()+". Checkpoint retained.");
            return false;
        }
        forget(p);
        p.setFallDistance(0);
        return true;
    }
}

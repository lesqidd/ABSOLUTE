package dev.absolute;

import java.util.*;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.bossbar.BossBar;
import static dev.absolute.Mechanics.*;

public final class Absolute extends JavaPlugin implements Listener {
    private static final String WORLD="absolute_lab";
    private NamespacedKey tag,previousSlot;
    private org.bukkit.block.data.BlockData risingStone;
    private final Map<Material,org.bukkit.block.data.BlockData> tiles=new EnumMap<>(Material.class);
    private org.bukkit.block.data.BlockData tileData(Material material){
        return tiles.computeIfAbsent(material,m->m.createBlockData());
    }
    private volatile Lab lab;
    private NullRealm realm;
    private final EndStage endStage=new EndStage();
    private boolean rehearsalWorld(World w){return realm.owns(w)||endStage.owns(w);}
    private final Set<Player> moving=new HashSet<>();

    private final Monument monument=new Monument();
    private Legacy legacy;
    private NamespacedKey fallenKey;
    private void trialError(Exception ex){
        legacy=null;
        getLogger().severe("End trial unavailable until restart. Check rehearsal-only data. "+ex);
    }
    private void claim(Player p){
        if(legacy==null || !p.getWorld().getName().equals(WORLD) || p.isDead() || lab!=null || realm.pending(p)){
            p.sendMessage("Claim after the trial ends in absolute_lab with trials enabled.");return;
        }
        Legacy.Grant grant=legacy.grant(p.getUniqueId());
        if(grant==null){p.sendMessage("No trial reward assigned.");return;}
        if(grant.delivery()==Legacy.Delivery.DELIVERED){p.sendMessage("Trial reward already delivered.");return;}
        var key=new NamespacedKey(this,"trial_reward");
        String serial=grant.serial().toString();
        var inv=p.getInventory();
        boolean found=Arrays.stream(inv.getContents()).anyMatch(item->item!=null &&
            serial.equals(item.getPersistentDataContainer().get(key,PersistentDataType.STRING)));
        try {
            if(grant.delivery()==Legacy.Delivery.ISSUING){
                if(found){
                    p.saveData();
                    legacy.advance(grant);
                    p.sendMessage("Existing trial reward confirmed.");
                } else p.sendMessage("Delivery uncertain. Ask an operator to inspect the trial record.");
                return;
            }
            if(found){p.sendMessage("Unexpected reward serial. Ask an operator to inspect the trial record.");return;}
            int slot=inv.firstEmpty();
            if(slot<0){p.sendMessage("Free one inventory slot, then use /absolute claim again.");return;}
            boolean broken=legacy.fallen(p.getUniqueId());
            String name=broken?"Shattered Axiom":"Heart of Creation";
            var item=new ItemStack(broken?Material.ECHO_SHARD:Material.PRISMARINE_CRYSTALS);
            item.editMeta(meta->{
                meta.itemName(Component.text(name,broken?net.kyori.adventure.text.format.NamedTextColor.GRAY:
                    net.kyori.adventure.text.format.NamedTextColor.AQUA));
                meta.lore(List.of(Component.text(broken?"Seven seals. No voice answers.":"One beat survived the silence."),
                    Component.text("Rehearsal • "+p.getName())));
                meta.getPersistentDataContainer().set(key,PersistentDataType.STRING,serial);
                if(getConfig().getBoolean("shard-pack"))meta.setItemModel(new NamespacedKey(this,broken?"axiom_broken":"heart_of_creation"));
            });
            legacy.advance(grant);
            inv.setItem(slot,item);
            p.saveData();
            legacy.advance(legacy.grant(p.getUniqueId()));
            p.sendMessage("Received "+name+".");
        } catch(Exception ex){
            getLogger().severe("Trial claim "+serial+" requires inspection: "+ex);
            p.sendMessage("Claim paused. Ask an operator to check the trial record.");
        }
    }
    private void reconcile(Player p){
        var hp=p.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH);
        if(hp==null || fallenKey==null)return;
        boolean fallen=legacy!=null && legacy.fallen(p.getUniqueId()) && endStage.owns(p.getWorld());
        if(!fallen){hp.removeModifier(fallenKey);return;}
        if(hp.getModifier(fallenKey)==null){
            hp.addTransientModifier(new org.bukkit.attribute.AttributeModifier(fallenKey,-4,
                org.bukkit.attribute.AttributeModifier.Operation.ADD_NUMBER));
            if(!p.isDead() && p.getHealth()>hp.getValue())p.setHealth(hp.getValue());
            p.sendMessage("The Fallen Absolute • two hearts lost inside the End trial.");
        }
    }
    public void onEnable(){
        saveDefaultConfig();
        fallenKey=new NamespacedKey(this,"fallen_absolute_trial");
        if(getConfig().getBoolean("legacy-trial") && Bukkit.getWorlds().getFirst().getName().equals(WORLD)){
            try {
                legacy=new Legacy(getDataFolder().toPath().resolve("rehearsal-only/end-trial.txt"),
                    Bukkit.getWorlds().getFirst().getUID());
                getLogger().info(legacy.status());
            } catch(Exception ex){trialError(ex);}
        }
        // Prepare the reusable block state before any player starts awakening.
        long started=System.nanoTime();
        risingStone=Material.CRYING_OBSIDIAN.createBlockData();
        getLogger().info(String.format(Locale.ROOT,"Prepared awakening stone in %.3f ms",(System.nanoTime()-started)/1e6));
        // Exercise the cold display conversion path without adding an entity to any world.
        World training=Bukkit.getWorld(WORLD);
        if(training!=null){
            long before=System.nanoTime();
            BlockDisplay sample=training.createEntity(new Location(training,0,80,0),BlockDisplay.class);
            sample.setBlock(tileData(Material.GOLD_BLOCK));
            sample.setTransformationMatrix(new org.joml.Matrix4f().scale(.5f));
            sample.setBrightness(new Display.Brightness(14,0));
            getLogger().info(String.format(Locale.ROOT,"Prepared unspawned court display in %.3f ms",
                (System.nanoTime()-before)/1e6));
        }
        realm=new NullRealm(this);
        getServer().getPluginManager().registerEvents(endStage,this);
        if(new java.io.File(Bukkit.getWorldContainer(),EndStage.NAME+"/"+EndStage.MARKER).isFile())
            Bukkit.getScheduler().runTask(this,()->getLogger().info("End rehearsal restore: "+endStage.prepare()));
        if(new java.io.File(Bukkit.getWorldContainer(),NullRealm.NAME+"/absolute-rehearsal-v1").isFile())
            Bukkit.getScheduler().runTask(this,()->getLogger().info("Realm restore: "+realm.prepare()));
        tag=new NamespacedKey(this,"practice");
        previousSlot=new NamespacedKey(this,"previous_slot");
        getServer().getPluginManager().registerEvents(this,this);
        getServer().getScheduler().runTaskTimer(this,this::runFrame,1,1);
    }
    final TickProfile profile=new TickProfile();
    private Bench bench;
    private long taskTime;
    private int particles,displayCount,fighterCount;
    private boolean sampled;
    private Location entrance;
    private final ArrivalGate arrivals=new ArrivalGate();
    private int gateClock,firstPad;
    void closeEntrance(){entrance=null;firstPad=0;arrivals.clear();}
    Location freeArrival(){
        for(int i=0;i<ArrivalGate.CAP;i++){
            int index=(firstPad+i)%ArrivalGate.CAP;
            var pad=ArrivalGate.pad(index);
            Location at=endStage.centre().add(pad.x(),0,pad.z());
            if(at.isChunkLoaded() && NullRealm.clear(at) && at.getWorld().getNearbyPlayers(at,1.5).isEmpty()){
                firstPad=(index+1)%ArrivalGate.CAP;
                return at.setDirection(new Vector(-pad.x(),0,-pad.z()));
            }
        }
        return null;
    }
    void entranceTick(Lab session){
        if(entrance==null || !session.endTrial || !session.waiting || session.trial)return;
        if(!entrance.isChunkLoaded() || !session.ready() || session.scores.size()>=ArrivalGate.CAP){
            arrivals.clear();return;
        }
        if(++gateClock%3==0){
            ring(entrance,2,true);
            for(int i=0;i<21;i++){
                double a=i*Math.PI*2/7+gateClock*.055,r=.45+.55*(i/7);
                dot(entrance.clone().add(r*Math.cos(a),.12+.1*Math.sin(gateClock*.15+i),r*Math.sin(a)),false);
            }
        }
        Set<UUID> present=new HashSet<>();
        for(Player p:entrance.getWorld().getNearbyPlayers(entrance,3)){
            if(lab!=session || entrance==null || session.scores.size()>=ArrivalGate.CAP)break;
            Location d=p.getLocation().subtract(entrance);
            if(!ArrivalGate.inside(d.getX(),d.getY(),d.getZ()) || p.isDead() || !p.isOnGround()
                || p.getGameMode()==GameMode.SPECTATOR || realm.pending(p) || p.isInsideVehicle()
                || !p.getPassengers().isEmpty())continue;
            UUID id=p.getUniqueId();
            present.add(id);
            int held=arrivals.step(id,gateClock,p.isSneaking());
            if(held==0){
                if(gateClock%10==0)p.sendActionBar(Component.text("Sneak for 1s to join the End rehearsal • simulated hits"));
                continue;
            }
            if(held<ArrivalGate.HOLD){
                if(held%4==1)p.sendActionBar(Component.text("Entering the End • "+held*5+"% • release to cancel"));
                continue;
            }
            if(held==ArrivalGate.HOLD && arrivals.queued()>1)
                p.sendActionBar(Component.text("Gate queue • "+arrivals.queued()+" • keep sneaking"));
        }
        arrivals.retain(present);
        session.gatePeak=Math.max(session.gatePeak,arrivals.queued());
        // Poll only after every nearby player has had a chance to cancel.
        UUID next=arrivals.next();
        if(next==null)return;
        Player p=Bukkit.getPlayer(next);
        if(p==null || !p.isOnline())return;
        long start=System.nanoTime();
        Location at=endStage.ready()?freeArrival():null;
        long selected=System.nanoTime();
        session.padPeak=Math.max(session.padPeak,selected-start);
        if(at==null || !realm.enterAt(p,at)){
            p.sendMessage("Entry blocked. Check the floor and release sneak before retrying.");return;
        }
        long moved=System.nanoTime();
        session.movePeak=Math.max(session.movePeak,moved-selected);
        if(lab==session && session.waiting && session.near(p))session.join(p,false);
        if(lab!=session || !session.scores.containsKey(p)){
            if(!realm.exit(p))p.sendMessage("Use /absolute end exit to return.");
            return;
        }
        p.sendActionBar(Component.text("The End • /absolute leave to return"));
        p.playSound(at,Sound.BLOCK_PORTAL_TRAVEL,.25f,1.35f);
        session.joinPeak=Math.max(session.joinPeak,System.nanoTime()-moved);
        session.gateEntries++;
        session.gateWait=Math.max(session.gateWait,arrivals.waitTicks(next,gateClock));
    }
    void runFrame(){
        sampled=false;
        if(lab==null && bench==null)return;
        particles=displayCount=fighterCount=0;
        long start=System.nanoTime();
        try{
            if(bench!=null)bench.frame();
            else{
                Lab current=lab;
                current.courtTime=0;
                entranceTick(current);
                current.entranceTime=System.nanoTime()-start;
                if(lab!=current)return;
                current.update();
                fighterCount=current.scores.size();
                for(Display d:current.props)if(d.isValid())displayCount++;
                displayCount+=current.court.size()+current.stones.size()+current.rubble.size();
            }
            sampled=true;
        }catch(RuntimeException e){
            getLogger().log(java.util.logging.Level.SEVERE,"Practice interrupted",e);
            reset();
        }finally{
            taskTime=System.nanoTime()-start;
            if(lab!=null && lab.m.tick()>=113 && lab.m.tick()<=199)
                lab.recordLift(lab.m.tick(),taskTime);
            if(lab!=null && lab.waiting)lab.recordWaiting(taskTime);
            if(lab!=null && lab.ending.age()==1)lab.firstFrame=taskTime;
            if(lab!=null && lab.m.finale.active() && taskTime>=50_000_000L)
                getLogger().warning("Slow finale update at elapsed tick "+lab.m.finale.elapsed(lab.m.tick())+" ("+taskTime/1e6+" ms)");
            if(lab!=null && !lab.waiting && taskTime>=50_000_000L && lab.m.tick()<=400)
                getLogger().warning("Slow awakening update at tick "+lab.m.tick()+" ("+taskTime/1e6+" ms)");
        }
    }
    @EventHandler(priority=EventPriority.MONITOR)
    public void tickEnd(com.destroystokyo.paper.event.server.ServerTickEndEvent event){
        if(!sampled)return;
        sampled=false;
        if(bench!=null&&bench.frame<=40)return;
        profile.sample(Math.round(event.getTickDuration()*1e6),taskTime,particles,displayCount,fighterCount,System.nanoTime());
        if(bench!=null&&bench.frame==240)bench.finishStage();
    }
    final class Bench {
        final String[] stages={"idle","orbit","overlap"};
        int frame,stage;
        final List<BlockDisplay> pieces=new ArrayList<>();
        final Location anchor=realm.at(0,0);
        final List<Chunk> tickets=new ArrayList<>();
        void begin(){
            for(int x=-1;x<=0;x++)for(int z=-1;z<=0;z++){
                Chunk c=anchor.getWorld().getChunkAt(x,z);
                if(c.addPluginChunkTicket(Absolute.this))tickets.add(c);
            }
            profile.clear();
        }
        void frame(){
            if(!anchor.getWorld().getPlayers().isEmpty()){reset();return;}
            frame++;
            int n=stage==0?0:stage==1?7:31;
            while(pieces.size()<n){
                pieces.add(anchor.getWorld().spawn(anchor,BlockDisplay.class,d->{
                    d.setPersistent(false);d.setBlock(Material.AMETHYST_BLOCK.createBlockData());d.setTeleportDuration(2);
                }));
            }
            displayCount=pieces.size();
            if(stage==0||frame%2!=0)return;
            for(int i=0;i<n;i++){
                double a=frame*.04+i*2*Math.PI/n;
                double radius=i<7?2:6;
                pieces.get(i).teleport(anchor.clone().add(radius*Math.cos(a),2+Math.sin(a*2),radius*Math.sin(a)));
            }
            ring(anchor,3,true);
            if(stage==2)for(int i=0;i<6;i++)ring(anchor,4+i,false);
        }
        void finishStage(){
            getLogger().info("Profile "+stages[stage]+" • "+profile.report());
            if(++stage==stages.length){close();bench=null;}
            else{frame=0;profile.clear();}
        }
        void close(){
            for(BlockDisplay piece:pieces)piece.remove();
            for(Chunk c:tickets)c.removePluginChunkTicket(Absolute.this);
            getLogger().info("Profile cleanup • valid displays "+pieces.stream().filter(Entity::isValid).count());
        }
    }
    public void onDisable(){reset();legacy=null;Bukkit.getOnlinePlayers().forEach(this::reconcile);if(realm!=null)realm.shutdown();}
    private void reset(){
        closeEntrance();
        monument.clear();
        if(bench!=null){bench.close();bench=null;}
        Lab old=lab;
        lab=null;
        if(old!=null) old.close();
    }
    private boolean marked(ItemStack item){
        return item!=null && item.getType()==Material.IRON_SWORD &&
            item.getPersistentDataContainer().has(tag,PersistentDataType.STRING);
    }
    private void strip(Player p){
        for(int i=0;i<p.getInventory().getSize();i++)
            if(marked(p.getInventory().getItem(i))) p.getInventory().setItem(i,null);
    }
    private boolean authorized(Player p){
        return p.hasPermission("absolute.lab") && p.getName().equalsIgnoreCase(getConfig().getString("authorized-name","LeSqid"));
    }
    private boolean warming;
    private void warmRealm(CommandSender sender){
        if(warming){sender.sendMessage("Null Realm landing checks already in progress.");return;}
        warming=true;
        sender.sendMessage("End stage open. Preparing Null Realm landing points.");
        new org.bukkit.scheduler.BukkitRunnable(){
            java.util.concurrent.CompletableFuture<Void> pending;
            long start,opened;
            int ticks;
            public void run(){
                try{
                    if(pending==null){
                        start=System.nanoTime();
                        if(!realm.open()){finish(false);return;}
                        opened=System.nanoTime();
                        pending=realm.loadChecks();
                    }
                    if(++ticks>600 || pending.isCompletedExceptionally()){finish(false);return;}
                    if(!pending.isDone())return;
                    long loaded=System.nanoTime();
                    boolean resident=realm.checksLoaded();
                    // Earlier chunks may unload before the final request completes. Verify the actual blocks.
                    boolean valid=realm.verify();
                    getLogger().info(String.format(Locale.ROOT,
                        "End preparation • open %.3f ms, chunk wait %.3f ms, verify %.3f ms, resident %s, valid %s",
                        (opened-start)/1e6,(loaded-opened)/1e6,(System.nanoTime()-loaded)/1e6,resident,valid));
                    finish(valid);
                }catch(RuntimeException ex){
                    getLogger().log(java.util.logging.Level.WARNING,"End preparation failed",ex);
                    finish(false);
                }
            }
            void finish(boolean ok){
                cancel();
                warming=false;
                String message=ok?"End rehearsal ready. Six landing points verified. Use /absolute end enter.":
                    "Null Realm unavailable. Check ownership and landing points, then retry /absolute end create.";
                if(!ok)getLogger().warning(message);
                if(!(sender instanceof Player p) || p.isOnline())sender.sendMessage(message);
            }
        }.runTaskTimer(this,1,1);
    }
    public boolean onCommand(CommandSender s,Command c,String l,String[] args){
        String action=String.join(" ",args).toLowerCase(Locale.ROOT);
        if(warming && Set.of("realm enter","realm create","rehearsal end","rehearsal legacy",
            "rehearsal journey","profile bench").contains(action)){
            s.sendMessage("Null Realm landing checks in progress. Wait for the ready message.");
            return true;
        }
        if(action.equals("history") || action.equals("achievements") || action.equals("monument")){
            if(legacy==null || legacy.history().isEmpty()){s.sendMessage("No trial history recorded.");return true;}
            if(s instanceof Player viewer && !viewer.getWorld().getName().equals(WORLD)){
                s.sendMessage("View the archive in absolute_lab.");return true;
            }
            Chronicle entry=legacy.history().getLast();
            if(action.equals("history")){
                for(var result:legacy.history().reversed()){
                    s.sendMessage(result.summary());
                    s.sendMessage(result.stats());
                    s.sendMessage("Fighters • "+result.names(false)+" | Remaining • "+result.names(true));
                }
            } else if(!(s instanceof Player viewer))s.sendMessage("Use this in the lab as a player.");
            else if(action.equals("achievements")){
                var titles=entry.honours(viewer.getUniqueId(),legacy.fallen(viewer.getUniqueId()));
                viewer.sendMessage(titles.isEmpty()?"No trial achievements yet.":"Trial achievements • "+String.join(" • ",titles));
            } else if(!viewer.hasPermission("absolute.lab"))viewer.sendMessage("Missing absolute.lab.");
            else if(lab!=null || bench!=null || entry.result()!=Legacy.State.COMPLETE)
                viewer.sendMessage("The monument requires an idle lab and a completed trial.");
            else {
                monument.show(this,viewer,entry);
                viewer.sendMessage("Sanctuary monument • step back to read it. Fades after 60 seconds.");
            }
            return true;
        }
        if(action.equals("profile")||action.equals("profile clear")||action.equals("profile bench")){
            if(!s.hasPermission("absolute.lab")){s.sendMessage("Missing absolute.lab.");return true;}
            if(action.equals("profile")){s.sendMessage(profile.report()+(lab==null?"":" | impact packets since clear "+lab.impactPackets));return true;}
            if(bench!=null){s.sendMessage("Benchmark already active.");return true;}
            if(action.equals("profile clear")){profile.clear();if(lab!=null)lab.impactPackets=0;s.sendMessage("Profile cleared.");return true;}
            if(lab!=null||!realm.prepare()||!realm.at(0,0).getWorld().getPlayers().isEmpty()){
                s.sendMessage("Requires an idle rehearsal and empty, verified Null Realm.");return true;
            }
            bench=new Bench();
            try{bench.begin();}catch(RuntimeException ex){reset();throw ex;}
            s.sendMessage("Benchmark started. Three 12-second stages. Results in server log.");return true;
        }
        if(action.equals("claim")){
            if(s instanceof Player player)claim(player);
            else s.sendMessage("Claim in person in absolute_lab.");
            return true;
        }
        if(action.equals("legacy status") || action.equals("legacy recover")){
            if(!s.hasPermission("absolute.lab"))s.sendMessage("Missing absolute.lab.");
            else if(legacy==null)s.sendMessage("End trial disabled or unavailable.");
            else if(action.equals("legacy status"))s.sendMessage(legacy.status());
            else if(lab!=null || !legacy.recoverable())s.sendMessage("Recovery requires an idle trial with an interruption or party wipe.");
            else try {
                legacy.recover();
                getLogger().info(s.getName()+" recovered "+legacy.status());
                s.sendMessage(legacy.status());
            } catch(Exception ex){trialError(ex);s.sendMessage("Recovery failed. Check console.");}
            return true;
        }
        if(action.equals("status")){
            if(bench!=null){s.sendMessage("Benchmark • "+bench.stages[bench.stage]);return true;}
            s.sendMessage(lab==null?"Practice idle. Production disabled.":lab.summary());return true;
        }
        if(action.equals("rehearsal reset") || action.equals("rehearsal stop")){
            if(s.hasPermission("absolute.lab")){reset();s.sendMessage("Practice stopped.");}
            else s.sendMessage("Missing absolute.lab.");
            return true;
        }
        if(action.equals("end create")){
            if(!s.hasPermission("absolute.lab"))s.sendMessage("Missing absolute.lab.");
            else if(lab!=null || bench!=null)s.sendMessage("Finish the current practice before preparing the End.");
            else if(!endStage.prepare())s.sendMessage("End stage unavailable. Check ownership and dragon state.");
            else warmRealm(s);
            return true;
        }
        if(action.equals("realm create")){
            if(!s.hasPermission("absolute.lab"))s.sendMessage("Missing absolute.lab.");
            else s.sendMessage(realm.prepare()?"Realm ready. Six landing points verified.":"Realm unavailable. Check lab and world ownership.");
            return true;
        }
        if(action.equals("rehearsal finale")){
            if(!s.hasPermission("absolute.lab"))s.sendMessage("Missing absolute.lab.");
            else if(lab==null||lab.m.phase()!=Phase.ENERGY)s.sendMessage("Start combat first.");
            else if(lab.paused())s.sendMessage("Wait for the realm transfer.");
            else s.sendMessage(lab.m.finale.begin(lab.m.tick())?"Finale started.":"Finale already active.");
            return true;
        }
        if(!(s instanceof Player p))return false;
        if(action.equals("end gate")){
            if(!p.hasPermission("absolute.lab"))p.sendMessage("Missing absolute.lab.");
            else if(!p.getWorld().getName().equals(WORLD) || lab!=null || bench!=null || !endStage.ready())
                p.sendMessage("Create the End stage first and place the gate in an idle absolute_lab.");
            else{
                Location at=p.getLocation().toCenterLocation().subtract(0,.5,0);
                if(!NullRealm.clear(at))p.sendMessage("Stand on solid lab ground with two clear blocks above.");
                else{
                    entrance=at;arrivals.clear();
                    p.sendMessage("Gate placed. Start /absolute rehearsal end at the altar. Fighters sneak in the ring for one second.");
                }
            }
            return true;
        }
        if(action.equals("leave")){depart(p);return true;}
        if((action.equals("realm exit")||action.equals("end exit")) && (rehearsalWorld(p.getWorld()) ||
                (realm.pending(p) && p.getWorld().getName().equals(WORLD)))){
            moving.add(p);
            boolean ok;
            try{ok=realm.exit(p);}finally{moving.remove(p);}
            if(ok || !rehearsalWorld(p.getWorld()))depart(p);
            if(!ok)p.sendMessage("Return blocked. Check the landing and retry /absolute realm exit.");
            return true;
        }
        if(realm.pending(p) && (action.startsWith("join") || action.equals("end enter") || action.equals("realm enter") || action.startsWith("rehearsal "))){
            p.sendMessage("Finish your pending return with /absolute realm exit first.");return true;
        }
        if(action.equals("end enter") && p.getWorld().getName().equals(WORLD)){
            if(lab!=null && (lab.boss==p || lab.scores.containsKey(p)))p.sendMessage("Leave your current rehearsal first.");
            else if(!endStage.ready() || !realm.enterAt(p,endStage.centre()))p.sendMessage("Prepare the End stage and stand on solid lab ground.");
            else p.sendMessage("End rehearsal. Use /absolute end exit to return. Normal join scores simulated hits.");
            return true;
        }
        if(action.equals("realm enter") && p.getWorld().getName().equals(WORLD)){
            if(!realm.enter(p))p.sendMessage("Prepare the realm first and stand on level grass or stone.");
            return true;
        }
        if(!rehearsalWorld(p.getWorld()) && !p.getWorld().getName().equals(WORLD)){p.sendMessage("Use a separate test world named "+WORLD);return true;}
        boolean trial=action.equals("rehearsal legacy");
        boolean end=trial||action.equals("rehearsal end");
        boolean journey=action.equals("rehearsal journey")||end;
        if(action.equals("rehearsal start")||action.equals("rehearsal phases")||journey){
            if(!authorized(p)){p.sendMessage("Requires the configured vessel and absolute.lab.");return true;}
            if(lab!=null||bench!=null){p.sendMessage("Reset the existing rehearsal first.");return true;}
            if(trial && (legacy==null || !legacy.eligible(p.getUniqueId()))){
                p.sendMessage(legacy==null?"End trial disabled or unavailable.":
                    legacy.fallen(p.getUniqueId())?"You have already paid the price.":legacy.status());
                return true;
            }
            for(int i=0;i<9;i++)if(p.getInventory().getItem(i)!=null){
                p.sendMessage("Empty all nine hotbar slots.");return true;
            }
            if(realm.owns(p.getWorld()) && p.getLocation().distanceSquared(realm.at(0,0))>4){
                p.sendMessage("Stand within two blocks of the central pad.");return true;
            }
            if(end!=endStage.owns(p.getWorld()) || (end && (!endStage.ready() || realm.labReturn(p)==null
                || p.getLocation().distanceSquared(endStage.centre())>4))){
                p.sendMessage("Use /absolute end enter, stand on the central pad and use /absolute rehearsal end.");return true;
            }
            long checkStart=System.nanoTime();
            if(journey&&((!end&&!p.getWorld().getName().equals(WORLD))||!realm.prepare())){
                p.sendMessage("Start journey on solid ground in absolute_lab with a valid realm.");return true;
            }
            profile.clear();
            monument.clear();
            lab=new Lab(p,journey||action.equals("rehearsal phases"),journey);
            lab.trial=trial;
            if(trial)p.sendMessage("One-use End trial • enrol fighters before ABSOLUTE locks the roster.");
            long checked=System.nanoTime();
            lab.start();
            if(journey)getLogger().info(String.format(Locale.ROOT,
                "Journey setup • checks and session %.3f ms, equip %.3f ms",
                (checked-checkStart)/1e6,(System.nanoTime()-checked)/1e6));
            return true;
        }
        if(action.equals("join") || action.equals("join damage")){
            boolean damage=action.equals("join damage");
            if(damage && (lab==null || !lab.endTrial || p.getGameMode()!=GameMode.SURVIVAL)){
                p.sendMessage("Real ability hits require survival in an End rehearsal.");return true;
            }
            if(lab!=null&&lab.journey&&(lab.paused()||lab.crossedRealm||lab.scores.size()>=48)){
                p.sendMessage("Journey registration closed.");return true;
            }
            if(lab==null || !lab.near(p) || p==lab.boss || lab.m.phase()==Phase.CLEARED)
                p.sendMessage("Stand within 40 blocks of an active practice altar as a fighter.");
            else lab.join(p,damage);
            return true;
        }
        return false;
    }
    @EventHandler(ignoreCancelled=true,priority=EventPriority.HIGH)
    public void chat(AsyncChatEvent e){
        Lab current=lab;
        if(current==null || e.getPlayer()!=current.boss ||
           !PlainTextComponentSerializer.plainText().serialize(e.message()).trim().equalsIgnoreCase("ABSOLUTE"))return;
        if(!current.waiting)return;
        e.setCancelled(true);
        getServer().getScheduler().runTask(this,()->{
            if(lab!=current || !current.waiting)return;
            if(current.ready()){
                if(current.trial)try {
                    legacy.reserve(current.boss.getUniqueId());
                    current.trialParty=new TrialParty(current.scores.keySet().stream().map(Player::getUniqueId).toList());
                    current.scores.keySet().forEach(member->current.rosterNames.put(member.getUniqueId(),member.getName()));
                    current.say("Trial roster locked • "+current.trialParty.summary());
                    getLogger().info(legacy.status());
                } catch(Exception ex){trialError(ex);current.say("Reservation failed. Check console.");reset();return;}
                if(!current.m.awaken()){reset();return;}
                closeEntrance();
                current.logWaiting();
                current.endGathering();
                current.waiting=false;
                if(current.endTrial)for(Player member:current.audience())member.showBossBar(current.bar);
                current.say("Seven seals answer Axiom.");
            } else if(lab==current)current.boss.sendMessage("Hold your practice Axiom at the altar.");
        });
    }
    @EventHandler public void click(PlayerInteractEvent e){
        if(lab==null || e.getPlayer()!=lab.boss || e.getHand()!=EquipmentSlot.HAND ||
           !lab.ready() || e.getAction()==org.bukkit.event.block.Action.PHYSICAL)return;
        e.setCancelled(true);
        lab.cast(e.getAction().isRightClick());
    }
    @EventHandler(priority=EventPriority.HIGH,ignoreCancelled=true)
    public void attackInput(io.papermc.paper.event.player.PrePlayerAttackEntityEvent e){
        if(lab==null || e.getPlayer()!=lab.boss || !lab.ready())return;
        e.setCancelled(true);
        if(e.willAttack() && e.getAttacked() instanceof Player target && lab.scores.containsKey(target))
            lab.cast(false);
    }
    @EventHandler(priority=EventPriority.HIGH,ignoreCancelled=true)
    public void interactInput(PlayerInteractEntityEvent e){
        if(lab==null || e.getPlayer()!=lab.boss || e.getHand()!=EquipmentSlot.HAND ||
                !lab.ready() || !(e.getRightClicked() instanceof Player target) || !lab.scores.containsKey(target))return;
        e.setCancelled(true);
        lab.cast(true);
    }
    @EventHandler public void inventory(InventoryClickEvent e){
        if(lab!=null && e.getWhoClicked()==lab.boss)e.setCancelled(true);
    }
    @EventHandler public void drag(InventoryDragEvent e){
        if(lab!=null && e.getWhoClicked()==lab.boss)e.setCancelled(true);
    }
    @EventHandler public void drop(PlayerDropItemEvent e){
        if(marked(e.getItemDrop().getItemStack()))e.setCancelled(true);
    }
    @EventHandler public void pickup(EntityPickupItemEvent e){
        if(lab!=null && e.getEntity()==lab.boss)e.setCancelled(true);
    }
    @EventHandler public void swap(PlayerSwapHandItemsEvent e){
        if(marked(e.getMainHandItem())||marked(e.getOffHandItem())){
            e.setCancelled(true);
            if(lab!=null && lab.boss==e.getPlayer() && lab.ready() && lab.m.phase()==Phase.ENERGY){
                if(!lab.paused()&&!lab.m.finale.intro(lab.m.tick())&&!lab.m.finale.locked(lab.m.tick()))lab.prime();
            }
        }
    }
    @EventHandler public void login(PlayerJoinEvent e){
        Player p=e.getPlayer();
        reconcile(p);
        strip(p);
        var data=p.getPersistentDataContainer();
        if(data.has(previousSlot,PersistentDataType.INTEGER)){
            int slot=data.get(previousSlot,PersistentDataType.INTEGER);
            data.remove(previousSlot);
            if(Journey.validSlot(slot)){
                p.getInventory().setHeldItemSlot(slot);
                p.sendMessage("Interrupted rehearsal cleared. Original hotbar slot restored.");
            }
        }
        if(p.getWorld().getName().equals(WORLD))realm.arrivedInLab(p);
        if(rehearsalWorld(p.getWorld()))Bukkit.getScheduler().runTask(this,()->{
            if(p.isOnline() && rehearsalWorld(p.getWorld())&&!realm.exit(p))p.sendMessage("Return blocked. Use /absolute realm exit when spawn is clear.");
        });
    }
    @EventHandler public void rescue(PlayerMoveEvent e){
        if(rehearsalWorld(e.getPlayer().getWorld()) && !(e instanceof PlayerTeleportEvent) && e.getTo().getY()<77){
            e.getPlayer().setFallDistance(0);
            e.setTo(endStage.owns(e.getPlayer().getWorld())?endStage.centre():realm.at(0,0));
        }
    }
    @EventHandler public void quit(PlayerQuitEvent e){depart(e.getPlayer());}
    @EventHandler public void world(PlayerChangedWorldEvent e){reconcile(e.getPlayer());if(!moving.contains(e.getPlayer()))depart(e.getPlayer());}
    @EventHandler public void respawn(PlayerRespawnEvent e){
        Player p=e.getPlayer();
        Bukkit.getScheduler().runTask(this,()->{
            if(p.isOnline())reconcile(p);
            if(p.isOnline()&&!p.isDead() && (rehearsalWorld(p.getWorld()) ||
                (p.getWorld().getName().equals(WORLD) && realm.labReturn(p)!=null)) && !realm.exit(p))p.sendMessage("Use /absolute realm exit after the lab spawn is clear.");
        });
    }
    @EventHandler(ignoreCancelled=true) public void death(PlayerDeathEvent e){
        e.getDrops().removeIf(this::marked);
    }
    @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)
    public void confirmedDeath(PlayerDeathEvent e){
        Player p=e.getEntity();
        if(lab!=null && lab.scores.containsKey(p))lab.leave(p,true);
        else depart(p);
    }
    @EventHandler(ignoreCancelled=true)
    public void freeze(PlayerMoveEvent event){
        if(lab==null || event instanceof PlayerTeleportEvent || (!lab.frozen.contains(event.getPlayer())&&!lab.inTransit(event.getPlayer())))return;
        if(event.hasChangedPosition())event.setTo(event.getFrom().setDirection(event.getTo().getDirection()));
    }
    private void depart(Player p){
        if(lab==null)return;
        if(p==lab.boss)reset();else lab.leave(p);
    }
    @EventHandler(priority=EventPriority.HIGH,ignoreCancelled=true)
    public void combat(EntityDamageByEntityEvent e){
        if(lab==null)return;
        boolean arrow=e.getDamager() instanceof AbstractArrow;
        Object attacker=arrow?((AbstractArrow)e.getDamager()).getShooter():e.getDamager();
        if(!(attacker instanceof Player p))return;
        if(p==lab.boss && marked(p.getInventory().getItemInMainHand())){
            e.setCancelled(true);
            // The pre-attack handler owns input. Damage callbacks only protect the target.
            return;
        }
        if(e.getEntity()!=lab.boss || !lab.scores.containsKey(p))return;
        e.setCancelled(true);
        if(lab.paused()||lab.m.finale.intro(lab.m.tick())||lab.m.phase()!=Phase.ENERGY || !lab.near(p) || (!arrow && lab.frozen.contains(p)))return;
        if(arrow){
            Vector incoming=e.getDamager().getVelocity().multiply(-1).setY(0);
            e.getDamager().remove();
            if(lab.wallBlocks(p))return;
            if(lab.m.barrier() && front(flat(lab.boss.getLocation()).dot(incoming),incoming.length()))return;
        }
        if(lab.nextHit.getOrDefault(p,0)>lab.m.tick())return;
        lab.nextHit.put(p,lab.m.tick()+10);
        if(arrow && lab.m.guarding())lab.score(p,4,CastEffect.ENERGY);
        if(!lab.absorb()){
            int before=lab.m.hp();
            lab.m.hit(arrow);
            if(lab.trialParty!=null)lab.trialParty.credit(p.getUniqueId(),before-lab.m.hp());
        }
    }

    private final class Lab {
        final Player boss;
        Location altar;
        final String id=UUID.randomUUID().toString();
        final Mechanics m;
        final Map<Player,Integer> scores=new HashMap<>(),nextHit=new HashMap<>();
        final List<Display> props=new ArrayList<>();
        final List<Attack> attacks=new ArrayList<>();
        final BossBar bar=BossBar.bossBar(Component.text("Axiom"),1,BossBar.Color.PURPLE,BossBar.Overlay.PROGRESS);
        volatile boolean waiting=true;
        int school(){return boss.getInventory().getHeldItemSlot();}
        String schoolName(){return labels[school()];}
        final List<Field> fields=new ArrayList<>();
        final Location[] sites=new Location[7];
        final BlockDisplay[] nodes=new BlockDisplay[7];
        final Pillars.State[] shown=new Pillars.State[7];
        final Map<Arrow,Location> shots=new HashMap<>();
        int shownProgress=-1;
        Location target(int i){
            int step=m.pillars.active()==i?m.pillars.progress():0;
            Location point=sites[i].clone();
            if(i==3||i==5){
                Vector axis=flat(altar).rotateAroundY(i*Math.PI*2/7+Math.PI/2);
                point.add(axis.multiply((i==3?step*2-1:step-1)*2));
            }
            return point;
        }
        final List<EndCourt.Piece> plan=EndCourt.design();
        final List<BlockDisplay> court=new ArrayList<>();
        final Material[] accents={Material.OCHRE_FROGLIGHT,Material.PURPUR_BLOCK,Material.WAXED_COPPER_BLOCK,
            Material.SEA_LANTERN,Material.GOLD_BLOCK,Material.AMETHYST_BLOCK,Material.PEARLESCENT_FROGLIGHT};
        void clearCourt(){
            court.forEach(Display::remove);
            court.clear();
        }
        void buildCourt(){
            if(!endTrial || crossedRealm)return;
            long batchStart=System.nanoTime();
            int end=Math.min(plan.size(),court.size()+2);
            while(court.size()<end){
                var piece=plan.get(court.size());
                int i=piece.school();
                Vector axis=flat(altar).rotateAroundY(i*Math.PI*2/7);
                Vector side=new Vector(axis.getZ(),0,-axis.getX());
                double heading=Math.atan2(axis.getX(),axis.getZ());
                Location pos=altar.clone().add(axis.multiply(piece.radius())).add(side.multiply(piece.side()))
                    .add(0,piece.height(),0);
                pos.setYaw(0);pos.setPitch(0);
                Material tile=switch(piece.finish()){
                    case GILT -> Material.GOLD_BLOCK;
                    case STONE -> Material.DEEPSLATE_TILES;
                    case INLAY -> Material.POLISHED_BLACKSTONE;
                    case PILLAR -> Material.OBSIDIAN;
                    case CROWN -> accents[i];
                };
                court.add(pos.getWorld().spawn(pos,BlockDisplay.class,d->{
                    d.setPersistent(false);d.setBlock(tileData(tile));
                    d.setDisplayWidth(5);d.setDisplayHeight(5);
                    if(piece.finish()==EndCourt.Finish.CROWN)d.setBrightness(new Display.Brightness(14,0));
                    d.setTransformationMatrix(new org.joml.Matrix4f()
                        .rotateY((float)(heading+piece.yaw())).rotateZ((float)piece.roll())
                        .scale((float)piece.width(),(float)piece.tall(),(float)piece.depth()).translate(-.5f,-.5f,-.5f));
                }));
                if(System.nanoTime()-batchStart>=2_000_000L)break;
            }
        }
        void lightCourt(int school,Pillars.State state){
            for(int k=0;k<court.size();k++){
                var piece=plan.get(k);
                if(piece.school()!=school)continue;
                if(piece.finish()!=EndCourt.Finish.CROWN && piece.finish()!=EndCourt.Finish.INLAY)continue;
                Material tile=switch(state){
                    case DISABLED -> Material.CRACKED_DEEPSLATE_BRICKS;
                    case VULNERABLE -> Material.SEA_LANTERN;
                    case CHARGING -> Material.GOLD_BLOCK;
                    case INTERRUPTED -> Material.AMETHYST_BLOCK;
                    case IDLE -> piece.finish()==EndCourt.Finish.CROWN?accents[school]:Material.POLISHED_BLACKSTONE;
                };
                BlockDisplay part=court.get(k);
                part.setBlock(tileData(tile));
                part.setBrightness(new Display.Brightness(state==Pillars.State.DISABLED?5:state==Pillars.State.IDLE?11:15,0));
            }
        }
        final Gathering gathering=new Gathering(getConfig().getInt("gathering-delay-seconds",4));
        boolean resonating;
        void hush(Player p){
            if(!resonating || !p.isOnline())return;
            p.stopSound(Sound.BLOCK_AMETHYST_BLOCK_RESONATE,SoundCategory.PLAYERS);
            p.stopSound(Sound.BLOCK_BEACON_DEACTIVATE,SoundCategory.PLAYERS);
        }
        void endGathering(){
            if(!resonating)return;
            for(Player p:audience())hush(p);
            for(int i=0;i<7;i++)lightCourt(i,Pillars.State.IDLE);
            resonating=false;
        }
        void gatheringTick(){
            if(court.size()!=plan.size())return;
            if(scores.isEmpty()){endGathering();gathering.advance(false);return;}
            int t=gathering.advance(true);
            if(t<0)return;
            if(t==Gathering.END){
                endGathering();
                boss.sendActionBar(Component.text("The altar is quiet. Speak when ready."));
                return;
            }
            resonating=true;
            int pulse=Gathering.pulse(t);
            if(pulse>=0)lightCourt(pulse,Pillars.State.CHARGING);
            if(t==Gathering.DRAW)for(int i=0;i<7;i++)lightCourt(i,Pillars.State.VULNERABLE);
            if(pulse>=0 || t==Gathering.DRAW){
                boolean draw=t==Gathering.DRAW;
                float volume=(float)Math.clamp(getConfig().getDouble("cue-volume",.7),0d,1d);
                if(volume>0)for(Player p:audience()){
                    Location source=p.getLocation();
                    if(!draw){
                        Vector towards=altar.clone().add(flat(altar).rotateAroundY(pulse*Math.PI*2/7).multiply(7))
                            .toVector().subtract(source.toVector());
                        if(towards.lengthSquared()>4)source.add(towards.normalize().multiply(2));
                    }
                    p.playSound(source,draw?Sound.BLOCK_BEACON_DEACTIVATE:Sound.BLOCK_AMETHYST_BLOCK_RESONATE,
                        SoundCategory.PLAYERS,volume*(draw?.48f:.32f),draw?.7f:.83f);
                }
            }
            if(t%2!=0)return;
            for(int i=0;i<7 && i*Gathering.STEP<=t;i++){
                Vector axis=flat(altar).rotateAroundY(i*Math.PI*2/7);
                Vector side=new Vector(axis.getZ(),0,-axis.getX());
                for(int j=0;j<4 && t-j>=i*Gathering.STEP;j++){
                    if(t<Gathering.DRAW && t>=(i+1)*Gathering.STEP && j>0)break;
                    var point=Gathering.point(t-j,i);
                    Location at=altar.clone().add(axis.clone().multiply(point.radius()))
                        .add(side.clone().multiply(point.offset())).add(0,point.height(),0);
                    particles++;
                    at.getWorld().spawnParticle(Particle.DUST,at,1,0,0,0,0,j==0?flare:ink[i]);
                }
            }
        }
        void raisePillars(){
            for(int i=0;i<7;i++)raisePillar(i);
            say(m.pillars.instruction());
        }
        void raisePillar(int i){
                Location site=altar.clone().add(flat(altar).rotateAroundY(i*Math.PI*2/7).multiply(7));
                sites[i]=site.clone().add(0,i==1?4:1.6,0);
                BlockDisplay base=site.getWorld().spawn(site.clone().subtract(.5,0,.5),BlockDisplay.class,d->{
                    d.setBlock(risingStone);d.setPersistent(false);
                });
                props.add(base);
                nodes[i]=site.getWorld().spawn(target(i).subtract(.5,.5,.5),BlockDisplay.class,d->{
                    d.setBlock(Material.OBSIDIAN.createBlockData());d.setPersistent(false);
                });
                props.add(nodes[i]);
        }
        boolean pillarLive(){
            return !paused()&&m.phase()==Phase.ENERGY&&!m.finale.active()&&m.pillars.active()<7&&nodes[0]!=null;
        }
        void pillarTick(int t){
            Pillars puzzle=m.pillars;
            if(puzzle.advance(t))say("Window expired • "+puzzle.instruction());
            int active=puzzle.active();
            for(int i=0;i<7;i++){
                Pillars.State state=puzzle.state(i,t);
                if(shown[i]!=state || (i==active&&shownProgress!=puzzle.progress())){
                    shown[i]=state;
                    lightCourt(i,state);
                    if(i==active)shownProgress=puzzle.progress();
                    nodes[i].teleport(target(i).subtract(.5,.5,.5));
                    nodes[i].setGlowing(state==Pillars.State.VULNERABLE);
                    Material block=switch(state){
                        case IDLE -> Material.OBSIDIAN;
                        case CHARGING -> Material.GOLD_BLOCK;
                        case VULNERABLE -> Material.AMETHYST_BLOCK;
                        case INTERRUPTED -> Material.SEA_LANTERN;
                        case DISABLED -> Material.CRACKED_DEEPSLATE_BRICKS;
                    };
                    nodes[i].setBlock(block.createBlockData());
                }
            }
            if(!pillarLive())return;
            Location point=target(active);
            boolean open=puzzle.state(active,t)==Pillars.State.VULNERABLE;
            if(t%4==0){
                ring(point.clone().subtract(0,.6,0),.95,open);
                Vector path=point.toVector().subtract(altar.toVector());
                for(int j=1;j<=12;j++)
                    dot(altar.clone().add(path.clone().multiply(j/12d)).add(0,.15,0),open);
            }
            if(t%20==0){
                String timer=puzzle.seconds(t)>0?" • "+puzzle.seconds(t)+"s":"";
                Component cue=Component.text(Pillars.NAMES[active]+" "+puzzle.progress()+"/"+puzzle.target()+" • "+puzzle.instruction()+timer);
                scores.keySet().forEach(p->p.sendActionBar(cue));
            }
            if(active==1)trackArrows(point);
        }
        void trackArrows(Location point){
            var box=org.bukkit.util.BoundingBox.of(point,.7,.7,.7);
            var it=shots.entrySet().iterator();
            while(it.hasNext()){
                var shot=it.next();
                Arrow a=shot.getKey();
                if(!a.isValid()||a.getWorld()!=altar.getWorld()||!(a.getShooter() instanceof Player p)
                    ||!scores.containsKey(p)||!near(p)||a.getTicksLived()>160){it.remove();continue;}
                Location from=shot.getValue(),to=a.getLocation();
                shot.setValue(to);
                Vector delta=to.toVector().subtract(from.toVector());
                double length=delta.length();
                if(length>0 && length<=12 && box.rayTrace(from.toVector(),delta.normalize(),length)!=null){
                    it.remove();a.remove();strikePillar(p,true);
                    if(m.pillars.active()!=1){shots.clear();return;}
                }else if(a.isInBlock())it.remove();
            }
        }
        void strikePillar(Player p,boolean arrow){
            if(!pillarLive())return;
            Pillars puzzle=m.pillars;
            int school=puzzle.active();
            if(!puzzle.hit(m.tick(),p.getUniqueId(),scores.size(),arrow,p.isSneaking())){
                p.sendMessage(puzzle.instruction()+" • wait for the white ring.");return;
            }
            sound(Sound.BLOCK_AMETHYST_BLOCK_BREAK);
            if(school==0)m.interrupt();
            if(puzzle.disabled(school)){
                say(Pillars.NAMES[school]+" disabled • future skill cooldowns +50%."+
                    (school==0?" Vessel hits now deal 25 simulated damage.":""));
                say(puzzle.instruction());
            }
        }
        boolean trial;
        TrialParty trialParty;
        final Map<UUID,String> rosterNames=new HashMap<>();
        final Set<UUID> zeroSurvivors=new HashSet<>();
        Chronicle result(Legacy.State outcome){
            return new Chronicle(legacy.attempt(),outcome,System.currentTimeMillis(),boss.getName(),m.tick(),
                m.pillars.active(),m.tick()<400?0:m.progression.highest()+1,crossedRealm,
                trialParty.snapshot(rosterNames,zeroSurvivors));
        }
        boolean finishDefeat(){
            if(trialParty==null || m.phase()==Phase.CLEARED)return false;
            var outcome=trialParty.outcome();
            if(outcome==TrialParty.Outcome.CONTINUE)return false;
            if(outcome==TrialParty.Outcome.WIPE){
                try {
                    legacy.wipe(result(Legacy.State.WIPE));
                    getLogger().info(legacy.status());
                    say("Party wiped • no curse applied. An operator can recover the trial.");
                } catch(Exception ex){trialError(ex);say("Wipe record failed. Check console.");}
            } else say("Trial interrupted • no fighters remain.");
            reset();
            return true;
        }
        final boolean journey,endTrial;
        final Map<Player,HitTotals> realHits=new HashMap<>();
        int seamTicks,arrivalIndex;
        List<Player> party;
        final List<Location> arrivals=new ArrayList<>();
        java.util.concurrent.CompletableFuture<Void> preload,savedReturns;
        long slowestMove,saveStarted,waitNanos;
        boolean staging(){return party!=null&&!crossedRealm;}
        boolean inTransit(Player p){return staging()&&party.contains(p);}
        boolean crossedRealm;
        final Set<Player> returning=new HashSet<>();
        boolean paused(){return journey&&!crossedRealm&&m.progression.highest()>=5&&!m.finale.active();}
        void returnHome(Player p){
            if(!returning.remove(p))return;
            if(!p.isOnline()||p.isDead()){realm.uncache(p);return;}
            if(!rehearsalWorld(p.getWorld())){if(!realm.pending(p))realm.forget(p);return;}
            moving.add(p);
            try{
                if(!realm.exit(p))p.sendMessage("Return blocked. Use /absolute realm exit when the lab spawn is safe.");
            }finally{moving.remove(p);}
        }
        void seamRim(Location middle,Vector side,double width,double height){
            for(int i=0;i<=20;i++){
                double x=width*Math.sin(Math.PI*i/20);
                for(int sign=-1;sign<=1;sign+=2)
                    dot(middle.clone().add(side.clone().multiply(sign*x)).add(0,height*i/20,0),i%4==0);
            }
        }
        void splitFloor(Location middle,Vector side,Vector forward){
            for(int i=0;i<7;i++){
                if(seamTicks==RealmScene.breakAt(i))lightCourt(i,Pillars.State.DISABLED);
                if(seamTicks%2!=0)continue;
                int tip=RealmScene.extent(seamTicks,i);
                for(int j=tip;j>0;j-=2){
                    var offset=RealmScene.crack(i,j);
                    Location point=middle.clone().add(side.clone().multiply(offset.side()))
                        .add(forward.clone().multiply(offset.forward())).add(0,.1,0);
                    if(!point.isChunkLoaded())continue;
                    particles++;
                    point.getWorld().spawnParticle(Particle.DUST,point,1,0,0,0,0,j==tip?flare:ink[i]);
                }
            }
        }
        void journeyTick(){
            if(seamTicks++==0){
                impacts.clear();
                release();endSpeed();clearStones();clearRubble();
                matter.form=Matter.Form.EMPTY;landing=entry=exit=null;linked=null;
                verdict=charge=null;rewind=null;memory=null;timeline=new Timeline<>();
                shots.clear();marks.clear();impact=0;seamStart=orbStart=null;
                clearMonument();refuge=null;structure=brokenRoute=null;structureAxis=brokenAxis=null;horizon=null;lastSeam.clear();
                trails.clear();fields.clear();attacks.clear();combo.cancel();
                // Refresh unless the earlier request is still loading. Pads are verified before use.
                if(preload==null || preload.isDone())preload=realm.preload();
                say("Phase VI • The seam opens. Stand on solid ground for transfer.");
                cue("seam",Sound.BLOCK_END_PORTAL_SPAWN);
            }
            double width=RealmScene.seam(seamTicks);
            Vector forward=flat(altar),side=new Vector(forward.getZ(),0,-forward.getX());
            Location middle=altar.clone().add(forward.clone().multiply(3));
            if(seamTicks%2==0)seamRim(middle,side,width,6);
            if(seamTicks<=RealmScene.OPEN)splitFloor(middle,side,forward);
            if(seamTicks<=RealmScene.OPEN && seamTicks%2==0){
                double pull=smooth(seamTicks/(double)RealmScene.OPEN);
                for(int i=0;i<14;i++){
                    double a=i*Math.PI/7+pull*2.4;
                    double r=(1-pull)*5+.25;
                    Location spark=middle.clone().add(side.clone().multiply(Math.cos(a)*r))
                        .add(0,3+Math.sin(a)*r*.62,0).add(forward.clone().multiply(-2*(1-pull)));
                    dot(spark,i%3==0);
                }
            }
            if(seamTicks<RealmScene.OPEN)return;
            if(seamTicks%20==0){
                String status=party==null?"Preparing the Null Realm":arrivalIndex==0?"Securing return points":
                    "Crossing • "+arrivalIndex+"/"+party.size();
                for(Player member:audience())member.sendActionBar(Component.text(status));
            }
            if(seamTicks>260||preload.isCompletedExceptionally()){abortJourney();return;}
            if(!preload.isDone())return;
            if(party==null){
                // Fighters cross first so the vessel stays at the lab altar until the last tick.
                party=new ArrayList<>(scores.keySet());party.add(boss);
                if(party.size()>49||!realm.verify()){abortJourney();return;}
                var pads=Journey.pads(party.size());
                Map<UUID,Journey.Return> positions=new LinkedHashMap<>();
                for(int i=0;i<party.size();i++){
                    Player p=party.get(i);
                    Location origin=p.getLocation().toCenterLocation().subtract(0,.5,0);
                    var pad=pads.get((i+1)%party.size());
                    Location dest=realm.at(pad.x(),pad.z());
                    if(!near(p)||p.isDead()||p.isInsideVehicle()||!p.getPassengers().isEmpty()
                        ||!NullRealm.clear(origin)||!NullRealm.clear(dest)){abortJourney();return;}
                    dest.setYaw(p.getLocation().getYaw());dest.setPitch(p.getLocation().getPitch());
                    arrivals.add(dest);
                    Journey.Return back=endTrial?realm.labReturn(p):new Journey.Return(origin.getWorld().getUID(),
                        origin.getBlockX(),origin.getBlockY(),origin.getBlockZ());
                    if(back==null){abortJourney();return;}
                    positions.put(p.getUniqueId(),back);
                }
                returning.addAll(party);
                saveStarted=System.nanoTime();
                savedReturns=realm.store(positions);
                return;
            }
            if(!savedReturns.isDone())return;
            if(savedReturns.isCompletedExceptionally()){
                getLogger().warning("Return save failed. No transfers started.");
                abortJourney();return;
            }
            if(party.size()!=scores.size()+1){abortJourney();return;}
            if(arrivalIndex==0)waitNanos=System.nanoTime()-saveStarted;
            for(int i=0;i<arrivalIndex;i++){
                Player arrived=party.get(i);
                if(!arrived.isOnline()||!realm.owns(arrived.getWorld())||arrived.isDead()){abortJourney();return;}
            }
            Player p=party.get(arrivalIndex);
            Location dest=arrivals.get(arrivalIndex);
            if(!near(p)||p.isDead()||p.isInsideVehicle()||!p.getPassengers().isEmpty()||
                p.getGameMode()==GameMode.SPECTATOR||!NullRealm.clear(dest)){abortJourney();return;}
            moving.add(p);
            long started=System.nanoTime();
            boolean ok;
            try{
                realm.checkpoint(p);
                ok=p.teleport(dest)&&realm.owns(p.getWorld())&&p.getLocation().distanceSquared(dest)<=.25;
                if(ok)p.setFallDistance(0);
            }finally{moving.remove(p);}
            if(lab!=this)return;
            if(!ok){
                getLogger().warning("Transfer rejected after "+arrivalIndex+" arrivals. Rolling back.");
                abortJourney();return;
            }
            slowestMove=Math.max(slowestMove,System.nanoTime()-started);
            arrivalIndex++;
        }
        void completeJourney(){
            getLogger().info(String.format(Locale.ROOT,"Journey • %d arrivals, save wait %.1f ms including tick interval, slowest teleport %.2f ms",
                party.size(),waitNanos/1e6,slowestMove/1e6));
            crossedRealm=true;
            clearCourt();
            for(Display d:props)d.remove();
            props.clear();Arrays.fill(ornaments,null);Arrays.fill(shown,null);shownProgress=-1;
            altar=realm.at(0,0);altar.setYaw(boss.getLocation().getYaw());
            party=null;arrivals.clear();announced=5;spawnShards();raisePillars();orbit(m.tick());
            say("Null Realm • Dimensions unlocked. Combat resumes.");
            arrivalTick=m.tick();
            cue("hollow",Sound.BLOCK_BEACON_ACTIVATE);
        }
        void abortJourney(){
            say("Transfer interrupted. Returning the party to the lab.");
            reset();
        }
        int causalityStart=-1;
        final List<BlockDisplay> sky=new ArrayList<>();
        void shiftEclipse(int tick){
            if(causalityStart<0)return;
            int age=tick-causalityStart,refusal=m.finale.elapsed(tick);
            if(refusal>15 || (refusal!=1 && refusal!=15 && age%4!=0))return;
            for(int i=0;i<sky.size();i++){
                BlockDisplay part=sky.get(i);
                if(i>=RealmScene.DISK){
                    Material material=refusal>=15?Material.OCHRE_FROGLIGHT:Material.MAGMA_BLOCK;
                    if(part.getBlock().getMaterial()!=material)part.setBlock(material.createBlockData());
                    continue;
                }
                var pose=RealmScene.fragment(age,refusal,i);
                var piece=RealmScene.PIECES.get(i);
                float side=(float)(piece.width()*pose.scale());
                part.setInterpolationDuration(refusal==15?1:4);
                part.setTransformationMatrix(new org.joml.Matrix4f().rotateX((float)RealmScene.TILT)
                    .translate((float)pose.x(),(float)pose.y(),0)
                    .rotateZ((float)(piece.roll()+pose.turn()))
                    .scale(side,side,(float)piece.depth()).translate(-.5f,-.5f,-.5f));
                part.setInterpolationDelay(0);
            }
        }
        int scenery,arrivalTick=-1;
        final List<BlockDisplay> ruins=new ArrayList<>();
        org.joml.Matrix4f scenePose(int index,int tick){
            var piece=RealmScene.PIECES.get(index);
            var matrix=new org.joml.Matrix4f();
            double angle=piece.roll();
            if(index<RealmScene.SKY)matrix.rotateX((float)RealmScene.TILT);
            else{
                var motion=RealmScene.motion(tick,index);
                matrix.translate(0,(float)motion.lift(),0);
                angle+=motion.twist();
            }
            return matrix.rotateY((float)piece.yaw()).rotateZ((float)angle)
                .scale((float)piece.width(),(float)piece.height(),(float)piece.depth()).translate(-.5f,-.5f,-.5f);
        }
        void driftArch(int tick){
            int arch=RealmScene.activeArch(tick);
            if(arch<0)return;
            int first=arch*RealmScene.ARCH;
            for(int i=first;i<Math.min(first+RealmScene.ARCH,ruins.size());i++){
                BlockDisplay part=ruins.get(i);
                if(!part.isValid())continue;
                part.setTransformationMatrix(scenePose(RealmScene.SKY+i,tick+RealmScene.PERIOD));
                part.setInterpolationDelay(0);
            }
        }
        void addScenery(RealmScene.Piece piece){
            Material tile=switch(piece.surface()){
                case VOID -> Material.BLACK_CONCRETE;
                case CORONA -> Material.OCHRE_FROGLIGHT;
                case BRICK -> Material.POLISHED_BLACKSTONE_BRICKS;
                case GILT -> Material.CHISELED_DEEPSLATE;
                case LAMP -> Material.SEA_LANTERN;
                case SHARD -> Material.CRYING_OBSIDIAN;
            };
            Location at=realm.at(0,0).add(piece.x(),piece.y(),piece.z());
            BlockDisplay display=at.getWorld().spawn(at,BlockDisplay.class,d->{
                d.setPersistent(false);
                d.setBlock(tileData(tile));
                d.setBrightness(new Display.Brightness(switch(piece.surface()){
                    case VOID -> 0;
                    case LAMP, CORONA -> 15;
                    case SHARD -> 12;
                    default -> 8;
                },0));
                if(scenery>=RealmScene.SKY)d.setInterpolationDuration(RealmScene.PERIOD);
                d.setTransformationMatrix(scenePose(scenery,m.tick()));
            });
            props.add(display);
            if(scenery>=RealmScene.SKY)ruins.add(display);else sky.add(display);
        }
        void eclipse(int t){
            if(!realm.owns(altar.getWorld()) || t<400)return;
            // The first seven props must remain the Axiom shards.
            if(t>400 && scenery<RealmScene.PIECES.size()){
                var piece=RealmScene.PIECES.get(scenery);
                Location at=realm.at(0,0).add(piece.x(),piece.y(),piece.z());
                if(at.getWorld().isChunkLoaded(at.getBlockX()>>4,at.getBlockZ()>>4)){
                    addScenery(piece);scenery++;
                }
            }
            shiftEclipse(t);
            driftArch(t);
            int age=t-arrivalTick;
            if(arrivalTick>=0 && age>=1 && age<=RealmScene.CLOSE && age%2==0){
                if(age<RealmScene.CLOSE){
                    Vector axis=flat(altar);
                    double width=RealmScene.closing(age);
                    seamRim(altar.clone().subtract(axis.clone().multiply(3)),new Vector(axis.getZ(),0,-axis.getX()),width,2*width);
                }
                double r=RealmScene.wave(age);
                for(int i=0;i<36;i++){
                    double a=i*Math.PI/18;
                    dot(realm.at(0,0).add(r*Math.cos(a),.2+(1-age/34d)*1.7,r*Math.sin(a)),i%6==0);
                }
            }
            if(t%5!=0)return;
            Location centre=realm.at(0,-RealmScene.NORTH).add(0,RealmScene.ELEVATION,0);
            for(int i=0;i<56;i++){
                boolean broken=causalityStart>=0 && !m.finale.active();
                var spark=RealmScene.corona(broken?2*causalityStart-t:t,i);
                Location at=centre.clone().add(spark.x(),spark.y(),spark.z());
                particles++;
                at.getWorld().spawnParticle(Particle.DUST,at,1,0,0,0,0,broken?(i%8<2?flare:ink[6]):(i%8<2?ink[i/8]:flare));
            }
            if(m.finale.active())return;
            for(int i=0;i<12;i++){
                double a=i*Math.PI/6+t*.002;
                double r=13+3*Math.sin(t*.016+i);
                dot(realm.at(0,0).add(r*Math.cos(a),RealmScene.emberY(t,i),r*Math.sin(a)),false);
            }
        }
        Lab(Player p,boolean phases,boolean journey){
            this.journey=journey;
            endTrial=endStage.owns(p.getWorld());
            if(endTrial)returning.add(p);
            m=new Mechanics(phases);
            boss=p;originalSlot=school();altar=p.getLocation();

        }
        boolean near(Player p){
            return p.isOnline() && p.getWorld()==altar.getWorld() && p.getLocation().distanceSquared(altar)<=1600;
        }
        boolean ready(){
            var item=boss.getInventory().getItemInMainHand();
            return near(boss)&&authorized(boss)&&marked(item)&&id.equals(item.getPersistentDataContainer().get(tag,PersistentDataType.STRING));
        }
        final boolean customBlade=getConfig().getBoolean("shard-pack");
        int paintedSlot=-1;
        Axiom paintedState;
        void paint(int slot,NamespacedKey model){
            ItemStack item=boss.getInventory().getItem(slot);
            if(!marked(item)||!id.equals(item.getPersistentDataContainer().get(tag,PersistentDataType.STRING)))return;
            item.editMeta(meta->meta.setItemModel(model));
            boss.getInventory().setItem(slot,item);
        }
        void bladeTick(int t){
            if(!customBlade)return;
            int slot=t<400?originalSlot:school();
            Axiom state=Axiom.state(t,m.stability.value(),m.finale.age(t));
            if(paintedSlot==slot && paintedState==state)return;
            if(paintedSlot>=0 && paintedSlot!=slot && t>=400)paint(paintedSlot,NamespacedKey.minecraft(icons[paintedSlot]));
            paint(slot,new NamespacedKey(Absolute.this,"axiom_"+state.name().toLowerCase(Locale.ROOT)));
            paintedState=state;paintedSlot=slot;
        }
        void alignment(int t){
            Location center=boss.getLocation().add(0,1.85,0);
            Vector forward=flat(center),side=new Vector(forward.getZ(),0,-forward.getX());
            if(t>=246 && t<354){
                Location feet=boss.getLocation();
                Awakening.Point previous=null;
                for(int i=0;i<7;i++){
                    var base=Awakening.shard(t,i,m.stability.stage().ordinal(),false);
                    for(int j=0;j<5;j++){
                        var ray=Awakening.ray(t,i,j,base);
                        if(j==4){
                            int count=i==0?0:Awakening.spanCount(t,i-1);
                            for(int k=0;k<count;k++){
                                var v=Awakening.spanPoint(previous,ray,i-1,k);
                                Location link=feet.clone().add(side.getX()*v.x()+forward.getX()*v.z(),v.y(),
                                    side.getZ()*v.x()+forward.getZ()*v.z());
                                particles++;
                                link.getWorld().spawnParticle(Particle.DUST,link,1,0,0,0,0,
                                    k==count-1 && count<4?flare:ink[i<=3?i:i-1]);
                            }
                            previous=ray;
                        }
                        Location point=feet.clone().add(side.getX()*ray.x()+forward.getX()*ray.z(),ray.y(),
                            side.getZ()*ray.x()+forward.getZ()*ray.z());
                        particles++;
                        point.getWorld().spawnParticle(Particle.DUST,point,1,0,0,0,0,j==4?flare:ink[i]);
                    }
                }
                return;
            }
            center.subtract(forward.multiply(.95));
            double blend=smooth((t-200)/40d)*(1-smooth((t-340)/58d));
            for(int layer=0;layer<2;layer++){
                double radius=1.12+blend*(.65+layer*.48);
                for(int i=0;i<28;i++){
                    if(i%7==0||i%7==1)continue;
                    double a=Axiom.ringAngle(t,layer,i);
                    dot(center.clone().add(side.clone().multiply(radius*Math.cos(a))).add(0,radius*Math.sin(a),0),layer==0);
                }
            }
        }
        void start(){
            ItemStack blade=new ItemStack(Material.IRON_SWORD);
            blade.editMeta(meta->{
                meta.displayName(Component.text("Axiom • Rehearsal"));
                meta.getPersistentDataContainer().set(tag,PersistentDataType.STRING,id);
                meta.setUnbreakable(true);
            });
            boss.getPersistentDataContainer().set(previousSlot,PersistentDataType.INTEGER,originalSlot);
            boss.getInventory().setItemInMainHand(blade);
            bladeTick(0);
            if(!endTrial)boss.showBossBar(bar);
            boss.sendMessage("Hold Axiom and type ABSOLUTE. Fighters use /absolute join.");
        }
        void join(Player p,boolean damage){
            if(trialParty!=null){p.sendMessage("Trial roster locked. Watch until the next attempt.");return;}
            if(endTrial && realm.labReturn(p)==null){p.sendMessage("Enter from the lab with /absolute end enter.");return;}
            if(p.getGameMode()==GameMode.SPECTATOR||p.isDead()){
                p.sendMessage("Spectators can watch without joining.");return;
            }
            if(scores.containsKey(p)){p.sendMessage("Already enrolled.");return;}
            if(scores.size()>=48){p.sendMessage("Practice is full.");return;}
            if(m.finale.active()){p.sendMessage("Registration closed for the finale.");return;}
            if(m.progression.roster()>=0)p.sendMessage("Late entry • boss health is already fixed.");
            if(endTrial){
                returning.add(p);
                if(damage)realHits.put(p,new HitTotals());
                p.sendMessage(damage?"Real hits enabled • up to 6 HP before armour. Use /absolute leave to stop.":"Simulated ability hits only.");
            }
            surface(p,true);
            scores.putIfAbsent(p,0);
            if(waiting && endTrial){
                p.sendMessage("You can return with /absolute leave.");
                return;
            }
            if(!m.finale.intro(m.tick()))p.showBossBar(bar);
            p.sendMessage("Follow the active pillar’s white trail. "+m.pillars.instruction());
        }
        void leave(Player p){leave(p,false);}
        void leave(Player p,boolean died){
            impacts.forget(p.getUniqueId());
            if(trialParty!=null && lab==this && scores.containsKey(p) && m.phase()!=Phase.CLEARED){
                trialParty.remove(p.getUniqueId(),died && m.phase()==Phase.ENERGY);
                say("Trial • "+trialParty.summary());
            }
            realHits.remove(p);
            if(scores.remove(p)!=null){hush(p);silence(p);surface(p,false);p.hideBossBar(bar);}
            frozen.remove(p);
            nextHit.remove(p);trails.remove(p);
            if(exiled==p)returnExile();
            returnHome(p);
        }
        String summary(){return (trialParty!=null?"TRIAL • "+trialParty.summary()+" • ":"")+(endTrial?"END REHEARSAL • "+realHits.size()+" real damage • ":"")+(m.progression.phased?"PHASE "+(m.progression.highest()+1):"LAB")+" • "+(m.phase()==Phase.ENERGY?schoolName():m.phase().name())+" | "+m.hp()+"/"+m.progression.maximum()+" HP | "+m.stability.value()+"% "+m.stability.stage()+" | Pillars "+m.pillars.active()+"/7"+" | "+scores.size()+" fighters";}
        void say(String msg){
            boss.sendMessage(msg);
            scores.keySet().forEach(p->p.sendMessage(msg));
        }
        void close(){
            if(trial && legacy!=null && legacy.state()==Legacy.State.ACTIVE)try {
                legacy.interrupt(trialParty==null?null:result(Legacy.State.INTERRUPTED));
                getLogger().info(legacy.status());
            } catch(Exception ex){trialError(ex);}
            landVessel();
            endGathering();clearMonument();clearRubble();silence(boss);boss.hideBossBar(bar);
            release();endSpeed();
            clearStones();
            strip(boss);boss.getInventory().setHeldItemSlot(originalSlot);
            boss.getPersistentDataContainer().remove(previousSlot);
            for(Player p:List.copyOf(scores.keySet()))leave(p);
            clearCourt();
            for(Display d:props)d.remove();
            impacts.clear();shots.clear();returnHome(boss);
        }
        final Impact impacts=new Impact();
        int impactPackets;
        void showHits(int t){
            if(impacts.empty())return;
            impacts.expire(t);
            if(impacts.empty())return;
            for(Player viewer:audience()){
                Location here=viewer.getLocation();
                if(here.getWorld()!=altar.getWorld())continue;
                for(var hit:impacts.visible(viewer.getUniqueId(),here.getX(),here.getY(),here.getZ(),t)){
                    int age=t-hit.tick(),school=hit.school().ordinal();
                    for(int sample=0;sample<Impact.PER_TICK;sample++){
                        int j=Impact.spoke(age,sample);
                        var offset=Impact.point(hit.school(),age,j);
                        var dust=switch(Impact.flash(age,j)){
                            case 0 -> flare;
                            case 2 -> embers[school];
                            default -> ink[school];
                        };
                        viewer.spawnParticle(Particle.DUST,hit.x()+offset.x(),hit.y()+offset.y(),hit.z()+offset.z(),
                            1,0,0,0,0,dust);
                        particles++;impactPackets++;
                    }
                }
            }
        }
        final Particle.DustOptions guardInk=new Particle.DustOptions(Color.fromRGB(0x65e7ff),1.15f);
        void score(Player p,int amount){score(p,amount,null);}
        void score(Player p,int amount,CastEffect source){
            if(sheltered(p)){p.sendActionBar(Component.text("Sheltered • "+amount+" prevented"));return;}
            if(source!=null && amount>0){
                Location at=p.getLocation();
                impacts.add(new Impact.Hit(p.getUniqueId(),source,m.tick(),at.getX(),at.getY(),at.getZ()));
            }
            int n=scores.merge(p,amount,Integer::sum);
            HitTotals totals=realHits.get(p);
            if(endTrial && totals!=null && p.getGameMode()==GameMode.SURVIVAL && near(p) && !p.isDead()){
                double before=p.getHealth(),shield=p.getAbsorptionAmount();
                double hit=practiceDamage(amount,before);
                // A single armour-sensitive environmental hit. No vessel melee event or PvP attribution.
                if(hit>0)p.damage(hit,org.bukkit.damage.DamageSource.builder(
                    org.bukkit.damage.DamageType.MOB_ATTACK_NO_AGGRO).build());
                double after=p.getHealth(),remaining=p.getAbsorptionAmount();
                totals.record(before,after,shield,remaining);
                String detail=hit==0?"One heart reserved":String.format(Locale.ROOT,
                    "%.2f HP lost • %.2f absorbed",Math.max(0,before-after),Math.max(0,shield-remaining));
                p.sendActionBar(Component.text("Ability hit • "+detail+" • Score "+n));
            }else p.sendActionBar(Component.text("Simulated damage +"+amount+" • Total "+n));
        }
        int announced;
        void phaseCue(){
            if(!m.progression.phased)return;
            while(announced<m.progression.highest()){
                announced++;
                if(announced==4 && journey && !crossedRealm && !m.finale.active() && preload==null)
                    preload=realm.preload();
                if(announced==6 && !m.finale.active()){
                    causalityStart=m.tick();
                    bar.color(BossBar.Color.RED);
                    boss.sendMessage("Causality • slot 7 is ready. You still control the fight.");
                }
                say("Phase "+(announced+1)+" • "+labels[announced]+" unlocked"+
                    (announced==3?" • Step available in slot 8":""));
                sound(Sound.BLOCK_BEACON_POWER_SELECT);
            }
        }
        String lockHint(int slot){
            return labels[slot]+" unlocks at "+m.progression.threshold(slot)+" HP";
        }
        final Map<Location,BlockDisplay> rubble=new LinkedHashMap<>();
        record Fragment(Material tile,int index){}
        final Map<Location,Fragment> lastSeam=new LinkedHashMap<>();
        final Map<Location,Integer> replayIndices=new HashMap<>();
        boolean rebuilding;
        int burstAt;
        Vector fractureAxis;
        Location fractureOrigin;
        boolean redirected;
        Location collapseCentre(int age){
            double u=Collapse.progress(age);
            return orbStart.clone().add(marks.getFirst().toVector().subtract(orbStart.toVector()).multiply(u))
                .add(0,Collapse.height(age),0);
        }
        void surface(Player viewer,boolean cracked){
            if(!viewer.isOnline()||viewer.getWorld()!=altar.getWorld())return;
            for(Location floor:rubble.keySet())if(floor.isChunkLoaded())
                viewer.sendBlockChange(floor,cracked?Material.CRACKED_DEEPSLATE_BRICKS.createBlockData():floor.getBlock().getBlockData());
        }
        void clearRubble(){
            fractureOrigin=null;fractureAxis=null;rebuilding=false;replayIndices.clear();
            if(rubble.isEmpty())return;
            for(BlockDisplay piece:rubble.values())piece.remove();
            surface(boss,false);
            for(Player p:scores.keySet())surface(p,false);
            rubble.clear();
        }
        void burst(int t,Location centre,Vector axis){
            clearRubble();burstAt=t;
            fractureAxis=axis;
            if(axis!=null)lastSeam.clear();
            fractureOrigin=axis==null?null:centre.clone();
            Vector side=axis==null?null:new Vector(axis.getZ(),0,-axis.getX());
            for(int j=0;j<Debris.CAP;j++){
                double angle=j*Math.PI/12, radius=2+j%4;
                Location sample=centre.clone();
                if(axis==null)sample.add(Math.cos(angle)*radius,0,Math.sin(angle)*radius);
                else{
                    if(!Hazards.seam(j,0,0))continue;
                    sample.add(axis.clone().multiply(j)).add(side.clone().multiply(j%2==0?1:-1));
                }
                if(!sample.isChunkLoaded()||sample.distanceSquared(altar)>36*36||
                    sample.getBlockY()<=sample.getWorld().getMinHeight())continue;
                Location floor=sample.getBlock().getLocation().subtract(0,1,0);
                if(rubble.containsKey(floor)||!sample.getBlock().isPassable())continue;
                if(axis!=null){
                    double forward=floor.clone().add(.5,1,.5).subtract(centre).toVector().dot(axis);
                    if(!Hazards.seam(forward,0,0) || Math.abs(forward-12)<2.71)continue;
                }
                Material tile=floor.getBlock().getType();
                if(!switch(tile){
                    case GRASS_BLOCK,DIRT,STONE,END_STONE,BLACKSTONE,DEEPSLATE,POLISHED_DEEPSLATE -> true;
                    default -> false;
                })continue;
                if(axis!=null)lastSeam.put(floor,new Fragment(tile,rubble.size()));
                fragment(floor,tile);
            }
            showRubble(t);
        }
        void fragment(Location floor,Material tile){
            BlockDisplay piece=floor.getWorld().spawn(floor.clone().add(.5,1,.5),BlockDisplay.class,d->{
                d.setPersistent(false);d.setBlock(tileData(tile));
                d.setTeleportDuration(2);d.setInterpolationDuration(2);
            });
            rubble.put(floor,piece);
        }
        void reconstruct(int t){
            if(lastSeam.isEmpty())return;
            clearRubble();
            burstAt=t;rebuilding=true;
            fractureOrigin=structure.clone();fractureAxis=structureAxis.clone();
            for(var original:lastSeam.entrySet()){
                Location floor=original.getKey();
                Fragment saved=original.getValue();
                if(!floor.isChunkLoaded() || floor.getBlock().getType()!=saved.tile()
                    || !floor.getBlock().getRelative(0,1,0).isPassable())continue;
                replayIndices.put(floor,saved.index());
                fragment(floor,saved.tile());
            }
            lastSeam.clear();
            showRubble(t);
        }
        void showRubble(int t){
            surface(boss,true);
            for(Player p:scores.keySet())surface(p,true);
            drift(t);
        }
        void drift(int t){
            int age=t-burstAt;
            if(rubble.isEmpty())return;
            if(age>=(rebuilding?40:Debris.DURATION)){clearRubble();return;}
            if(rebuilding)age=Collapse.reverseAge(age);
            if(age%2!=0)return;
            boolean gathering=orbStart!=null && impact>t;
            Location core=gathering?collapseCentre(age):null;
            int i=0;
            for(var entry:rubble.entrySet()){
                BlockDisplay d=entry.getValue();
                if(rebuilding)i=replayIndices.get(entry.getKey());
                Location centre=entry.getKey().clone().add(.5,1,.5);
                double a=i*2.4;
                int local=age;
                if(fractureAxis!=null){
                    Vector delta=centre.toVector().subtract(fractureOrigin.toVector());
                    local=Collapse.fractureAge(age,delta.dot(fractureAxis));
                    double side=delta.getX()*fractureAxis.getZ()-delta.getZ()*fractureAxis.getX();
                    a=Math.atan2(-fractureAxis.getX(),fractureAxis.getZ())+(side<0?Math.PI:0);
                }
                Debris.Pose pose=Debris.pose(local,i);
                float size=(float)((.38+.08*(i%4))*(1-smooth((local-64)/16d)));
                double turn=pose.rotation();
                if(gathering){
                    var v=Collapse.shell(age,i);
                    double u=Collapse.gather(age,i);
                    centre.add((core.getX()+v.x()-centre.getX())*u,
                        (core.getY()+v.y()-centre.getY())*u,(core.getZ()+v.z()-centre.getZ())*u);
                    turn=age*.11;
                    size=(float)(.42*(1-.5*Collapse.progress(age)));
                }else{
                    centre.add(Math.cos(a)*pose.drift(),pose.lift(),Math.sin(a)*pose.drift());
                    if(fractureAxis!=null)size*=smooth(local/6d);
                }
                d.teleport(centre);
                d.setInterpolationDelay(0);
                d.setTransformationMatrix(new org.joml.Matrix4f().rotateY((float)a)
                    .rotateX((float)turn).scale(size).translate(-.5f,-.5f,-.5f));
                i++;
            }
        }
        final Aftermath ending=new Aftermath();
        final ItemDisplay[] remnants=new ItemDisplay[7];
        final Vector[] origins=new Vector[7];
        void releaseShard(int index,Location from){
            origins[index]=from.toVector().subtract(altar.toVector());
            ItemStack shard=new ItemStack(Material.AMETHYST_SHARD);
            if(customBlade)shard.editMeta(meta->meta.setItemModel(new NamespacedKey(Absolute.this,"shard")));
            remnants[index]=from.getWorld().spawn(from,ItemDisplay.class,d->{
                d.setPersistent(false);
                d.setItemStack(shard);
                d.setBrightness(new Display.Brightness(15,15));
                d.setTeleportDuration(1);
                d.setTransformationMatrix(new org.joml.Matrix4f().scale(.72f));
            });
            props.add(remnants[index]);
        }
        void gatherShards(int age){
            for(int i=0;i<remnants.length;i++){
                ItemDisplay shard=remnants[i];
                if(shard==null || !shard.isValid())continue;
                Vector v=origins[i];
                var pose=Aftermath.shardPose(age,i,v.getX(),v.getY(),v.getZ());
                Location at=altar.clone().add(pose.x(),pose.y(),pose.z());
                at.setYaw(age*12f+i*51f);
                shard.teleport(at);
                if(age%2==0){
                    at.getWorld().spawnParticle(Particle.DUST,at,1,0,0,0,0,ink[i]);
                    particles++;
                }
            }
        }
        ItemDisplay relic;
        Chronicle completedTrial;
        UUID heartWinner;
        long snapshotTime,commitTime,firstFrame;
        void announceTrial(){
            for(Player player:audience()){
                var earned=completedTrial.honours(player.getUniqueId(),player==boss);
                if(!earned.isEmpty())player.sendMessage("Achievements • "+String.join(" • ",earned));
            }
            say("The sanctuary remembers. Use /absolute history in the lab.");
            boss.sendMessage("Shattered Axiom awaits you. Use /absolute claim back in the lab.");
            if(heartWinner!=null){
                Player recipient=Bukkit.getPlayer(heartWinner);
                if(recipient!=null)say(recipient.getName()+" earned the Heart of Creation. Claim it in the lab with /absolute claim.");
            }
        }
        Aftermath.Returns<Player> exits;
        long exitPeak;
        int exitCount;
        void returnTick(){
            Player fighter=exits.next(scores.keySet());
            if(fighter==null){
                long started=System.nanoTime();
                reset();
                getLogger().info(String.format(Locale.ROOT,
                    "Return • %d fighter attempts, peak %.3f ms, vessel and cleanup %.3f ms",
                    exitCount,exitPeak/1e6,(System.nanoTime()-started)/1e6));
                return;
            }
            long started=System.nanoTime();
            leave(fighter);
            exitCount++;
            exitPeak=Math.max(exitPeak,System.nanoTime()-started);
        }
        void aftermath(){
            Aftermath.Beat beat=ending.advance();
            int age=ending.age();
            if(age==1){
                if(trial)try {
                    long before=System.nanoTime();
                    heartWinner=trialParty.winner();
                    completedTrial=result(Legacy.State.COMPLETE);
                    long ready=System.nanoTime();
                    legacy.complete(boss.getUniqueId(),heartWinner,completedTrial);
                    snapshotTime=ready-before;
                    commitTime=System.nanoTime()-ready;
                } catch(Exception ex){trialError(ex);say("Trial completion failed. Check console.");reset();return;}
                if(trial)reconcile(boss);
                for(Player p:audience())p.hideBossBar(bar);
                boss.getInventory().setHeldItemSlot(8);
                bladeTick(m.tick());
            }
            // Only presentation waits. The authoritative lock is durable on tick one.
            if(age==5 && completedTrial!=null){
                long before=System.nanoTime();
                announceTrial();
                getLogger().info(String.format(Locale.ROOT,
                    "End trial COMPLETE #%d • first update %.3f ms, snapshot %.3f ms, commit %.3f ms, notices %.3f ms",
                    completedTrial.attempt(),firstFrame/1e6,snapshotTime/1e6,commitTime/1e6,(System.nanoTime()-before)/1e6));
            }
            switch(beat){
                case EXTINGUISH -> {
                    lightCourt(ending.pillar(),Pillars.State.DISABLED);
                    BlockDisplay node=nodes[ending.pillar()];
                    if(node!=null&&node.isValid()){
                        node.setGlowing(false);
                        node.setBlock(Material.OBSIDIAN.createBlockData());
                        Location from=node.getLocation().add(.5,.5,.5);
                        ring(from,.8,false);
                        releaseShard(ending.pillar(),from);
                    }
                }
                case FALL -> {
                    for(ItemDisplay shard:remnants)if(shard!=null)shard.remove();
                    ItemStack broken=new ItemStack(Material.IRON_SWORD);
                    if(customBlade)broken.editMeta(meta->meta.setItemModel(new NamespacedKey(Absolute.this,"axiom_broken")));
                    relic=altar.getWorld().spawn(altar.clone().add(0,Aftermath.height(age),0),ItemDisplay.class,d->{
                        d.setItemStack(broken);d.setPersistent(false);d.setTeleportDuration(1);
                    });
                    props.add(relic);
                }
                case RELIC -> {
                    relic.customName(Component.text("Shattered Axiom"));
                    relic.setCustomNameVisible(true);
                    cue("relic",Sound.BLOCK_CHAIN_BREAK);
                    ring(altar,1.5,true);
                    say("The authorities no longer recognize you.");
                }
                case TITLE -> {
                    var title=net.kyori.adventure.title.Title.title(Component.text("The Fallen Absolute"),
                        Component.text("You have already paid the price."));
                    boss.showTitle(title);
                }
                case END -> {
                    say("Rehearsal complete • simulated damage taken");
                    scores.forEach((p,n)->{
                        say(p.getName()+" • "+n);
                        HitTotals totals=realHits.get(p);
                        if(totals!=null)p.sendMessage("Your ability hits • "+totals.summary());
                    });
                    if(returning.isEmpty() || scores.isEmpty())reset();
                    else {
                        exits=new Aftermath.Returns<>(scores.keySet());
                        boss.sendActionBar(Component.text("Returning fighters to the lab • you leave last"));
                    }
                    return;
                }
                default -> {}
            }
            if(age<Aftermath.FALL)gatherShards(age);
            if(relic!=null&&age<=Aftermath.IMPACT){
                Location point=altar.clone().add(0,Aftermath.height(age),0);
                point.setPitch(0);
                relic.teleport(point);
                relic.setTransformationMatrix(new org.joml.Matrix4f().rotateZ((float)(1.48*smooth((age-Aftermath.FALL)/20d))));
            }
            if(age>=Aftermath.TITLE && age%10==0){
                boolean applied=trial && endStage.owns(boss.getWorld());
                boss.sendActionBar(Component.text(applied?"Fallen Absolute • −2 hearts in the End trial":
                    trial?"Fallen Absolute • −2 hearts on End stage entry":"Curse preview • ♥ ♥ ♥ ♥ ♥ ♥ ♥ ♥"));
                for(int i=0;i<7;i++){
                    double a=i*Math.PI*2/7+age*.01;
                    dot(boss.getLocation().add(.65*Math.cos(a),.12+i*.18,.65*Math.sin(a)),false);
                }
            }
        }
        long entranceTime,courtTime,waitingPeak,entrancePeak,courtPeak,otherPeak;
        int waitingTicks,gatePeak,gateEntries,gateWait;
        long padPeak,movePeak,joinPeak;
        void recordWaiting(long elapsed){
            waitingTicks++;
            waitingPeak=Math.max(waitingPeak,elapsed);
            entrancePeak=Math.max(entrancePeak,entranceTime);
            courtPeak=Math.max(courtPeak,courtTime);
            otherPeak=Math.max(otherPeak,elapsed-entranceTime-courtTime);
        }
        void logWaiting(){
            if(gateEntries>0)getLogger().info(String.format(Locale.ROOT,
                "Gate • %d admitted, peak queue %d, longest extra wait %d ticks, peaks in ms: pad %.3f, transfer %.3f, enrolment %.3f",
                gateEntries,gatePeak,gateWait,padPeak/1e6,movePeak/1e6,joinPeak/1e6));
            if(endTrial && waitingTicks>0)getLogger().info(String.format(Locale.ROOT,
                "End gathering • %d ticks, peaks in ms: total %.3f, entrance %.3f, scenery %.3f, other %.3f",
                waitingTicks,waitingPeak/1e6,entrancePeak/1e6,courtPeak/1e6,otherPeak/1e6));
        }
        long liftPeak,cueTime;
        int liftPeakTick;
        void recordLift(int tick,long elapsed){
            if(elapsed>liftPeak){liftPeak=elapsed;liftPeakTick=tick;}
            if(tick==140)cueTime=elapsed;
            if(tick==199)getLogger().info(String.format(Locale.ROOT,
                "Awakening ticks 113–199 • scheduled update peak %.3f ms at tick %d, tick 140 %.3f ms",
                liftPeak/1e6,liftPeakTick,cueTime/1e6));
        }
        Location liftBase;
        boolean clearColumn(Location base){
            if(!safe(base) || base.getBlockY()+6>base.getWorld().getMaxHeight())return false;
            for(double x:new double[]{-.31,.31})for(double z:new double[]{-.31,.31}){
                var feet=base.clone().add(x,0,z).getBlock();
                for(int dy=2;dy<6;dy++)if(!feet.getRelative(0,dy,0).getType().isAir())return false;
            }
            return true;
        }
        boolean inColumn(Location base){
            Location here=boss.getLocation();
            return here.getWorld()==base.getWorld() && Math.abs(here.getX()-base.getX())<.5
                && Math.abs(here.getZ()-base.getZ())<.5 && Math.abs(here.getY()-base.getY())<4.6;
        }
        void landVessel(){
            Location base=liftBase;
            liftBase=null;
            if(base==null || !boss.isOnline() || boss.isDead() || boss.isInsideVehicle() || !inColumn(base))return;
            boss.setFallDistance(0);
            if(safe(base))boss.teleport(base.clone().setDirection(boss.getLocation().getDirection()));
        }
        void ascend(int t){
            if(t==160){
                Location here=boss.getLocation();
                if(here.distanceSquared(altar)>.25 || !grounded(boss) || !boss.getPassengers().isEmpty()
                    || !clearColumn(here)){
                    boss.sendMessage("Grounded awakening • stand at the altar with six clear blocks to rise.");
                    return;
                }
                liftBase=here;
            }
            if(liftBase==null)return;
            if(t>=234 || !inColumn(liftBase) || !clearColumn(liftBase) || boss.isInsideVehicle()
                || !boss.getPassengers().isEmpty() || boss.isFlying()){
                landVessel();return;
            }
            if(t>160){
                Location target=liftBase.clone().add(0,Axiom.vesselHeight(t),0);
                target.setYaw(boss.getYaw());target.setPitch(boss.getPitch());
                boss.setFallDistance(0);
                if(!boss.teleport(target) || lab!=this || liftBase==null || !inColumn(liftBase)){
                    landVessel();return;
                }
            }
        }
        void weave(int t){
            Location top=boss.getLocation();
            double height=top.getY()-altar.getY()+1.3;
            double dx=top.getX()-altar.getX(),dz=top.getZ()-altar.getZ();
            for(int i=0;i<7;i++)for(int k=0;k<3;k++){
                double u=Awakening.strand(t,i,k);
                if(u<0)break;
                var v=Awakening.thread(i,u,dx,height,dz);
                Location at=altar.clone().add(v.x(),v.y(),v.z());
                particles++;
                at.getWorld().spawnParticle(Particle.DUST,at,1,0,0,0,0,
                    k==0?shardDust[i]:k==1?ink[i]:embers[i]);
            }
        }
        final Location[] stoneBases=new Location[7];
        void update(){
            if(exits!=null){returnTick();return;}
            if(finishDefeat())return;
            if(staging()){
                if(!authorized(boss)||boss.isDead()||!boss.isOnline()||party.size()!=scores.size()+1){abortJourney();return;}
                if(arrivalIndex==party.size()){
                    for(Player member:party)if(!member.isOnline()||member.isDead()||!realm.owns(member.getWorld())){abortJourney();return;}
                    completeJourney();return;
                }
                journeyTick();return;
            }
            if(!near(boss)||!authorized(boss)||boss.isDead()){reset();return;}
            for(Player p:List.copyOf(scores.keySet()))if(!near(p)||p.isDead()||p.getGameMode()==GameMode.SPECTATOR)leave(p);
            if(finishDefeat())return;
            if(paused()){journeyTick();return;}
            if(waiting && endTrial){
                long start=System.nanoTime();
                buildCourt();
                courtTime=System.nanoTime()-start;
                gatheringTick();
                return;
            }
            if(endTrial && court.size()<plan.size() && !crossedRealm)buildCourt();
            m.advance(scores.size());transition();phaseCue();drift(m.tick());
            if(m.phase()==Phase.CLEARED){aftermath();return;}
            eclipse(m.tick());
            int t=m.tick();
            if(t!=400)bladeTick(t);
            if(t%5==0){bar.name(Component.text(summary()));bar.progress((float)m.hp()/m.progression.maximum());}
            if(t>=280 && t%2==0)regalia(t);
            castFrame(t);
            if(finishTick(t))return;
            if(waiting)return;
            if(t==1)sound(Sound.BLOCK_BEACON_ACTIVATE);
            if(t==40)say("Vessel recognized.");
            if(t>=40 && t<140){
                int frame=Awakening.sampleTick(t);
                World world=altar.getWorld();
                for(int i=0;i<7;i++){
                    int count=Awakening.strokeCount(frame,i);
                    for(int j=Awakening.firstIndex(t);j<count;j+=2){
                        var v=Awakening.rune(frame,i,j);
                        particles++;
                        world.spawnParticle(Particle.DUST,altar.getX()+v.x(),altar.getY()+v.y(),altar.getZ()+v.z(),
                            1,0,0,0,0,count<18 && j==count-1?flare:ink[i]);
                    }
                }
            }
            if(t==80){
                sound(Sound.BLOCK_GLASS_BREAK);
                spawnShards();
            }
            if(t>=140 && t<=260){
                ascend(t);
                if(lab!=this)return;
                if(t%2==0)weave(t);
            }
            if(t>=80 && t%2==0)orbit(t);
            int stone=Axiom.stoneIndex(t);
            if(stone>=0){
                double angle=2*Math.PI*stone/7;
                Location base=altar.clone().add(3*Math.cos(angle)-.5,-1,3*Math.sin(angle)-.5);
                stoneBases[stone]=base;
                props.add(altar.getWorld().spawn(base,BlockDisplay.class,d->{
                    d.setBlock(risingStone);
                    d.setTeleportDuration(2);
                    d.setPersistent(false);
                }));
            }
            if(t==140)say("Seven authorities awakened.");
            if(t>=146 && t<=396 && t%2==0){
                for(int i=0;i<7;i++){
                    if(t<=164+2*i || t>384+2*(6-i))continue;
                    props.get(7+i).teleport(stoneBases[i].clone().add(0,Axiom.stoneLift(t,i),0));
                }
            }
            if(t>=200&&t<400&&t%3==0)alignment(t);
            if(t==280)say("Commencing reconstruction.");
            int pillar=awakeningPillar(t);
            if(pillar>=0)raisePillar(pillar);
            if(t==400){
                for(int i=7;i<14;i++)props.get(i).remove();
                sound(Sound.ENTITY_ENDER_DRAGON_GROWL);
                for(int i=0;i<9;i++){
                    ItemStack item=boss.getInventory().getItem(i);
                    if(item!=null&&!marked(item)){boss.sendMessage("Hotbar occupied. Practice stopped.");reset();return;}
                }
                installControls();
                paintedSlot=-1;bladeTick(t);
                var title=net.kyori.adventure.title.Title.title(Component.text("ABSOLUTE"),Component.text("The Final Authority"));
                boss.showTitle(title);
                scores.keySet().forEach(player->player.showTitle(title));
                say("Combat begins • "+m.progression.roster()+" fighters • "+m.hp()+" HP locked.");
                if(m.progression.phased)say("Phase 1 • Energy unlocked. Reach "+m.progression.threshold(1)+" HP to unlock Gravity.");
                else say("ABSOLUTE • Select 1–7 for powers, 8 for Step, 9 for the finale. F arms combinations.");
                say(m.pillars.instruction());
            }
            if(t>=400&&!m.finale.active())pillarTick(t);
            if(endTrial && t>=370 && t<=392 && t%2==0){
                for(int i=0;i<7;i++){
                    int beat=Awakening.courtBeat(t,i);
                    if(beat!=0)lightCourt(i,beat>0?Pillars.State.CHARGING:Pillars.State.IDLE);
                }
            }
            if(t==358)sound(Sound.BLOCK_BEACON_POWER_SELECT);
            if(t>=358 && t<400){
                int frame=Awakening.sampleTick(t);
                World world=altar.getWorld();
                for(int layer=0;layer<2;layer++){
                    int age=frame-358-layer*8;
                    if(age<0 || age>32)continue;
                    double r=Awakening.wave(frame,layer);
                    double y=altar.getY()+.13+.6*Math.sin(age*Math.PI/32);
                    int samples=Awakening.waveSamples(layer);
                    for(int j=Awakening.firstIndex(t);j<samples;j+=2){
                        double a=2*Math.PI*j/samples;
                        particles++;
                        world.spawnParticle(Particle.DUST,altar.getX()+r*Math.cos(a),y,altar.getZ()+r*Math.sin(a),
                            1,0,0,0,0,layer==0?ink[j/8]:flare);
                    }
                }
            }
            if(m.phase()!=Phase.ENERGY)return;
            if(m.guarding()&&t%2==0)ring(boss.getLocation().add(0,1,0),1.4,true);
            tickRealm(t);
            tickTime(t);
            hazardTick(t);fateTick(t);
            int school=school();
            attacks.removeIf(a->a.step(t));
            updateStones(t);
            updateSpace(t);
            fields.removeIf(field->field.step(t));
            showHits(t);
            if(m.barrier() && t%2==0){
                Location loc=boss.getLocation();
                for(int i=-12;i<=12;i++){
                    Vector dir=flat(loc).rotateAroundY(i*Math.PI/36);
                    dot(loc.clone().add(dir.multiply(1.8)).add(0,1,0),true);
                }
            }
            if(t%10==0){
                if(school<8&&!m.unlocked(school)){boss.sendActionBar(Component.text(lockHint(school)));return;}
                StringJoiner hud=new StringJoiner(" | ");
                for(Skill s:Skill.values())if(s.ordinal()/4==school)hud.add(s+" "+(m.remaining(s)+19)/20);
                if(school==7)hud.add("Step "+((m.remaining(Skill.STEP)+19)/20)+"s");
                if(school==8)hud.add("Finale warning • locked");
                if(combo.armed(t))hud.add("F • armed");
                else if(combo.left(t)>0)hud.add("F "+((combo.left(t)+19)/20)+"s");
                boss.sendActionBar(Component.text((school==2?matter.form+" ":"")+hud));
            }
        }
        final int[] palette={0xffbc54,0xb985ff,0x6de6a2,0x59dbff,0xffe88c,0xf089ff,0xff586e,0xd4faff,0xffffff};
        final ItemDisplay[] ornaments=new ItemDisplay[Regalia.COUNT];
        final boolean[] fractured=new boolean[Regalia.COUNT];
        ItemStack ornament(int index,boolean cracked){
            Material fallback=cracked?Material.QUARTZ:index<7?Material.GOLD_NUGGET:
                    index<9?Material.NETHERITE_SCRAP:Material.AMETHYST_SHARD;
            ItemStack item=new ItemStack(fallback);
            if(customBlade)item.editMeta(meta->meta.setItemModel(
                new NamespacedKey(Absolute.this,Regalia.model(index,cracked))));
            return item;
        }
        void regalia(int t){
            int age=m.finale.age(t);
            if(age>=900){
                for(int i=0;i<ornaments.length;i++)if(ornaments[i]!=null){
                    ornaments[i].remove();ornaments[i]=null;
                }
                return;
            }
            boolean cracked=m.finale.active();
            double strain=cracked?1:1-m.hp()/(double)m.progression.maximum();
            Location feet=boss.getLocation();
            Vector forward=flat(feet),side=new Vector(forward.getZ(),0,-forward.getX());
            double crouch=Math.max(0,1.62-boss.getEyeHeight());
            int casting=effect!=null && !cracked && t>=400 && castSite.getWorld()==feet.getWorld()?effect.ordinal():-1;
            double power=casting<0?0:Regalia.surge(t-effectStart);
            for(int i=0;i<ornaments.length;i++){
                if(t<Regalia.start(i))continue;
                var pose=Regalia.respond(Regalia.pose(i,t,age,strain,crouch),i,casting,power);
                Location at=feet.clone().add(side.clone().multiply(pose.side()))
                    .add(forward.clone().multiply(pose.forward())).add(0,pose.y(),0);
                at.setPitch(0);at.setYaw(feet.getYaw()+(float)Math.toDegrees(pose.yaw()));
                float scale=pose.scale()*(customBlade?1f:i<7?.26f:.38f);
                ItemDisplay piece=ornaments[i];
                if(piece==null){
                    final int index=i;
                    piece=feet.getWorld().spawn(at,ItemDisplay.class,d->{
                        d.setPersistent(false);d.setTeleportDuration(2);d.setInterpolationDuration(2);
                        d.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.NONE);
                        d.setBrightness(new Display.Brightness(15,15));
                        d.setItemStack(ornament(index,cracked));
                    });
                    ornaments[i]=piece;props.add(piece);fractured[i]=cracked;
                }else{
                    if(fractured[i]!=cracked){
                        piece.setItemStack(ornament(i,cracked));fractured[i]=cracked;
                    }
                    piece.teleport(at);
                }
                if(t<=Regalia.start(i)+20 || age>=820 || piece.getTicksLived()<=2){
                    piece.setInterpolationDelay(0);
                    piece.setTransformationMatrix(new org.joml.Matrix4f().scale(Math.max(.001f,scale)));
                }
            }
            if(t<340 || t%4!=0 || age>=700)return;
            int slot=t<400?0:power>0?casting:school();
            var dust=auraDust[cracked?9:slot];
            Location center=feet.clone().subtract(forward.clone().multiply(.8)).add(0,1.62-crouch,0);
            for(int layer=0;layer<2;layer++)for(int j=0;j<14;j++){
                if(j%7==0 || (strain>.65 && j%4==0))continue;
                if(t>=400 && !cracked && (j+t/4)%2==0)continue;
                double a=j*Math.PI/7+(layer==0?1:-1)*t*.034;
                double r=1.08+layer*.24+Regalia.ripple(slot,t,a)+strain*.16*Math.sin(3*a+t*.18);
                r+=power*(layer==0?.12:.28);
                double depth=Regalia.auraDepth(layer,a,t,power);
                double lateral=r*Math.cos(a);
                Location point=center.clone().add(side.getX()*lateral+forward.getX()*depth,r*Math.sin(a),
                    side.getZ()*lateral+forward.getZ()*depth);
                particles++;point.getWorld().spawnParticle(Particle.DUST,point,1,0,0,0,0,dust);
            }
        }
        final Particle.DustOptions flare=new Particle.DustOptions(Color.WHITE,1.35f);
        final Particle.DustOptions[] ink=Arrays.stream(Awakening.TINT)
            .mapToObj(c->new Particle.DustOptions(Color.fromRGB(c),1.06f)).toArray(Particle.DustOptions[]::new);
        final Particle.DustOptions[] auraDust=java.util.stream.IntStream.concat(Arrays.stream(palette),java.util.stream.IntStream.of(0xfffaf0))
            .mapToObj(c->new Particle.DustOptions(Color.fromRGB(c),.85f)).toArray(Particle.DustOptions[]::new);
        final Particle.DustOptions[] embers=Arrays.stream(Awakening.TINT)
            .mapToObj(c->new Particle.DustOptions(Color.fromRGB(c),.58f)).toArray(Particle.DustOptions[]::new);
        final Particle.DustOptions[] shardDust=java.util.stream.IntStream.concat(Arrays.stream(palette),java.util.stream.IntStream.of(0xff2845))
            .mapToObj(c->new Particle.DustOptions(Color.fromRGB(c),1.2f)).toArray(Particle.DustOptions[]::new);
        Location shardAt(int t,int i,int drift){
            Location feet=boss.getLocation();
            Vector f=flat(feet);
            var v=Awakening.shard(t,i,drift,boss.getMainHand()==MainHand.LEFT);
            feet.setPitch(0);
            return feet.add(f.getZ()*v.x()+f.getX()*v.z(),v.y(),-f.getX()*v.x()+f.getZ()*v.z());
        }
        void spawnShards(){
                for(int i=0;i<7;i++)props.add(altar.getWorld().spawn(shardAt(m.tick(),i,m.stability.stage().ordinal()),ItemDisplay.class,d->{
                    ItemStack shard=new ItemStack(Material.IRON_SWORD);
                    if(getConfig().getBoolean("shard-pack"))
                        shard.editMeta(meta->meta.setItemModel(new NamespacedKey(Absolute.this,"shard")));
                    d.setItemStack(shard);d.setTeleportDuration(2);d.setPersistent(false);
                    d.setBrightness(new Display.Brightness(15,15));
                    d.setInterpolationDuration(2);
                    d.setTransformationMatrix(new org.joml.Matrix4f().scale(customBlade?.72f:.28f));
                }));
        }
        void orbit(int t){
            int drift=m.stability.stage().ordinal();
            Location feet=boss.getLocation();
            Vector forward=flat(feet);
            boolean left=boss.getMainHand()==MainHand.LEFT;
            for(int i=0;i<7;i++){
                var v=Awakening.shard(t,i,drift,left);
                Location loc=feet.clone().add(forward.getZ()*v.x()+forward.getX()*v.z(),v.y(),
                    -forward.getX()*v.x()+forward.getZ()*v.z());
                loc.setPitch(0);
                ItemDisplay shard=(ItemDisplay)props.get(i);
                shard.teleport(loc);
                if(t<=400){
                    float size=(customBlade?1f:.55f)*(.42f+.58f*(float)smooth((t-80-2*i)/32d));
                    float flareAngle=(float)((3-i)*.34*smooth((t-208)/58d)*(1-smooth((t-344)/52d)));
                    shard.setInterpolationDelay(0);
                    shard.setTransformationMatrix(new org.joml.Matrix4f().rotateZ(flareAngle).scale(size));
                }
                if(t<400 || t%4==0){
                    if(drift>=3&&(i+t/8)%3==0)continue;
                    int tint=drift>=3?palette.length:t<400?i:school();
                    particles++;loc.getWorld().spawnParticle(Particle.DUST,loc,1,0,0,0,0,
                        shardDust[tint]);
                }
            }
            if(t>=280 && t<400){
                double u=smooth((t-280)/120d);
                for(int i=0;i<7;i++){
                    double a=i*2*Math.PI/7+u*2*Math.PI;
                    double r=3.2-2.7*u;
                    dot(altar.clone().add(r*Math.cos(a),.1+3.2*Math.sin(u*Math.PI),r*Math.sin(a)),t>=360);
                }
            }
        }
        CastEffect effect;
        int effectStart,lastCue=-100;
        Location castSite;
        Vector castForward;
        final Particle.DustOptions[] castDust=Arrays.stream(Awakening.TINT)
            .mapToObj(c->new Particle.DustOptions(Color.fromRGB(c),1.1f)).toArray(Particle.DustOptions[]::new);
        boolean beginSkill(Skill skill){
            if(!m.cast(skill))return false;
            signal(CastEffect.of(skill));
            return true;
        }
        void signal(CastEffect kind){
            effect=kind;effectStart=m.tick();castSite=boss.getLocation();castForward=flat(castSite);
            // Keep a single short visual and allow at most two overlapping cast sounds.
            if(effectStart-lastCue<11)return;
            lastCue=effectStart;
            Sound fallback=switch(kind){
                case ENERGY -> Sound.BLOCK_AMETHYST_BLOCK_CHIME;
                case GRAVITY -> Sound.BLOCK_RESPAWN_ANCHOR_CHARGE;
                case MATTER -> Sound.BLOCK_DEEPSLATE_BREAK;
                case SPACE -> Sound.ENTITY_ENDERMAN_TELEPORT;
                case TIME -> Sound.BLOCK_TRIPWIRE_CLICK_ON;
                case DIMENSIONS -> Sound.BLOCK_BEACON_ACTIVATE;
                case CAUSALITY -> Sound.BLOCK_CHAIN_BREAK;
            };
            cue(kind.key(),fallback);
        }
        void castFrame(int t){
            if(effect==null)return;
            int age=t-effectStart;
            if(age>CastEffect.TICKS || m.finale.intro(t) || m.finale.locked(t)
                    || castSite.getWorld()!=boss.getWorld()){effect=null;return;}
            if(age<1)return;
            double dx=castForward.getX(),dz=castForward.getZ();
            World world=castSite.getWorld();
            var dust=castDust[effect.ordinal()];
            for(int pair=0;pair<CastEffect.POINTS/2;pair++){
                var point=effect.point(CastEffect.sampleIndex(pair,age),age);
                particles++;
                world.spawnParticle(Particle.DUST,
                    castSite.getX()+dz*point.side()+dx*point.forward(),
                    castSite.getY()+point.height(),
                    castSite.getZ()-dx*point.side()+dz*point.forward(),1,0,0,0,0,dust);
            }
        }
        void cue(String key,Sound fallback){
            float volume=(float)Math.clamp(getConfig().getDouble("cue-volume",.7),0d,1d);
            if(volume<=0)return;
            boolean packed=getConfig().getBoolean("custom-sfx",false);
            for(Player player:audience()){
                if(packed)player.playSound(player.getLocation(),"absolute:"+key,SoundCategory.PLAYERS,volume,1f);
                else player.playSound(player.getLocation(),fallback,SoundCategory.PLAYERS,volume,1f);
            }
        }
        List<Player> audience(){
            List<Player> all=new ArrayList<>(scores.keySet());all.add(boss);return all;
        }
        void silence(Player player){
            if(!player.isOnline()||!getConfig().getBoolean("custom-sfx",false))return;
            for(CastEffect kind:CastEffect.values())player.stopSound("absolute:"+kind.key(),SoundCategory.PLAYERS);
            for(String name:List.of("heartbeat","pulse","refusal","converge","zero","relic","seam","hollow"))
                player.stopSound("absolute:"+name,SoundCategory.PLAYERS);
        }
        void refusalTick(int elapsed){
            if(elapsed==1){
                release();endSpeed();returnExile();clearStones();clearRubble();
                attacks.clear();fields.clear();combo.cancel();shots.clear();trails.clear();
                landing=entry=exit=verdict=charge=null;linked=null;rewind=null;
                riftA=riftB=fracture=shelter=null;memory=null;timeline=new Timeline<>();
                matter.form=Matter.Form.EMPTY;marks.clear();impact=0;seamStart=orbStart=null;
                clearMonument();refuge=null;structure=brokenRoute=null;structureAxis=brokenAxis=null;horizon=null;lastSeam.clear();
                for(BlockDisplay node:nodes)if(node!=null)node.setGlowing(false);
                for(Player p:audience())p.hideBossBar(bar);
            }
            if(Finale.beat(elapsed))cue(elapsed==15?"heartbeat":"pulse",Sound.ENTITY_WARDEN_HEARTBEAT);
            if(elapsed%2!=0)return;
            Location pivot=boss.getLocation();
            for(int i=0;i<7;i++){
                double angle=i*2*Math.PI/7;
                double radius=Finale.spread(elapsed,i);
                Location point=pivot.clone().add(radius*Math.cos(angle),1.7+radius*(.4+.3*Math.sin(2*angle)),radius*Math.sin(angle));
                props.get(i).teleport(point);
                if(elapsed>=28)dot(point,true);
            }
        }
        void alignFinal(int age){
            double pull=smooth((age-700)/100d);
            double gather=smooth((age-800)/100d);
            Location centre=boss.getLocation().add(0,2.1+pull*2.2,0);
            for(int i=0;i<7;i++){
                double a=i*2*Math.PI/7+age*.035;
                double r=(1.1+pull*1.9)*(1-gather);
                Location at=centre.clone().add(r*Math.cos(a),r*.23*Math.sin(a*2)+gather*(i-3)*.52,r*Math.sin(a));
                at.setPitch(0);
                if(i==3 && zeroSwing>=0){
                    double fall=Finale.bladeDrop(age,zeroSwing);
                    at.subtract(0,3.8*fall,0);
                    at.setPitch((float)(90*fall));
                }
                Display shard=props.get(i);
                shard.teleport(at);
                if(age>=900&&i!=3)shard.setViewRange(0);
                int tint=age<870?palette[i]:0xfffaf0;
                particles++;at.getWorld().spawnParticle(Particle.DUST,at,1,0,0,0,0,new Particle.DustOptions(Color.fromRGB(tint),1.35f));
            }
            if(age==900){
                ItemDisplay blade=(ItemDisplay)props.get(3);
                ItemStack item=new ItemStack(Material.IRON_SWORD);
                if(customBlade)item.editMeta(meta->meta.setItemModel(new NamespacedKey(Absolute.this,"axiom_absolute")));
                blade.setItemStack(item);
                blade.setGlowing(true);
                blade.setInterpolationDuration(6);
                blade.setInterpolationDelay(0);
                blade.setTransformationMatrix(new org.joml.Matrix4f().scale(2f));
            }
        }
        void sound(Sound s){altar.getWorld().playSound(altar,s,.65f,1);}
        // Space uses encounter ticks exclusively. Resetting the lab discards all pending casts.
        Location landing,entry,exit;
        Player linked;
        int transit,expiry;
        Vector exitDirection;
        boolean safe(Location loc){
            World w=altar.getWorld();
            if(loc.getWorld()!=w || loc.distanceSquared(altar)>1600 || !w.getWorldBorder().isInside(loc))return false;
            for(double dx:new double[]{-.31,.31})for(double dz:new double[]{-.31,.31}){
                Location corner=loc.clone().add(dx,0,dz);
                if(!w.getWorldBorder().isInside(corner) ||
                    !w.isChunkLoaded(corner.getBlockX()>>4,corner.getBlockZ()>>4))return false;
                var feet=corner.getBlock();
                if(!Space.standable(corner.getY(),feet.getRelative(0,-1,0).getType().name(),
                        feet.getType().isAir(),feet.getRelative(0,1,0).getType().isAir()))return false;
            }
            return true;
        }
        boolean grounded(Player p){
            return near(p) && !p.isDead() && !p.isInsideVehicle() && !p.isFlying() && p.isOnGround() && safe(p.getLocation());
        }
        boolean visible(Player p){
            return scores.containsKey(p) && grounded(p) && boss.getLocation().distanceSquared(p.getLocation())<=400 &&
                    boss.hasLineOfSight(p);
        }
        void spaceCast(boolean right){
            if(rewind!=null)return;
            if(m.phase()!=Phase.ENERGY)return;
            Location o=boss.getLocation();
            Vector f=flat(o);
            if(right && !boss.isSneaking()){
                if(beginSkill(Skill.SEVER)){
                    Attack cut=new Attack(o,f,m.tick()+28,35);
                    cut.source=CastEffect.SPACE;attacks.add(cut);
                }
                return;
            }
            if(!right && boss.isSneaking()){
                if(!beginSkill(Skill.FOLD))return;
                Vector side=new Vector(f.getZ(),0,-f.getX());
                entry=o.clone().add(f.clone().multiply(4));
                exit=o.clone().add(f.clone().multiply(12)).add(side.clone().multiply(8));
                exitDirection=side.multiply(-1);
                expiry=m.tick()+160;
                boss.sendMessage("Switch to Energy and fire Lance through the near gate.");
                return;
            }
            if(landing!=null || linked!=null || !grounded(boss)){
                boss.sendMessage("Wait for transit and stand on safe flat ground.");return;
            }
            if(right){
                Entity target=boss.getTargetEntity(20);
                if(!(target instanceof Player p) || !visible(p)){
                    boss.sendMessage("Aim at a grounded, enrolled fighter within 20 blocks.");return;
                }
                if(!beginSkill(Skill.EXCHANGE))return;
                linked=p;transit=m.tick()+30;
                p.sendMessage("Exchange in 1.5s • Break line of sight or leave range.");
            }else{
                Location end=o.clone().add(f.clone().multiply(16));
                end.setX(end.getBlockX()+.5);end.setZ(end.getBlockZ()+.5);
                if(!safe(end)){boss.sendMessage("Unsafe landing. Face open ground.");return;}
                if(!beginSkill(Skill.STEP))return;
                landing=end;transit=m.tick()+12;
            }
        }
        void gate(Location c,Vector normal){
            Vector side=new Vector(normal.getZ(),0,-normal.getX());
            for(int j=0;j<24;j++){
                double a=j*Math.PI/12;
                dot(c.clone().add(side.clone().multiply(1.4*Math.cos(a))).add(0,1.5+1.5*Math.sin(a),0),j%3==0);
            }
        }
        void lance(Location o,Vector f){
            if(entry!=null && m.tick()<expiry){
                Vector v=entry.toVector().subtract(o.toVector());
                Vector normal=flat(entry);
                Vector tangent=new Vector(normal.getZ(),0,-normal.getX());
                double d=Space.gateDistance(v.dot(normal),v.dot(tangent),v.getY(),f.dot(normal),f.dot(tangent));
                if(d>=0){
                    Attack incoming=new Attack(o,f,m.tick()+22,d);
                    incoming.gateDistance=d;
                    Attack outgoing=new Attack(exit,exitDirection,m.tick()+30,24);
                    outgoing.source=CastEffect.SPACE;outgoing.incoming=incoming;
                    outgoing.redirectedLance=true;
                    attacks.add(incoming);
                    attacks.add(outgoing);
                    entry=null;exit=null;return;
                }
            }
            attacks.add(new Attack(o,f,m.tick()+22,40));
        }
        void updateSpace(int t){
            if(entry!=null){
                if(t>=expiry){entry=null;exit=null;}
                else if(t%3==0){gate(entry,flat(entry));gate(exit,exitDirection);}
            }
            if(landing==null && linked==null)return;
            if(linked!=null && !visible(linked)){
                linked=null;boss.sendMessage("Exchange interrupted.");return;
            }
            if(t<transit){
                if(t%2==0){
                    ring(boss.getLocation(),1,true);
                    ring(landing!=null?landing:linked.getLocation(),1,false);
                }
                return;
            }
            Player other=linked;
            Location destination=landing;
            linked=null;landing=null;
            if(!grounded(boss))return;
            Location start=boss.getLocation();
            if(other==null){
                if(safe(destination) && boss.teleport(destination.setDirection(start.getDirection())))
                    sound(Sound.ENTITY_ENDERMAN_TELEPORT);
                return;
            }
            Location back=other.getLocation();
            if(!other.teleport(start.clone().setDirection(back.getDirection())))return;
            if(lab!=this || !safe(back) || !boss.teleport(back.clone().setDirection(start.getDirection()))){
                if(other.isOnline() && safe(back))other.teleport(back);
                return;
            }
            sound(Sound.ENTITY_ENDERMAN_TELEPORT);
        }
        Timeline<Location> timeline=new Timeline<>();
        final Map<AbstractArrow,Vector> arrows=new HashMap<>();
        final Set<Player> frozen=new HashSet<>();
        final NamespacedKey speedKey=new NamespacedKey(Absolute.this,"temporal_speed");
        Location bubble;
        Timeline.Frame<Location> rewind;
        int rewindAt,fastUntil;
        Attack memory;
        void endSpeed(){
            var speed=boss.getAttribute(org.bukkit.attribute.Attribute.MOVEMENT_SPEED);
            if(speed!=null)speed.removeModifier(speedKey);
            fastUntil=0;
        }
        void release(){
            captured=false;
            frozen.clear();
            arrows.forEach((a,v)->{if(a.isValid()&&!a.isInBlock())a.setVelocity(v);});
            arrows.clear();
            bubble=null;
        }
        void timeCast(boolean right){
            if(m.phase()!=Phase.ENERGY)return;
            int t=m.tick();
            if(boss.isSneaking()){
                if(right){
                    var speed=boss.getAttribute(org.bukkit.attribute.Attribute.MOVEMENT_SPEED);
                    if(speed==null||!beginSkill(Skill.HASTE))return;
                    speed.addTransientModifier(new org.bukkit.attribute.AttributeModifier(speedKey,.40,
                        org.bukkit.attribute.AttributeModifier.Operation.MULTIPLY_SCALAR_1));
                    fastUntil=t+80;
                }else{
                    if(memory==null||t-memory.fire>200||boss.getLocation().distanceSquared(memory.origin)>625){
                        boss.sendMessage("Use a lane or pulse nearby within the last ten seconds.");return;
                    }
                    if(!beginSkill(Skill.ECHO))return;
                    Attack echo=new Attack(memory.origin.clone(),memory.direction==null?null:memory.direction.clone(),
                        t+30,Math.min(25,memory.range));
                    echo.source=CastEffect.TIME;echo.echo=true;
                    attacks.add(echo);
                    say("Echo • the previous attack repeats at its original position.");
                }
            }else if(right){
                var frame=timeline.back(t,this::safe);
                if(frame==null||landing!=null||linked!=null){
                    boss.sendMessage("No clear position from 3–5 seconds ago, or transit pending.");return;
                }
                if(!beginSkill(Skill.REWIND))return;
                rewind=frame;
                rewindAt=t+16;
            }else{
                if(!beginSkill(Skill.SUSPEND))return;
                timeline.suspend(t);
                bubble=boss.getLocation();
                say("Suspension • leave the 15-block ring within one second.");
            }
        }
        void tickTime(int t){
            if(t%4==0)timeline.sample(t,grounded(boss)?boss.getLocation():null,m.hp());
            if(fastUntil>0){
                if(t>=fastUntil)endSpeed();
                else dot(boss.getLocation().add(0,.6,0),true);
            }
            if(rewind!=null){
                ring(rewind.pose(),.9,true);
                if(t>=rewindAt){
                    var frame=rewind;
                    rewind=null;
                    if(safe(frame.pose()) && !boss.isInsideVehicle() && boss.teleport(frame.pose().clone()) && lab==this){
                        boss.setFallDistance(0);
                        m.restoreHp(frame.health());
                    }
                }
            }
            if(bubble==null)return;
            if(timeline.warning(t)){ring(bubble,15,false);return;}
            if(!timeline.frozen(t)){release();say("Time resumes.");return;}
            if(t%2==0)ring(bubble,15,true);
            if(!captured){
                captured=true;
                for(Player p:scores.keySet()){
                    if(grounded(p)&&p.getLocation().distanceSquared(bubble)<=225)frozen.add(p);
                }
                for(Entity e:bubble.getWorld().getNearbyEntities(bubble,15,15,15)){
                    if(arrows.size()>=32)break;
                    if(e instanceof Arrow a && !a.isInBlock() && a.getShooter() instanceof Player p &&
                            scores.containsKey(p) && a.getLocation().distanceSquared(bubble)<=225)
                        arrows.put(a,a.getVelocity());
                }
            }
            arrows.forEach((a,v)->{if(a.isValid()&&!a.isInBlock())a.setVelocity(new Vector());});
            for(Player p:frozen)dot(p.getEyeLocation().add(0,.5,0),true);
        }
        boolean captured;
        Location riftA,riftB,fracture,shelter,returnPad;
        Vector axis;
        Player exiled;
        int riftEnd,fractureAt,shelterEnd,exileEnd,shield;
        final Set<Player> crossed=new HashSet<>();
        void dimensionCast(boolean right){
            if(!realm.owns(boss.getWorld())){
                boss.sendMessage("Enter the Null Realm before starting this rehearsal.");return;
            }
            if(m.phase()!=Phase.ENERGY)return;
            if(!boss.isSneaking()){
                if(right){
                    if(!(boss.getTargetEntity(20) instanceof Player p) || !visible(p) || frozen.contains(p)){
                        boss.sendMessage("Aim at an enrolled fighter on solid ground.");return;
                    }
                    Location target=realm.at(30,-4);
                    if(!NullRealm.clear(target)||!beginSkill(Skill.EXILE))return;
                    returnPad=p.getLocation();
                    if(p.teleport(target)){
                        exiled=p;exileEnd=m.tick()+160;
                        p.sendMessage("Exile • reach the glowing ring to return early.");
                    }
                }else{
                    if(!realm.verify()||!beginSkill(Skill.RIFT))return;
                    riftA=realm.at(0,0);riftB=realm.at(0,-30);riftEnd=m.tick()+120;
                    crossed.clear();
                    say("Crouch inside either gate to cross once.");
                }
            }else if(right){
                if(!grounded(boss)||!beginSkill(Skill.SANCTUARY))return;
                shelter=boss.getLocation();shield=3;shelterEnd=m.tick()+100;
                say("Sanctuary • land three hits to shatter the ward.");
            }else{
                if(!beginSkill(Skill.FRACTURE))return;
                fracture=boss.getLocation();axis=flat(fracture);fractureAt=m.tick();
                say("Fracture • leave the marked lanes before each flash.");
            }
        }
        void returnExile(){
            Player p=exiled;
            exiled=null;
            if(p!=null && p.isOnline() && realm.owns(p.getWorld()) && !p.isDead()){
                Location dest=NullRealm.clear(returnPad)?returnPad:realm.at(0,0);
                if(NullRealm.clear(dest)&&p.teleport(dest))p.setFallDistance(0);
                else p.sendMessage("Return blocked. Use /absolute realm exit.");
            }
        }
        boolean absorb(){
            if(shelter==null||boss.getLocation().distanceSquared(shelter)>9)return false;
            sound(Sound.BLOCK_AMETHYST_BLOCK_BREAK);
            if(--shield==0)shelter=null;
            return true;
        }
        void tickRealm(int t){
            if(exiled!=null){
                Location loc=exiled.getLocation();
                if(!scores.containsKey(exiled)||t>=exileEnd||RealmLayout.goal(loc.getX(),loc.getZ()))returnExile();
                else if(t%3==0)ring(realm.at(30,4),1.25,true);
            }
            if(riftA!=null && t>=riftEnd)riftA=null;
            if(riftA!=null && t%3==0){
                gate(riftA,new Vector(0,0,1));gate(riftB,new Vector(0,0,1));
                List<Player> travellers=new ArrayList<>(scores.keySet());
                travellers.add(boss);
                for(Player p:travellers){
                    if(!p.isSneaking()||p==exiled||crossed.contains(p)||!grounded(p)||frozen.contains(p))continue;
                    Location l=p.getLocation();
                    Location dest=l.distanceSquared(riftA)<2?riftB:l.distanceSquared(riftB)<2?riftA:null;
                    if(dest!=null&&NullRealm.clear(dest)&&p.teleport(dest.clone().setDirection(l.getDirection())))crossed.add(p);
                }
            }
            if(shelter!=null && t>=shelterEnd)shelter=null;
            if(shelter!=null && t%3==0){
                ring(shelter,3,false);
                for(int i=0;i<shield;i++){
                    double a=t*.05+i*2*Math.PI/3;
                    ring(shelter.clone().add(2.6*Math.cos(a),1,2.6*Math.sin(a)),.32,true);
                }
            }
            if(fracture==null)return;
            int age=t-fractureAt,wave=age/24;
            boolean flash=age%24==23;
            if(age%4==0||flash){
                Vector side=new Vector(axis.getZ(),0,-axis.getX());
                for(int x=-8;x<=8;x+=4)if(RealmLayout.hazardous(x,wave))
                    for(int z=0;z<=22;z+=2)for(double edge:new double[]{-1.9,0,1.9})
                        dot(fracture.clone().add(axis.clone().multiply(z)).add(side.clone().multiply(x+edge)).add(0,.2,0),flash);
                if(flash)for(Player p:scores.keySet()){
                    Vector v=p.getLocation().subtract(fracture).toVector();
                    if(p!=exiled && Math.abs(v.getY())<2 && v.dot(axis)>=0 && v.dot(axis)<=22 &&
                        RealmLayout.hazardous(v.dot(side),wave))score(p,5,CastEffect.DIMENSIONS);
                }
            }
            if(age>=71)fracture=null;
        }
        final String[] labels={"Energy","Gravity","Matter","Space","Time","Dimensions","Causality","Mobility","Absolute Zero"};
        final String[] icons={"blaze_powder","heavy_core","amethyst_shard","ender_pearl","clock","ender_eye","echo_shard","feather","nether_star"};
        final int originalSlot;
        final Combo.Window combo=new Combo.Window();
        int verdictAt;
        Location verdict,charge;
        boolean strikeCued;
        int zeroSwing=-1;
        final Set<UUID> resolved=new HashSet<>();
        void installControls(){
            for(int i=0;i<9;i++){
                final int slot=i;
                ItemStack item=new ItemStack(Material.IRON_SWORD);
                item.editMeta(meta->{
                    meta.displayName(Component.text("Axiom • "+labels[slot]));
                    meta.setUnbreakable(true);
                    meta.setItemModel(NamespacedKey.minecraft(icons[slot]));
                    meta.getPersistentDataContainer().set(tag,PersistentDataType.STRING,id);
                });
                boss.getInventory().setItem(i,item);
            }
            boss.getInventory().setHeldItemSlot(0);

        }
        final Map<Player,Timeline<Location>> trails=new HashMap<>();
        final List<Location> marks=new ArrayList<>();
        Location seamStart,orbStart;
        Vector seamAxis;
        int impact;
        Stability.Stage previous=Stability.Stage.ASCENDED;
        int worst;
        void transition(){
            Stability.Stage current=m.stability.stage();
            if(previous==current)return;
            if(current.ordinal()>previous.ordinal()){
                if(worst<1)say("Aethros • You have demonstrated your authority.");
                if(worst<3&&current.ordinal()>=3)say("Aethros • You have nothing left to prove. Surrender the blade.");
                if(worst<4&&current.ordinal()>=4)say("Aethros • So you have chosen the same ending.");
                if(!m.finale.active())sound(Sound.BLOCK_GLASS_BREAK);
            }
            worst=Math.max(worst,current.ordinal());previous=current;
        }
        Location brokenRoute,structure;
        Vector brokenAxis,structureAxis;
        Refuge refuge;
        void beginStructure(Combo recipe,int now,Location origin,Vector aim){
            refuge=new Refuge(recipe,now);
            structureAxis=aim.clone();
            structure=origin.clone().add(aim.clone().multiply(8));
            switch(recipe){
                case REBUILD -> {
                    structure=brokenRoute==null?origin:brokenRoute;
                    if(brokenAxis!=null)structureAxis=brokenAxis;
                    if(brokenRoute!=null)reconstruct(now);
                    brokenRoute=null;brokenAxis=null;
                    say("Perfect Reconstruction • the repaired white path shields fighters for eight seconds.");
                }
                case MONUMENT -> {
                    raiseMonument(now);
                    say("Forgotten Monument • enter the ring when the countdown says Shelter.");
                }
                case PRISON -> say("Prison of Infinity • sneak to resist. Strike a white exit twice and run through it.");
                default -> throw new IllegalArgumentException();
            }
        }
        boolean sheltered(Player p){
            if(refuge==null||structure.getWorld()!=p.getWorld())return false;
            Vector d=p.getLocation().toVector().subtract(structure.toVector());
            return refuge.protects(m.tick(),d.dot(structureAxis),
                d.getX()*structureAxis.getZ()-d.getZ()*structureAxis.getX(),d.getY());
        }
        Location exitPoint(int i){
            return structure.clone().add(structureAxis.clone().multiply(i==0?-5:5)).add(0,1.3,0);
        }
        boolean strikeExit(Player p){
            if(refuge==null||refuge.type!=Combo.PRISON||!refuge.active(m.tick()))return false;
            Location eye=p.getEyeLocation();
            for(int i=0;i<2;i++){
                Vector v=exitPoint(i).toVector().subtract(eye.toVector());
                double range=v.length(),along=v.dot(eye.getDirection());
                if(range>4||along<0||range*range-along*along>.81||refuge.open(i))continue;
                if(range>.01&&p.getWorld().rayTraceBlocks(eye,eye.getDirection(),range)!=null)continue;
                if(refuge.strike(m.tick(),i)){
                    sound(Sound.BLOCK_AMETHYST_BLOCK_BREAK);
                    if(refuge.open(i))say("Exit broken • follow the white lane.");
                    else p.sendMessage("One more strike.");
                }
                return true;
            }
            return false;
        }
        final List<BlockDisplay> masonry=new ArrayList<>();
        TextDisplay countdown;
        int monumentStart;
        void clearMonument(){
            masonry.forEach(Display::remove);
            masonry.clear();
            if(countdown!=null){countdown.remove();countdown=null;}
        }
        void raiseMonument(int now){
            clearMonument();
            monumentStart=now;
            for(int i=0;i<MonumentMotion.PIECES;i++){
                Material tile=switch(i%3){
                    case 0 -> Material.CHISELED_POLISHED_BLACKSTONE;
                    case 1 -> Material.POLISHED_DEEPSLATE;
                    default -> Material.OCHRE_FROGLIGHT;
                };
                masonry.add(structure.getWorld().spawn(structure,BlockDisplay.class,d->{
                    d.setPersistent(false);d.setBlock(tileData(tile));
                    d.setBrightness(new Display.Brightness(tile==Material.OCHRE_FROGLIGHT?15:10,0));
                    d.setDisplayWidth(14);d.setDisplayHeight(6);
                }));
            }
            countdown=structure.getWorld().spawn(structure.clone().add(0,3.7,0),TextDisplay.class,d->{
                d.setPersistent(false);d.setBillboard(Display.Billboard.CENTER);
                d.setShadowed(true);d.text(Component.text(MonumentMotion.label(0)));
            });
            animateMonument(now);
        }
        void animateMonument(int now){
            if(masonry.isEmpty())return;
            int age=now-monumentStart;
            if(age>=MonumentMotion.END){clearMonument();return;}
            if(age>=200 && countdown!=null){
                countdown.remove();countdown=null;
                sound(Sound.BLOCK_DEEPSLATE_BREAK);
            }
            if(countdown!=null && age%20==0){
                countdown.text(Component.text(MonumentMotion.label(age)).color(net.kyori.adventure.text.format.TextColor.color(age<40?0xDAB8FF:age>=140?0xFFD078:0xADFFDF)));
                if(age==40)sound(Sound.BLOCK_AMETHYST_BLOCK_CHIME);
            }
            if(age%2!=0 || (age>40 && age<=200))return;
            for(int i=0;i<masonry.size();i++){
                var pose=MonumentMotion.pose(age,i);
                BlockDisplay d=masonry.get(i);
                float width=i%3==1?.65f:.92f;
                d.setInterpolationDuration(age==0?0:2);
                d.setTransformationMatrix(new org.joml.Matrix4f()
                    .translate((float)pose.x(),(float)pose.y(),(float)pose.z())
                    .rotateY((float)(-(i/3)*Math.PI/3)).rotateZ((float)pose.roll())
                    .scale((float)pose.scale()).scale(width,1,width).translate(-.5f,-.5f,-.5f));
                d.setInterpolationDelay(0);
            }
        }
        void structureTick(int t){
            animateMonument(t);
            if(refuge==null)return;
            int left=refuge.remaining(t);
            if(left==0){
                say("Structure faded.");refuge=null;structure=null;structureAxis=null;return;
            }
            boolean active=refuge.active(t);
            if(left==160||left==60||left==20)say(refuge.type+" • "+left/20+"s remaining");
            if(t%4==0){
                Vector side=new Vector(structureAxis.getZ(),0,-structureAxis.getX());
                double progress=smooth((t-refuge.start)/40d);
                if(refuge.type==Combo.REBUILD){
                    for(int i=24;i>=24*(1-progress);i--){
                        Location point=structure.clone().add(structureAxis.clone().multiply(i));
                        for(int j=-2;j<=2;j+=2)dot(point.clone().add(side.clone().multiply(j)).add(0,.2,0),active);
                    }
                }else if(refuge.type==Combo.MONUMENT){
                    ring(structure,3,active);
                }else{
                    ring(structure,6,false);
                    for(int i=0;i<2;i++){
                        Location gate=exitPoint(i);
                        if(refuge.open(i)){
                            for(int j=1;j<=7;j++)dot(structure.clone().add(structureAxis.clone().multiply(i==0?-j:j)).add(0,.2,0),true);
                        }else for(int j=0;j<18;j++){
                            double a=j*Math.PI/9;
                            dot(gate.clone().add(side.clone().multiply(.85*Math.cos(a))).add(0,.85*Math.sin(a),0),true);
                        }
                    }
                }
            }
            if(refuge.type!=Combo.PRISON||!active)return;
            for(Player p:scores.keySet()){
                Location loc=p.getLocation();
                Vector d=loc.toVector().subtract(structure.toVector());
                if(!refuge.captures(t,d.dot(structureAxis),d.getX()*structureAxis.getZ()-d.getZ()*structureAxis.getX(),d.getY()))continue;
                if(left==1)score(p,8,CastEffect.GRAVITY);
                if(p.isSneaking()||p.isFlying()||p.isInsideVehicle()||!p.isOnGround()||frozen.contains(p))continue;
                d.setY(0);
                if(d.lengthSquared()<1)continue;
                Vector inward=d.normalize().multiply(-1);
                Location next=loc.clone().add(inward);
                if(next.isChunkLoaded()&&next.getBlock().isPassable()&&next.clone().add(0,1,0).getBlock().isPassable()
                    &&next.clone().subtract(0,.2,0).getBlock().getType().isSolid())
                    p.setVelocity(inward.multiply(.12).setY(p.getVelocity().getY()));
            }
        }
        Horizon horizon;
        Location horizonOrigin;
        Vector horizonAxis;
        int horizonStart;
        void horizonTick(int t){
            if(horizon==null)return;
            int age=t-horizonStart;
            if(age>Horizon.END){horizon=null;return;}
            double gap=Horizon.gap(age),radius=Horizon.radius(age);
            if(age==Horizon.WARNING)sound(Sound.BLOCK_RESPAWN_ANCHOR_CHARGE);
            if(age%2==0){
                double heading=Math.atan2(horizonAxis.getX(),horizonAxis.getZ());
                int n=age<Horizon.WARNING?24:Math.max(16,(int)Math.ceil(radius*3));
                for(int i=0;i<=n;i++){
                    double a=heading+gap+Horizon.HALF_GAP+Math.PI*1.5*i/n;
                    double r=age<Horizon.WARNING?2+2*(1-smooth(age/(double)Horizon.WARNING)):radius;
                    dot(horizonOrigin.clone().add(r*Math.sin(a),.35+.18*Math.cos(a*3-age*.25),r*Math.cos(a)),age>=Horizon.WARNING);
                }
                for(int sign:new int[]{-1,1}){
                    double a=heading+gap+sign*Horizon.HALF_GAP;
                    for(int j=2;j<=16;j+=2){
                        Location at=horizonOrigin.clone().add(j*Math.sin(a),.15,j*Math.cos(a));
                        particles++;at.getWorld().spawnParticle(Particle.DUST,at,1,0,0,0,0,ink[2]);
                    }
                }
                for(int j=0;j<7;j++){
                    double a=j*2*Math.PI/7+age*.18,r=.7+.2*Math.cos(age*.22);
                    Location at=horizonOrigin.clone().add(r*Math.sin(a),.9+.45*Math.cos(2*a),r*Math.cos(a));
                    particles++;at.getWorld().spawnParticle(Particle.DUST,at,1,0,0,0,0,ink[1]);
                }
            }
            if(age<Horizon.WARNING)return;
            for(Player p:List.copyOf(scores.keySet())){
                Vector v=p.getLocation().subtract(horizonOrigin).toVector();
                double side=v.getX()*horizonAxis.getZ()-v.getZ()*horizonAxis.getX();
                if(!Horizon.dangerous(age,v.dot(horizonAxis),side,v.getY()))continue;
                double length=v.length();
                if(clearDistance(horizonOrigin,v.normalize(),length)>=length && horizon.first(p.getUniqueId()))
                    score(p,6,CastEffect.GRAVITY);
            }
        }
        void hazardTick(int t){
            horizonTick(t);
            structureTick(t);
            if(t%5==0)for(Player p:scores.keySet())
                trails.computeIfAbsent(p,k->new Timeline<>()).sample(t,p.getLocation(),0);
            if(impact==0)return;
            if(orbStart!=null && impact-t==Collapse.FLIGHT){
                say("Celestial Collapse • target locked. Leave the five-block ring!");
                sound(Sound.BLOCK_BEACON_POWER_SELECT);
            }
            if(t%4==0){
                for(Location point:marks)ring(point,orbStart==null?3:Collapse.RADIUS,false);
                if(orbStart!=null){
                    int age=Collapse.TOTAL-(impact-t);
                    Location centre=collapseCentre(age);
                    for(int i=0;i<Debris.CAP;i++){
                        var v=Collapse.shell(age,i);
                        dot(centre.clone().add(v.x(),v.y(),v.z()),i%3==0);
                    }
                }
                if(seamStart!=null){
                    Vector side=new Vector(seamAxis.getZ(),0,-seamAxis.getX());
                    for(int i=0;i<=24;i++){
                        Location line=seamStart.clone().add(seamAxis.clone().multiply(i));
                        boolean bridge=!Hazards.seam(i,0,0);
                        for(int j=-2;j<=2;j+=2)dot(line.clone().add(side.clone().multiply(j)).add(0,.2,0),bridge);
                    }
                }
            }
            if(t<impact)return;
            if(seamStart!=null)burst(t,seamStart,seamAxis);
            else if(orbStart!=null)burst(t,marks.getFirst(),null);
            for(Player p:scores.keySet()){
                Location loc=p.getLocation();
                if(seamStart!=null){
                    Vector d=loc.toVector().subtract(seamStart.toVector());
                    if(Hazards.seam(d.dot(seamAxis),d.getX()*seamAxis.getZ()-d.getZ()*seamAxis.getX(),d.getY()))score(p,8,CastEffect.MATTER);
                }
                for(Location point:marks){
                    Vector d=loc.toVector().subtract(point.toVector());
                    if(Hazards.zone(d.getX(),d.getY(),d.getZ(),orbStart==null?3:Collapse.RADIUS)){
                        score(p,orbStart==null?7:10,orbStart==null?CastEffect.TIME:CastEffect.GRAVITY);break;
                    }
                }
            }
            sound(Sound.ENTITY_GENERIC_EXPLODE);
            if(seamStart!=null){brokenRoute=seamStart.clone();brokenAxis=seamAxis.clone();}
            marks.clear();seamStart=orbStart=null;impact=0;
        }
        boolean permitted(){
            if(m.stability.permitsCombo(m.finale.active()))return true;
            combo.cancel();boss.sendMessage("Stability at 1%. Use basic attacks until recovery.");return false;
        }
        void prime(){
            if(!permitted())return;
            int slot=school(),now=m.tick();
            if(combo.armed(now)){combo.cancel();boss.sendMessage("Combination cancelled.");return;}
            if(combo.left(now)>0){boss.sendMessage("Combination ready in "+((combo.left(now)+19)/20)+"s");return;}
            if(slot<8&&!m.unlocked(slot)){boss.sendMessage(lockHint(slot));return;}
            StringJoiner targets=new StringJoiner(" / ");
            for(int i=0;i<7;i++)if(m.unlocked(i)&&Combo.pair(slot,i)!=null)targets.add((i+1)+" "+labels[i]);
            if(targets.length()==0||!combo.arm(slot,now)){boss.sendMessage("No unlocked combination for this slot.");return;}
            boss.sendMessage("Choose "+targets+" and click within three seconds. F cancels.");
        }
        void combine(){
            int now=m.tick();
            if(!permitted())return;
            Combo recipe=combo.commit(school(),now,memory!=null&&now-memory.fire<=200);
            if(recipe==null){boss.sendMessage("Invalid pair or missing recent attack. No cooldown spent.");return;}
            Location origin=boss.getLocation();
            Vector aim=flat(origin),side=new Vector(aim.getZ(),0,-aim.getX());
            Set<Player> shared=new HashSet<>();
            if(!m.finale.active())m.stability.spend(18,now);
            switch(recipe){
                case PRISON, REBUILD, MONUMENT -> beginStructure(recipe,now,origin,aim);
                case COLLAPSE -> {
                    orbStart=origin;
                    redirected=false;
                    marks.add(origin.clone().add(aim.clone().multiply(Collapse.RANGE)));
                    impact=now+Collapse.TOTAL;
                    burst(now,orbStart,null);
                    say("Celestial Collapse • watch the moving target.");
                    boss.sendMessage("Right-click once in slot 2 or 3 to redirect before launch.");
                }
                case SEAM -> {
                    seamStart=origin;seamAxis=aim;impact=now+50;
                    say("World Fracture • cross on the white bridge or leave the seam.");
                }
                case DISPLACEMENT -> {
                    for(Player player:scores.keySet()){
                        Timeline<Location> trail=trails.get(player);
                        var past=trail==null?null:trail.back(now,x->true);
                        if(past!=null)marks.add(past.pose());
                        if(marks.size()==6)break;
                    }
                    if(marks.isEmpty())marks.add(origin.clone().add(aim.clone().multiply(8)));
                    impact=now+60;
                    say("Temporal Displacement • leave the marked echoes.");
                }
                case HORIZON -> {
                    horizon=new Horizon();horizonOrigin=origin;horizonAxis=aim;horizonStart=now;
                    say("Event Horizon • follow the gap between the green rays or get beyond 16 blocks.");
                }
                case SEVERANCE -> {
                    Location far=origin.clone().add(aim.clone().multiply(12)).add(side.clone().multiply(5));
                    Attack first=new Attack(origin,aim,now+32,8);
                    Attack last=new Attack(far,aim,now+48,22);
                    first.source=last.source=CastEffect.SPACE;first.portal=last.portal=first.comboCast=last.comboCast=true;
                    first.hit=last.hit=shared;
                    attacks.add(first);attacks.add(last);
                    say("Reality Severance • leave both linked lanes.");
                }
                case RUPTURE -> {
                    for(int i=0;i<Rupture.LANES;i++){
                        Location start=origin.clone().add(side.clone().multiply(Rupture.offset(i)));
                        Attack beam=new Attack(start,aim,now+Rupture.delay(i),Rupture.RANGE);
                        beam.source=CastEffect.DIMENSIONS;beam.rift=i;beam.comboCast=true;
                        attacks.add(beam);
                    }
                    say("Astral Rupture • count the marks above each rift. Dodge 1, then 2, then 3.");
                }
                case PARADOX -> {
                    Attack replay=new Attack(memory.origin.clone(),memory.direction==null?null:memory.direction.clone(),now+40,memory.range);
                    replay.source=CastEffect.TIME;replay.comboCast=true;replay.echo=true;attacks.add(replay);
                    say(memory.direction==null?"Paradox • jump the returning pulse.":"Paradox • leave the original lane.");
                }
            }
            signal(CastEffect.values()[school()]);
        }
        void causality(boolean right){
            int t=m.tick();
            if(!boss.isSneaking()){
                if(!right){boss.sendMessage("Outcome Rejected activates automatically at zero HP.");return;}
                if(m.finale.active() || !beginSkill(Skill.DEFER))return;
                m.finale.defer(t);charge=boss.getLocation();
                say("Deferred Consequence • incoming hits charge the marked counter.");
            }else if(right){
                if(!beginSkill(Skill.VERDICT))return;
                Location eye=boss.getEyeLocation();
                var ray=eye.getWorld().rayTraceBlocks(eye,eye.getDirection(),32);
                verdict=ray==null?boss.getLocation().add(flat(eye).multiply(12)):ray.getHitPosition().toLocation(eye.getWorld());
                verdictAt=t+50;
            }else{
                if(memory==null||t-memory.fire>200){boss.sendMessage("Fire a lane or pulse first.");return;}
                if(!beginSkill(Skill.CAUSAL))return;
                Attack a=new Attack(boss.getLocation(),memory.direction==null?null:flat(boss.getLocation()),t+24,Math.min(20,memory.range));
                a.source=CastEffect.CAUSALITY;a.echo=true;attacks.add(a);
            }
        }
        void fateTick(int t){
            if(verdict!=null){
                if(t%2==0)ring(verdict,3,true);
                if(t>=verdictAt){
                    for(Player p:scores.keySet())if(p.getLocation().distanceSquared(verdict)<=10)score(p,9,CastEffect.CAUSALITY);
                    verdict=null;
                }
            }
            if(charge!=null){
                if(m.finale.active()){charge=null;return;}
                if(t%3==0)ring(charge,1,false);
                int amount=m.finale.discharge(t);
                if(amount>=0){
                    if(amount>0){
                        Attack a=new Attack(charge,flat(charge),t+24,24);
                        a.source=CastEffect.CAUSALITY;a.damage=amount;attacks.add(a);
                    }
                    charge=null;
                }
            }
        }
        boolean finishTick(int t){
            Finale f=m.finale;
            if(!f.active())return false;
            int age=f.age(t);
            if(f.intro(t)){impacts.clear();refusalTick(f.elapsed(t));return true;}
            if(f.elapsed(t)==Finale.INTRO){
                bar.color(BossBar.Color.PURPLE);
                for(Player p:audience())p.showBossBar(bar);
                var refusal=net.kyori.adventure.title.Title.title(Component.text("OUTCOME REJECTED"),Component.text("The Absolute refuses to die."));
                boss.showTitle(refusal);scores.keySet().forEach(p->p.showTitle(refusal));
                say("OUTCOME REJECTED • Survive 60 seconds");
                cue("refusal",Sound.BLOCK_END_PORTAL_SPAWN);
            }
            bar.name(Component.text("SURVIVE • "+f.seconds(t)+"s • Stability "+m.stability.value()+"%"));
            bar.progress(Math.clamp((1200-age)/1200f,0f,1f));
            if(!f.locked(t))return false;
            if(age==700){
                release();endSpeed();returnExile();clearStones();
                clearRubble();attacks.clear();fields.clear();combo.cancel();marks.clear();trails.clear();impact=0;
                clearMonument();refuge=null;structure=brokenRoute=null;structureAxis=brokenAxis=null;horizon=null;lastSeam.clear();
                seamStart=orbStart=null;
                say(realm.owns(altar.getWorld())?"Absolute Zero • shelter in any white island ring.":"Absolute Zero • return to the white ring at the altar.");
                boss.getInventory().setHeldItemSlot(8);bladeTick(t);
            }
            if(age==Finale.SWING){
                boss.getInventory().setHeldItemSlot(8);
                boss.sendActionBar(Component.text("Swing now • Absolute Zero"));
            }
            if(age==Finale.AUTO && zeroSwing<0)zeroSwing=age;
            if(age%5==0){
                boolean inRealm=realm.owns(altar.getWorld());
                for(Player fighter:scores.keySet()){
                    if(resolved.contains(fighter.getUniqueId()))continue;
                    Location offset=fighter.getLocation().subtract(altar);
                    String guide=Finale.guide(offset.getX(),offset.getY(),offset.getZ(),offset.getYaw(),inRealm);
                    String time=age<Finale.IMPACT?" • Wave in "+((Finale.IMPACT-age+19)/20)+"s":" • Wave moving";
                    fighter.sendActionBar(Component.text(guide+time).color(guide.startsWith("Sheltered")?
                        net.kyori.adventure.text.format.NamedTextColor.GREEN:net.kyori.adventure.text.format.NamedTextColor.YELLOW));
                }
            }
            if(age==866)cue("converge",Sound.BLOCK_BEACON_ACTIVATE);
            if((age%2==0||age>=Finale.SWING)&&!f.strike(t))alignFinal(age);
            if(realm.owns(altar.getWorld())){
                int[] pad=Journey.SHELTERS[age%Journey.SHELTERS.length];
                ring(realm.at(pad[0],pad[1]),4,true);
            }else if(t%5==0)ring(altar,4,true);
            if(f.strike(t) && !f.complete(t)){
                if(age==Finale.IMPACT){
                    for(int i=0;i<7;i++)props.get(i).remove();
                    cue("zero",Sound.ENTITY_GENERIC_EXPLODE);
                }
                double radius=f.radius(t);
                ring(altar,radius,false);
                for(Player p:scores.keySet()){
                    Vector v=p.getLocation().subtract(altar).toVector();
                    if(Math.hypot(v.getX(),v.getZ())>radius || !resolved.add(p.getUniqueId()))continue;
                    if((realm.owns(altar.getWorld())?Journey.protectedAt(v.getX(),v.getY(),v.getZ()):Finale.protectedAt(v.getX(),v.getY(),v.getZ()))){
                        zeroSurvivors.add(p.getUniqueId());
                        p.sendMessage("Sheltered • Absolute Zero survived");
                    }
                    else score(p,20);
                }
            }
            return true;
        }
        int lastLeft=-1,lastRight=-1;
        void cast(boolean right){
            if(paused()||m.finale.intro(m.tick())||m.phase()!=Phase.ENERGY)return;
            int school=school();
            int t=m.tick();
            // Entity interaction and its fallback click may arrive together.
            if(t==(right?lastRight:lastLeft))return;
            if(right)lastRight=t;else lastLeft=t;
            if(right && (school==1 || school==2) && orbStart!=null && impact-t>Collapse.FLIGHT){
                if(Collapse.canRedirect(impact-t,redirected)){
                    marks.set(0,orbStart.clone().add(flat(boss.getLocation()).multiply(Collapse.RANGE)));
                    redirected=true;
                    say("Collapse redirected • leave the new ring!");
                    ring(marks.getFirst(),Collapse.RADIUS,false);
                }
                return;
            }
            if(school==8){
                int age=m.finale.age(t);
                if(age>=Finale.SWING && age<Finale.IMPACT){
                    if(!right && zeroSwing<0){
                        zeroSwing=age;
                        boss.sendActionBar(Component.text("Absolute Zero • released"));
                    }
                    return;
                }
                if(m.finale.locked(t)&&!m.finale.strike(t)&&!strikeCued){
                    strikeCued=true;if(!getConfig().getBoolean("custom-sfx",false))sound(Sound.BLOCK_BEACON_ACTIVATE);
                    say("Absolute Zero • take shelter inside a white ring!");
                }else boss.sendMessage("Strike cue available once between 25s and 7s remaining.");
                return;
            }
            if(m.finale.locked(t))return;
            if(!m.unlocked(school)){combo.cancel();boss.sendMessage(lockHint(school));return;}
            if(combo.armed(t)){combine();return;}
            combo.cancel();
            if(school==7){if(!boss.isSneaking())spaceCast(false);return;}
            if(school==6){causality(right);return;}
            if(school==5){dimensionCast(right);return;}
            if(school==4){timeCast(right);return;}
            if(school==3){spaceCast(right);return;}
            Skill skill=boss.isSneaking()?(right?Skill.REFLECTION:Skill.DOMINION):(right?Skill.PULSE:Skill.LANCE);
            if(school==1) skill=boss.isSneaking()?(right?Skill.BARRIER:Skill.SINGULARITY):(right?Skill.REVERSE:Skill.PULL);
            if(school==2){
                matterCast(boss.isSneaking()?(right?Skill.BASTION:Skill.RECALL):(right?Skill.ARSENAL:Skill.DISASSEMBLE));
                return;
            }
            if(!beginSkill(skill))return;
            if(school==1){
                if(skill!=Skill.BARRIER)fields.add(new Field(skill));
                return;
            }
            Location origin=boss.getLocation();
            if(skill==Skill.REFLECTION)return;
            if(skill==Skill.PULSE)attacks.add(new Attack(origin,null,m.tick()+16,12));
            else if(skill==Skill.LANCE)lance(origin,flat(origin));
            else for(int i=-1;i<=1;i++)attacks.add(new Attack(origin,flat(origin).rotateAroundY(i*.36),m.tick()+22+10*(i+1),22));
        }
        // Fixed origin and warning window so turning after a cast cannot move its hit area.
        final class Field {
            final Skill skill;
            final Location center=boss.getLocation();
            final int fire, duration;
            final double radius;
            Field(Skill skill){
                this.skill=skill;
                boolean lift=skill==Skill.REVERSE, well=skill==Skill.SINGULARITY;
                fire=m.tick()+(well?32:20);
                duration=lift?1:well?48:22;
                radius=lift?16:well?10:7;
                if(!lift){
                    Vector aim=boss.getEyeLocation().getDirection();
                    double range=well?30:25;
                    double reach=aim.getY()<-.05?Math.min(range,boss.getEyeHeight()/-aim.getY()):range;
                    center.add(aim.multiply(reach).setY(0));
                }
            }
            boolean step(int tick){
                int age=tick-fire;
                boolean last=age==duration-1;
                if(age%3==0 || last){
                    ring(center,radius,age>=0);
                    if(skill!=Skill.REVERSE){
                        double r=radius*(1-smooth((double)age/duration));
                        for(int i=0;i<18;i++){
                            double a=i*Math.PI/9+age*.19;
                            dot(center.clone().add(Math.cos(a)*r*.65,1+.6*Math.sin(a*2),Math.sin(a)*r*.65),true);
                        }
                    }
                }
                if(age<0)return false;
                if(age==0)center.getWorld().playSound(center,Sound.BLOCK_BEACON_POWER_SELECT,.7f,.6f);
                for(Player p:scores.keySet()){
                    Location loc=p.getLocation();
                    Vector delta=center.toVector().subtract(loc.toVector());
                    if(Math.abs(delta.getY())>2 || p.isFlying() || p.isInsideVehicle() || p.isDead())continue;
                    double distance=delta.setY(0).length();
                    if(distance>radius)continue;
                    if(skill==Skill.REVERSE){
                        if(p.isOnGround() && loc.clone().add(0,3,0).getBlock().isPassable())
                            p.setVelocity(new Vector(0,.56,0));
                        continue;
                    }
                    if(last && skill==Skill.SINGULARITY && distance<=3)score(p,8,CastEffect.GRAVITY);
                    double speed=force(distance,radius);
                    if(speed==0 || p.isSneaking())continue;
                    Vector movement=delta.normalize().multiply(speed);
                    Location next=loc.clone().add(movement.clone().normalize().multiply(.9));
                    if(next.getBlock().isPassable() && next.clone().add(0,1,0).getBlock().isPassable()
                            && next.clone().subtract(0,.2,0).getBlock().getType().isSolid())
                        p.setVelocity(movement.setY(p.getVelocity().getY()));
                }
                return last;
            }
        }
        final Matter matter=new Matter();
        final List<BlockDisplay> stones=new ArrayList<>();
        final List<Location> homes=new ArrayList<>(),starts=new ArrayList<>();
        final Set<Player> struck=new HashSet<>();
        Location anchor;
        Vector facing;
        void capture(){
            starts.clear();
            for(BlockDisplay block:stones)starts.add(block.getLocation().add(.5,.5,.5));
        }
        void clearStones(){
            stones.forEach(Entity::remove);
            stones.clear();homes.clear();starts.clear();struck.clear();
        }
        void matterCast(Skill skill){
            if(!matter.cast(m,skill)){
                boss.sendMessage("Matter • "+matter.form+" | "+skill+" cooldown "+(m.remaining(skill)+19)/20+"s");
                return;
            }
            signal(CastEffect.of(skill));
            if(skill==Skill.DISASSEMBLE){
                Location center=boss.getLocation().add(flat(boss.getLocation()).multiply(4));
                for(int i=0;i<9;i++){
                    Location home=center.clone().add(i%3-1,-.5,i/3-1);
                    home.setPitch(0);home.setYaw(0);
                    homes.add(home);
                    stones.add(home.getWorld().spawn(home.clone().subtract(.5,.5,.5),BlockDisplay.class,b->{
                        b.setPersistent(false);
                        b.setTeleportDuration(1);
                        b.setBlock((home.getX()==center.getX() && home.getZ()==center.getZ()?Material.AMETHYST_BLOCK:Material.POLISHED_DEEPSLATE).createBlockData());
                    }));
                }
            }
            capture();
            if(skill==Skill.RECALL)return;
            anchor=boss.getLocation();
            facing=flat(anchor);
            struck.clear();
        }
        Location formation(double side,double height,double depth){
            Vector lateral=new Vector(facing.getZ(),0,-facing.getX());
            return anchor.clone().add(facing.clone().multiply(depth)).add(lateral.multiply(side)).add(0,height,0);
        }
        boolean wallBlocks(Player shooter){
            if(matter.form!=Matter.Form.WALL)return false;
            Vector from=shooter.getEyeLocation().toVector();
            Vector ray=boss.getEyeLocation().toVector().subtract(from);
            double length=ray.length();
            if(length<.01)return false;
            ray.normalize();
            for(BlockDisplay d:stones){
                Location base=d.getLocation();
                if(org.bukkit.util.BoundingBox.of(base,base.clone().add(1,1,1)).rayTrace(from,ray,length)!=null
                        && matter.block(m.tick())){
                    sound(Sound.BLOCK_STONE_BREAK);
                    return true;
                }
            }
            return false;
        }
        void updateStones(int t){
            Matter.Form before=matter.form;
            matter.advance(t);
            if(matter.form==Matter.Form.EMPTY){
                if(!stones.isEmpty())clearStones();
                return;
            }
            if(before!=matter.form && matter.form==Matter.Form.RETURN)capture();
            int a=matter.age(t);
            for(int i=0;i<stones.size();i++){
                BlockDisplay b=stones.get(i);
                Location dest;
                double blend=1;
                switch(matter.form){
                    case RISING, READY -> {
                        double theta=i*2*Math.PI/9+t*.045;
                        dest=formation(2.7*Math.cos(theta),2.4+.7*Math.sin(2*theta),2.7*Math.sin(theta));
                        if(matter.form==Matter.Form.RISING)blend=smooth(a/24d);
                    }
                    case WALL -> {
                        dest=formation(i%3-1,.5+i/3,3);
                        blend=smooth(a/12d);
                    }
                    case VOLLEY -> {
                        double distance=Matter.travel(a,i);
                        Vector dir=facing.clone().rotateAroundY((i-4)*.095);
                        dest=formation(0,1,0).add(dir.clone().multiply(distance));
                        blend=smooth(a/16d);
                        if(a<18+i*2 && a%4==0){
                            for(int j=2;j<=32;j+=2)dot(formation(0,.15,0).add(dir.clone().multiply(j)),false);
                        }
                        if(distance>0 && a<=50+i*2){
                            Vector start=dest.toVector().subtract(dir);
                            for(Player p:scores.keySet()){
                                if(!struck.contains(p) && p.getBoundingBox().expand(.5).rayTrace(start,dir,1)!=null){
                                    struck.add(p);score(p,7,CastEffect.MATTER);
                                }
                            }
                        }
                    }
                    case RETURN -> {dest=homes.get(i);blend=smooth(a/23d);}
                    default -> throw new IllegalStateException();
                }
                Location from=starts.get(i);
                Location pos=from.clone().add(dest.toVector().subtract(from.toVector()).multiply(blend));
                b.teleport(pos.subtract(.5,.5,.5));
            }
        }
        // Trace from one block above the cast position, along the visible beam.
        double clearDistance(Location origin,Vector direction,double range){
            if(range<=0)return 0;
            Location start=origin.clone().add(0,1,0);
            var hit=start.getWorld().rayTraceBlocks(start,direction,range,FluidCollisionMode.NEVER,true);
            return hit==null?range:Math.max(0,hit.getHitPosition().distance(start.toVector())-.001);
        }
        final class Attack {
            final Location origin;
            final Vector direction;
            final int fire;
            final double range;
            Set<Player> hit=new HashSet<>();
            double gateDistance;
            Attack incoming;
            boolean redirectedLance;
            boolean energyLane(){
                return direction!=null && (source==CastEffect.ENERGY || redirectedLance) && !echo && !comboCast;
            }
            void warningEdges(double reach,int remaining){
                double dx=direction.getX(),dz=direction.getZ();
                Location edge=origin.clone();
                for(double d=Mechanics.markerStart(remaining);d<=reach;d+=4){
                    for(int sign=-1;sign<=1;sign+=2){
                        double offset=sign*Mechanics.HALF_LANE;
                        edge.set(origin.getX()+dx*d+dz*offset,origin.getY()+.12,origin.getZ()+dz*d-dx*offset);
                        if(!edge.isChunkLoaded() || !edge.getBlock().isPassable())continue;
                        particles++;
                        edge.getWorld().spawnParticle(Particle.DUST,edge,1,0,0,0,0,ink[0]);
                    }
                }
            }
            boolean shieldBlock(Player fighter){
                if(direction==null || !fighter.isBlocking())return false;
                Vector look=flat(fighter.getLocation());
                if(!Mechanics.shieldStops(true,energyLane(),look.dot(direction)))return false;
                Location centre=fighter.getEyeLocation().subtract(0,.35,0);
                World world=centre.getWorld();
                for(int i=-6;i<=6;i++){
                    var arc=Mechanics.shieldArc(i);
                    double x=centre.getX()+look.getX()*arc.forward()+look.getZ()*arc.side();
                    double z=centre.getZ()+look.getZ()*arc.forward()-look.getX()*arc.side();
                    world.spawnParticle(Particle.DUST,x,centre.getY()+arc.height(),z,1,0,0,0,0,i%3==0?flare:guardInk);
                    particles++;
                }
                centre.getWorld().playSound(centre,Sound.ITEM_SHIELD_BLOCK,SoundCategory.PLAYERS,.65f,1.18f);
                fighter.sendActionBar(Component.text("Shield block • "+damage+" prevented"));
                return true;
            }
            boolean blocked;
            int damage=6;
            CastEffect source=CastEffect.ENERGY;
            int rift=-1;
            double firedReach;
            void rifts(int remaining,double reach){
                Vector across=new Vector(direction.getZ(),0,-direction.getX());
                double width=Rupture.width(rift,remaining);
                for(int end=0;end<2;end++){
                    Location centre=origin.clone().add(direction.clone().multiply(end*reach)).add(0,1,0);
                    if(end==1 && reach<1)break;
                    for(int j=0;j<16;j++){
                        double a=j*Math.PI/8+(end==0?1:-1)*remaining*.09;
                        Location point=centre.clone().add(across.clone().multiply(width*Math.cos(a)))
                            .add(0,Math.sin(a)*width/1.15,0);
                        dot(point,remaining<=Rupture.CHARGE || j%8==0);
                    }
                    if(remaining>0)for(int j=0;j<=rift;j++){
                        Location mark=centre.clone().add(across.clone().multiply(Rupture.pip(rift,j))).add(0,1.55,0);
                        dot(mark,true);
                        dot(mark.add(0,.2,0),true);
                    }
                }
                if(remaining>0 && remaining<=Rupture.CHARGE){
                    double front=reach*(1-remaining/(double)Rupture.CHARGE);
                    for(int sign:new int[]{-1,1})
                        dot(origin.clone().add(direction.clone().multiply(front)).add(across.clone().multiply(sign*1.15)).add(0,1,0),true);
                }
            }
            boolean echo,portal,comboCast;
            Attack(Location o,Vector d,int t,double r){origin=o;direction=d;fire=t;range=r;}
            boolean step(int t){
                if(rift>=0){
                    int remaining=fire-t;
                    if(remaining<0){
                        if(-remaining>=Rupture.FADE)return true;
                        if(remaining%2==0)rifts(remaining,firedReach);
                        return false;
                    }
                    if(remaining==Rupture.CHARGE || remaining==0)
                        origin.getWorld().playSound(origin,remaining==0?Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE:Sound.BLOCK_AMETHYST_BLOCK_CHIME,.65f,.8f+.25f*rift);
                }
                if(t==fire && !echo && !comboCast)memory=this;
                if(portal && t<=fire && t%3==0){
                    gate(origin,direction);
                    if(fire-t<=12)ring(origin,1.6,true);
                }
                if(echo && t<fire)ring(origin,.6,true);
                if(incoming!=null && (incoming.blocked || !origin.clone().add(0,1,0).getBlock().isPassable())){
                    boss.sendMessage("Folded Horizon • gate blocked.");
                    return true;
                }
                boolean pulse=direction==null;
                double reach=range;
                boolean draw=rift>=0?(fire-t)%3==0:t%3==0||t>=fire;
                if(!pulse && draw){
                    double clear=clearDistance(origin,direction,Math.max(range,gateDistance));
                    if(t==fire)blocked=clear<gateDistance;
                    reach=Math.min(range,clear);
                }
                double radius=Math.min(range,Math.max(0,(t-fire)*.5));
                if(draw){
                    if(rift>=0){
                        rifts(fire-t,reach);
                        if(t==fire)firedReach=reach;
                    }
                    if(t<fire && energyLane())warningEdges(reach,fire-t);
                    if(pulse)ring(origin,t<fire?range:radius,t>=fire);
                    else{
                        World world=origin.getWorld();
                        for(int i=0;i<=reach;i++){
                            double x=origin.getX()+direction.getX()*i;
                            double y=origin.getY()+direction.getY()*i;
                            double z=origin.getZ()+direction.getZ()*i;
                            if(range==35){
                                dot(world,x,y+.1,z,t>=fire);
                                if(t>=fire)dot(world,x,y+1.5+.5*Math.sin(i),z,true);
                            }else dot(world,x,y+1,z,t>=fire);
                        }
                    }
                }
                if(t<fire)return false;
                for(Player p:scores.keySet()){
                    Vector v=p.getLocation().subtract(origin).toVector();
                    double dist=Math.hypot(v.getX(),v.getZ());
                    boolean inside=pulse?Mechanics.pulse(dist,v.getY(),radius):
                        Math.abs(v.getY())<1.6 && lane(direction.dot(v),v.getX()*direction.getZ()-v.getZ()*direction.getX(),reach);
                    if(inside && !pulse){
                        double length=v.length();
                        if(length>.001 && clearDistance(origin,v.clone().normalize(),length)<length)continue;
                    }
                    if(inside && hit.add(p) && !shieldBlock(p))score(p,echo?3:(pulse?5:damage),source);
                }
                return rift<0 && (!pulse || radius>=range);
            }
        }
    }
    // Paper may omit a left-click interaction when a swing faces an entity.
    // The slot, release window and cast deduplication keep this fallback single-use.
    @EventHandler(ignoreCancelled=true)
    public void finalSwing(PlayerAnimationEvent e){
        if(lab==null || e.getPlayer()!=lab.boss || e.getAnimationType()!=PlayerAnimationType.ARM_SWING
            || lab.school()!=8 || lab.zeroSwing>=0)return;
        int age=lab.m.finale.age(lab.m.tick());
        if(age>=Finale.SWING && age<Finale.AUTO && lab.ready())lab.cast(false);
    }
    @EventHandler public void sealHit(org.bukkit.event.player.PlayerAnimationEvent e){
        if(lab==null || !lab.scores.containsKey(e.getPlayer()) ||
            e.getAnimationType()!=PlayerAnimationType.ARM_SWING)return;
        Player p=e.getPlayer();
        if(!lab.near(p) || lab.frozen.contains(p))return;
        if(lab.strikeExit(p)||!lab.pillarLive())return;
        Location eye=p.getEyeLocation();
        Vector dir=eye.getDirection();
        var box=org.bukkit.util.BoundingBox.of(lab.target(lab.m.pillars.active()),.7,.7,.7);
        var hit=box.rayTrace(eye.toVector(),dir,4);
        if(hit==null)return;
        double distance=eye.toVector().distance(hit.getHitPosition());
        if(distance>.01&&p.getWorld().rayTraceBlocks(eye,dir,distance)!=null)return;
        lab.strikePillar(p,false);
    }
    @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)
    public void anchorShot(ProjectileLaunchEvent event){
        if(lab!=null&&lab.pillarLive()&&lab.m.pillars.active()==1&&lab.shots.size()<128
            &&event.getEntity() instanceof Arrow arrow&&arrow.getShooter() instanceof Player p
            &&lab.scores.containsKey(p)&&lab.near(p))lab.shots.put(arrow,arrow.getLocation());
    }
    static Vector flat(Location l){Location level=l.clone();level.setPitch(0);return level.getDirection();}
    void ring(Location l,double r,boolean active){
        int samples=Impact.ringSamples(r);
        Location point=l.clone();
        for(int i=0;i<samples;i++){
            double a=i*2*Math.PI/samples;
            point.set(l.getX()+r*Math.cos(a),l.getY()+.15,l.getZ()+r*Math.sin(a));
            dot(point,active);
        }
    }
    private final Particle.DustOptions whiteDust=new Particle.DustOptions(Color.WHITE,1.5f);
    private final Particle.DustOptions violetDust=new Particle.DustOptions(Color.fromRGB(201,174,255),1f);
    void dot(Location l,boolean active){
        dot(l.getWorld(),l.getX(),l.getY(),l.getZ(),active);
    }
    void dot(World world,double x,double y,double z,boolean active){
        particles++;world.spawnParticle(Particle.DUST,x,y,z,1,0,0,0,0,active?whiteDust:violetDust);
    }
}

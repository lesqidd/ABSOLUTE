package dev.absolute;

import static dev.absolute.Mechanics.*;
import static dev.absolute.Mechanics.Skill.*;
public class MechanicsTest {
    static void check(boolean v){if(!v) throw new AssertionError();}
    static void pillars(boolean solo){
        var a=new java.util.UUID(0,1);var b=new java.util.UUID(0,2);
        int n=solo?1:2;
        Mechanics sim=new Mechanics();sim.awaken();
        Pillars p=sim.pillars;
        for(int i=0;i<440;i++)sim.advance();
        check(p.state(1,440)==Pillars.State.IDLE&&!p.hit(439,a,n,false,false));
        check(p.hit(440,a,n,false,false)&&!p.hit(451,a,n,false,false));
        check(p.hit(452,a,n,false,false)&&p.hit(464,a,n,false,false));
        check(p.disabled(0)&&p.active()==1&&p.state(0,464)==Pillars.State.DISABLED);
        check(sim.cast(LANCE)&&sim.remaining(LANCE)==120&&sim.cast(PULL)&&sim.remaining(PULL)==160);
        check(!p.hit(504,a,n,false,false)&&p.hit(504,a,n,true,false)&&p.hit(516,a,n,true,false));
        check(p.hit(556,a,n,false,false)&&!p.hit(595,a,n,false,false)&&p.hit(596,a,n,false,false));
        check(p.hit(636,a,n,false,false)&&p.seconds(636)==6&&p.advance(756)&&p.progress()==0);
        check(p.hit(776,a,n,false,false)&&p.hit(788,a,n,false,false));
        check(!p.hit(848,a,n,false,false)&&p.hit(868,a,n,false,false));
        check(p.hit(908,a,n,false,false)&&p.hit(948,a,n,false,false));
        check(!p.hit(988,a,n,false,false));
        for(int i=0;i<3;i++)check(p.hit(988+12*i,a,n,false,true));
        check(p.active()==6&&p.hit(1052,a,n,false,false)&&p.seconds(1052)==4);
        if(!solo)check(!p.hit(1064,a,n,false,false));
        check(p.hit(1064,solo?a:b,n,false,false)&&p.active()==7);
        check(!p.hit(1200,b,n,false,false)&&new Pillars().active()==0);
    }
    static void journey() throws Exception {
        check(RealmScene.PIECES.size()==50 && RealmScene.seam(0)==0 && RealmScene.seam(60)==3);
        check(RealmScene.wave(0)==0 && RealmScene.wave(34)==16);
        for(var piece:RealmScene.PIECES){
            check(piece.y()-Math.hypot(piece.width(),piece.height())/2>0 || piece.surface()==RealmScene.Surface.BRICK);
            if(piece.surface()==RealmScene.Surface.VOID || piece.surface()==RealmScene.Surface.CORONA)continue;
            double bound=Math.hypot(Math.hypot(piece.width(),piece.height()),piece.depth())/2;
            for(int x=-40;x<=40;x++)for(int z=-40;z<=40;z++)
                if(RealmLayout.island(x,z))check(Math.hypot(x-piece.x(),z-piece.z())>bound+.71);
        }
        System.out.println("PASS: floating ruins clear of islands, seam opening and arrival wave");
        var pads=Journey.pads(49);
        check(pads.size()==49&&new java.util.HashSet<>(pads).size()==49);
        check(pads.getFirst().equals(new Journey.Pad(0,0)));
        for(var pad:pads)check(RealmLayout.island(pad.x(),pad.z()));
        try{Journey.pads(50);throw new AssertionError();}catch(IllegalArgumentException expected){}
        for(int[] c:Journey.SHELTERS){
            check(Journey.protectedAt(c[0],0,c[1]));
            check(!Journey.protectedAt(c[0],2,c[1]));
            for(int dx=-4;dx<=4;dx++)for(int dz=-4;dz<=4;dz++)
                if(dx*dx+dz*dz<=16)check(RealmLayout.island(c[0]+dx,c[1]+dz));
        }
        check(!Journey.protectedAt(15,0,0));
        var distance=new java.util.HashMap<Journey.Pad,Integer>();
        var queue=new java.util.ArrayDeque<Journey.Pad>();
        for(int[] c:Journey.SHELTERS){
            var start=new Journey.Pad(c[0],c[1]);distance.put(start,0);queue.add(start);
        }
        while(!queue.isEmpty()){
            var pad=queue.remove();
            for(int[] delta:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}){
                var next=new Journey.Pad(pad.x()+delta[0],pad.z()+delta[1]);
                if(!RealmLayout.island(next.x(),next.z())||distance.containsKey(next))continue;
                distance.put(next,distance.get(pad)+1);queue.add(next);
            }
        }
        for(int x=-40;x<=40;x++)for(int z=-40;z<=40;z++)
            if(RealmLayout.island(x,z))check(distance.get(new Journey.Pad(x,z))<=26);
        var dir=java.nio.file.Files.createTempDirectory("absolute-returns");
        var id=java.util.UUID.randomUUID();
        var pos=new Journey.Return(java.util.UUID.randomUUID(),-10,75,24);
        Journey j=new Journey(dir);
        try{
            check(j.read(id)==null);j.save(id,pos);
            var partial=java.nio.file.Files.createTempFile(dir,"pending",".tmp");
            java.nio.file.Files.writeString(partial,"partial");
            var unrelated=java.nio.file.Files.createFile(dir.resolve("pending-notes.tmp"));
            Journey reopened=new Journey(dir);
            check(reopened.discardInterrupted()==1 && reopened.discardInterrupted()==0);
            check(java.nio.file.Files.exists(unrelated) && !java.nio.file.Files.exists(partial));
            java.nio.file.Files.delete(unrelated);
            check(reopened.read(id).equals(pos));
            try(ReturnWriter closing=new ReturnWriter(reopened)){
                var write=closing.save(java.util.Map.of(id,pos));
                check(closing.drain() && write.isDone() && !write.isCompletedExceptionally());
            }
            System.out.println("PASS: interrupted return cleanup, committed position and shutdown drain");
            j.save(id,pos);j.clear(id);check(j.read(id)==null);
            try(ReturnWriter writer=new ReturnWriter(j)){
                var batch=new java.util.HashMap<java.util.UUID,Journey.Return>();
                batch.put(id,pos);
                var persisted=writer.save(batch);
                batch.clear();
                persisted.get(5,java.util.concurrent.TimeUnit.SECONDS);
                check(j.read(id).equals(pos));
                writer.save(java.util.Map.of(id,pos));
                writer.remove(id);
                var later=new Journey.Return(pos.world(),13,64,10);
                writer.save(java.util.Map.of(id,later)).get(5,java.util.concurrent.TimeUnit.SECONDS);
                check(j.read(id).equals(later));
                writer.remove(id).get(5,java.util.concurrent.TimeUnit.SECONDS);
                check(j.read(id)==null);
            }
            try(ReturnWriter bad=new ReturnWriter(new Journey(java.nio.file.Files.createFile(dir.resolve("invalid"))))){
                try{bad.save(java.util.Map.of(id,pos)).get(5,java.util.concurrent.TimeUnit.SECONDS);throw new AssertionError();}
                catch(java.util.concurrent.ExecutionException expected){check(expected.getCause() instanceof java.io.IOException);}
            }finally{java.nio.file.Files.delete(dir.resolve("invalid"));}
            System.out.println("PASS: immutable save snapshot, queued reset, replacement, failure and removal");
        }finally{j.clear(id);java.nio.file.Files.delete(dir);}
    }
    public static void main(String[] args) throws Exception {
        {
            check(Finale.bearing(0,1,0).equals("↑") && Finale.bearing(-1,0,0).equals("→"));
            check(Finale.bearing(0,-1,180).equals("↑") && Finale.bearing(1,0,0).equals("←"));
            check(Finale.destination(16,6)==0 && Finale.destination(17,1)==1);
            for(int x=-38;x<=38;x++)for(int z=-38;z<=38;z++)if(RealmLayout.island(x,z)){
                check(Finale.guide(x,0,z,0,true).startsWith("Sheltered")==Journey.protectedAt(x,0,z));
            }
            check(Finale.guide(0,2,0,0,false).startsWith("Exposed"));
            for(int launch=1030;launch<=1050;launch++){
                check(Finale.bladeDrop(launch,launch)==0 && Finale.bladeDrop(1060,launch)==1);
            }
            System.out.println("PASS: shelter bearings, bridge routing, height and blade release timing");
        }
        {
            var m=new Mechanics(true);
            check(m.awaken());
            for(int t=0;t<400;t++)m.advance(2);
            for(int i=0;i<72;i++)m.hit(false);
            check(m.hp()==80 && m.unlocked(6) && !m.finale.active());
            for(int i=0;i<7;i++){
                for(int age=0;age<=236;age++){
                    var p=RealmScene.fragment(age,-1,i);
                    check(p.scale()>=.21 && p.scale()<=1 && Math.hypot(p.x(),p.y())<8);
                    if(age>=36)check(Math.hypot(p.x(),p.y())>7 && p.scale()<.23);
                    var closed=RealmScene.fragment(age+15,15,i);
                    check(closed.scale()==1 && closed.x()==0 && closed.y()==0 && closed.turn()==0);
                }
            }
            for(int i=0;i<8;i++)m.hit(false);
            check(m.finale.active() && !m.finale.begin(m.tick()+1));
            for(int t=0;t<60;t++)m.advance(2);
            check(m.finale.seconds(m.tick())==60 && !m.finale.intro(m.tick()));
            System.out.println("PASS: Causality at 10 percent, eclipse bounds and single refusal");
        }
        {
            int[] batches=new int[4];
            for(int t=0;t<240;t++){
                int group=RealmScene.activeArch(t);
                if(group>=0)batches[group]++;
                for(int i=RealmScene.SKY;i<RealmScene.PIECES.size();i++){
                    var motion=RealmScene.motion(t,i);
                    check(Math.abs(motion.lift())<=1.06 && Math.abs(motion.twist())<=.32);
                    check(Math.abs(motion.lift()-RealmScene.motion(t+240,i).lift())<1e-8);
                    check(Math.abs(motion.lift()-RealmScene.motion(t+12,i).lift())<.5);
                }
                for(int i=0;i<56;i++){
                    var p=RealmScene.corona(t,i);
                    check(Math.hypot(Math.hypot(p.x(),p.y()+RealmScene.ELEVATION),p.z()-RealmScene.NORTH)<32);
                    check(Math.abs(p.z()*Math.cos(RealmScene.TILT)-p.y()*Math.sin(RealmScene.TILT)-.4)<1e-8);
                    check(Math.hypot(p.x(),Math.hypot(p.y(),p.z()))>10.42);
                }
            }
            for(int n:batches)check(n==20);
            System.out.println("PASS: tilted corona, bounded ruin drift and staggered interpolation");
        }
        {
            for(int i=0;i<7;i++){
                check(RealmScene.extent(RealmScene.breakAt(i),i)==0);
                check(RealmScene.extent(60,i)==RealmScene.SPAN);
                for(int t=1;t<=60;t++)check(RealmScene.extent(t,i)>=RealmScene.extent(t-1,i));
                for(int j=0;j<=RealmScene.SPAN;j++){
                    var p=RealmScene.crack(i,j);
                    check(Math.abs(Math.hypot(p.side(),p.forward())-.65*j)<.06);
                }
            }
            check(RealmScene.closing(0)==RealmScene.seam(60) && RealmScene.closing(34)==0);
            for(int t=1;t<=34;t++)check(RealmScene.closing(t)<RealmScene.closing(t-1));
            System.out.println("PASS: seven fracture fronts, spread limits and closing seam");
        }
        {
            check(Awakening.flare(234)==0 && Awakening.flare(300)==1 && Awakening.flare(358)==0);
            for(int t=246;t<354;t+=3)for(int i=0;i<7;i++){
                var base=Awakening.shard(t,i,0,false);
                double previousReach=0;
                for(int j=0;j<5;j++){
                    var point=Awakening.ray(t,i,j,base);
                    double reach=Math.hypot(point.x()-base.x(),point.y()-base.y());
                    check(reach>previousReach && reach<=2.17 && point.z()<=base.z() && point.y()>0);
                    previousReach=reach;
                }
            }
            System.out.println("PASS: seven tapered rays stay behind the vessel and follow each shard");
        }
        {
            Gathering g=new Gathering(4);
            for(int t=0;t<180;t++)check(g.advance(false)==-1);
            for(int t=0;t<80;t++)check(g.advance(true)==-1);
            check(g.advance(true)==0 && g.advance(false)==-1);
            int pulses=0;
            for(int t=-80;t<=160;t++){
                int frame=g.advance(true);
                check(frame==Math.max(-1,t));
                if(Gathering.pulse(frame)>=0)check(Gathering.pulse(frame)==pulses++);
            }
            check(pulses==7 && g.advance(false)==-1 && g.advance(true)==-1);
            check(new Gathering(-1).advance(true)==-1 && new Gathering(0).advance(true)==0);
            for(int i=0;i<7;i++){
                check(Gathering.point(i*16,i).radius()==19);
                check(Gathering.point(112,i).radius()==7);
                check(Gathering.point(160,i).radius()==0);
            }
            System.out.println("PASS: gathering delay, cancellation, seven responses and quiet ending");
        }
        {
            check(RealmLayout.CHECK_CHUNKS.size()==6);
            for(var spot:RealmLayout.LANDINGS){
                check(RealmLayout.island(spot.x(),spot.z()));
                check(RealmLayout.CHECK_CHUNKS.contains(new RealmLayout.Point(
                    Math.floorDiv(spot.x(),16),Math.floorDiv(spot.z(),16))));
            }
            var gap=RealmLayout.VOID_CHECK;
            check(!RealmLayout.island(gap.x(),gap.z()) && RealmLayout.CHECK_CHUNKS.contains(gap.chunk()));
            System.out.println("PASS: six distinct preparation chunks cover all pads and the void check");
            var court=EndCourt.design();
            check(court.size()==91);
            for(int k=0;k<court.size();k++){
                var piece=court.get(k);
                check(piece.school()==k%7 && piece.finish()==court.get(k-k%7).finish());
                if(k>=7 && k<70)check(piece.radius()>=court.get(k-7).radius());
                if(k>=77)check(piece.finish()==EndCourt.Finish.CROWN);
            }
            System.out.println("PASS: all seven End paths expand in layers before the crowns appear");
            var crowns=new java.util.HashSet<String>();
            for(int i=0;i<7;i++){
                int paths=0;
                String shape="";
                for(var p:court)if(p.school()==i){
                    check(p.width()>0&&p.depth()>0&&p.tall()>0);
                    if(p.finish()==EndCourt.Finish.INLAY)paths++;
                    if(p.finish()==EndCourt.Finish.PILLAR || p.finish()==EndCourt.Finish.CROWN){
                        check(p.height()-p.tall()/2>(i==1?4.7:2.3));
                        if(p.finish()==EndCourt.Finish.CROWN)shape+=p.side()+"/"+p.roll()+"/"+p.tall();
                    }else check(p.height()+p.tall()/2<.06 && p.radius()+p.depth()/2<21);
                }
                check(paths==4 && crowns.add(shape));
            }
            System.out.println("PASS: seven crown silhouettes, path limits and pillar target clearance");
        }
        {
            var pads=new java.util.HashSet<ArrivalGate.Pad>();
            for(int i=0;i<48;i++){
                var pad=ArrivalGate.pad(i);
                check(pads.add(pad) && Math.abs(Math.hypot(pad.x(),pad.z())-22)<.8);
            }
            check(ArrivalGate.inside(2,0,0)&&!ArrivalGate.inside(2.01,0,0)&&!ArrivalGate.inside(0,1,0));
            var gate=new ArrivalGate();
            var id=new java.util.UUID(0,47);
            for(int t=1;t<=20;t++)check(gate.step(id,t,true)==t);
            check(gate.step(id,21,false)==0 && gate.step(id,22,true)==1);
            gate.retain(java.util.Set.of());
            check(gate.step(id,50,true)==1);
            System.out.println("PASS: End entrance pads, hold, release and interrupted entry");
            gate.clear();
            var group=new java.util.LinkedHashSet<java.util.UUID>();
            for(int i=0;i<48;i++)group.add(new java.util.UUID(1,i));
            for(int t=1;t<=20;t++)for(var player:group)gate.step(player,t,true);
            check(gate.queued()==48);
            gate.step(group.removeFirst(),21,false);
            group.removeFirst();
            gate.retain(group);
            int tick=21;
            for(var player:group){
                check(gate.next().equals(player));
                check(gate.waitTicks(player,tick)==tick-20);
                gate.step(player,tick++,true);
            }
            check(gate.next()==null);
            gate.clear();
            for(int t=1;t<=20;t++)gate.step(id,t,true);
            gate.clear();
            check(gate.queued()==0 && gate.step(id,21,true)==1);
            System.out.println("PASS: 48 simultaneous holds, ordered admission, cancellation, no requeue and reset");
        }
        {
            for(int i=0;i<3;i++){
                check(Rupture.delay(i)==new int[]{32,46,60}[i]);
                check(Rupture.width(i,Rupture.delay(i))==0);
                check(Rupture.width(i,12)==1.15 && Rupture.width(i,0)==1.15);
                check(Rupture.width(i,-4)==.575 && Rupture.width(i,-8)==0);
                check(Rupture.pip(i,0)==-Rupture.pip(i,i));
                for(int j=0;j<3;j++)check(Mechanics.lane(12,Rupture.offset(i)-Rupture.offset(j),Rupture.RANGE)==(i==j));
            }
            check(!Mechanics.lane(12,0,8) && !Mechanics.lane(27,0,Rupture.RANGE));
            System.out.println("PASS: ordered rift timing, gate width, lane separation and cover");
        }
        {
            Refuge shelter=new Refuge(Combo.MONUMENT,0);
            for(int age=0;age<=216;age++){
                check(shelter.protects(age,3,0,0)==MonumentMotion.label(age).startsWith("Shelter"));
                check(!shelter.protects(age,3.01,0,0));
                for(int i=0;i<18;i++){
                    var piece=MonumentMotion.pose(age,i);
                    check(piece.scale()>=0 && piece.scale()<=1);
                    if(age>=40 && age<200){
                        check(Math.abs(Math.hypot(piece.x(),piece.z())-3)<1e-6);
                        check(Math.abs(piece.y()-(.5+i%3))<1e-6 && piece.scale()==1);
                    }
                    if(age==216)check(piece.scale()==0);
                }
            }
            check(MonumentMotion.label(40).equals("Shelter • 8s") && MonumentMotion.label(199).equals("Shelter • 1s"));
            check(MonumentMotion.label(200).isEmpty());
            System.out.println("PASS: monument assembly, countdown alignment and collapse");
        }
        {
            var wave=new Horizon();
            var id=new java.util.UUID(1,2);
            check(wave.first(id)&&!wave.first(id));
            check(!Horizon.dangerous(35,-2,0,0)&&!Horizon.dangerous(97,-16,0,0));
            check(!Horizon.dangerous(96,-16.01,0,0)&&!Horizon.dangerous(96,-16,0,1.61));
            for(int t=36;t<=96;t++){
                double a=Horizon.gap(t),r=Horizon.radius(t);
                check(!Horizon.dangerous(t,r*Math.cos(a),r*Math.sin(a),0));
                check(Horizon.dangerous(t,-r*Math.cos(a),-r*Math.sin(a),0));
                check(Horizon.gap(t)>=Horizon.gap(t-1));
            }
            System.out.println("PASS: moving gap, height, reach, warning and single-hit limit");
            for(int t=0;t<=40;t++){
                check(Collapse.reverseAge(t)==80-t*2);
                for(int d=0;d<=24;d++){
                    int age=Collapse.fractureAge(Collapse.reverseAge(t),d);
                    check(Debris.pose(age,d).equals(Debris.pose(Collapse.fractureAge(80-t*2,d),d)));
                }
            }
            System.out.println("PASS: reversed fracture poses and two-second reconstruction");
        }
        {
            check(!Collapse.canRedirect(80,false)&&Collapse.canRedirect(79,false));
            check(Collapse.canRedirect(51,false)&&!Collapse.canRedirect(50,false)&&!Collapse.canRedirect(70,true));
            check(Collapse.progress(30)==0 && Collapse.progress(80)==1);
            check(Collapse.height(30)==4.5 && Math.abs(Collapse.height(80)-.5)<1e-6);
            for(int i=0;i<Debris.CAP;i++){
                check(Collapse.gather(0,i)==0 && Collapse.gather(30,i)==1);
                for(int t=0;t<=80;t++){
                    var point=Collapse.shell(t,i);
                    check(Math.hypot(point.x(),Math.hypot(point.y(),point.z()))<=1.251);
                    check(Collapse.progress(t)>=Collapse.progress(t-1));
                    check(Collapse.height(t)>=.5 && Collapse.height(t)<=8.5);
                }
            }
            System.out.println("PASS: redirect cutoff, single-use lock, gathering and collapse arc");
            for(int distance=0;distance<=24;distance++){
                check(Collapse.fractureAge(distance,distance)==0);
                check(Collapse.fractureAge(80,distance)==Debris.DURATION);
                for(int t=1;t<=80;t++)check(Collapse.fractureAge(t,distance)>=Collapse.fractureAge(t-1,distance));
            }
            System.out.println("PASS: travelling seam delay and shared restoration deadline");
        }
        {
            var bursts=new Impact();
            var viewer=new java.util.UUID(0,48);
            for(int i=1;i<=48;i++)bursts.add(new Impact.Hit(new java.util.UUID(0,i),CastEffect.ENERGY,50,1,0,0));
            var nearby=bursts.visible(viewer,0,0,0,50);
            check(nearby.size()==3 && nearby.getFirst().target().equals(viewer));
            check(bursts.visible(viewer,0,0,0,51).size()==3);
            check(bursts.visible(viewer,18,0,0,52).isEmpty());
            check(bursts.visible(viewer,17,0,0,56).size()==3);
            bursts.add(new Impact.Hit(viewer,CastEffect.MATTER,52,0,0,0));
            check(bursts.visible(viewer,0,0,0,52).getFirst().school()==CastEffect.MATTER);
            bursts.expire(57);
            check(bursts.visible(viewer,0,0,0,58).size()==1);
            bursts.expire(59);
            check(bursts.empty());
            System.out.println("PASS: 48 concurrent hits, viewer priority, distance, replacement and expiry");
            int[] visits=new int[Impact.POINTS];
            int white=0,total=0;
            for(int age=0;age<=Impact.LIFE;age++){
                boolean[] seen=new boolean[Impact.POINTS];
                for(int j=0;j<Impact.PER_TICK;j++){
                    int index=Impact.spoke(age,j);
                    check(!seen[index]);
                    seen[index]=true;
                    visits[index]++;
                    if(Impact.flash(age,index)==0){check(age==0);white++;}
                    total++;
                }
            }
            for(int count:visits)check(count==4);
            check(white==3 && total==28 && Impact.PER_VIEWER*Impact.PER_TICK==12);
            System.out.println("PASS: four distinct spokes each tick, three immediate flashes and 28 samples per hit");
            for(int heading=0;heading<360;heading+=15)for(int j=-6;j<=6;j++){
                double a=Math.toRadians(heading),b=j*Math.PI/18;
                var arc=Mechanics.shieldArc(j);
                check(Math.abs(Math.sin(a)*arc.forward()+Math.cos(a)*arc.side()-.86*Math.sin(a+b))<1e-12);
                check(Math.abs(Math.cos(a)*arc.forward()-Math.sin(a)*arc.side()-.86*Math.cos(a+b))<1e-12);
                check(Math.abs(arc.height()-.15*Math.cos(3*b))<1e-12);
            }
            System.out.println("PASS: all 13 shield arc positions across 24 headings");
            var silhouettes=new java.util.HashSet<java.util.List<Impact.Offset>>();
            for(CastEffect source:CastEffect.values()){
                var offsets=new java.util.ArrayList<Impact.Offset>();
                for(int age=0;age<=6;age++)for(int i=0;i<7;i++){
                    var point=Impact.point(source,age,i);
                    check(Math.hypot(point.x(),point.z())<=1.1 && point.y()>=0 && point.y()<1.2);
                    offsets.add(point);
                }
                check(silhouettes.add(offsets));
            }
            check(Impact.ringSamples(.95)==12 && Impact.ringSamples(3)==36);
            for(int i=0;i<=100;i++){
                int samples=Impact.ringSamples(i/10d);
                check(samples>=12 && samples<=48 && samples%4==0 && (i<40 || samples==48));
            }
            System.out.println("PASS: seven distinct impact paths, height bounds and ring density");
        }
        var dir=java.nio.file.Files.createTempDirectory("legacy-test");
        var file=dir.resolve("trial");
        var world=java.util.UUID.randomUUID();
        var owner=java.util.UUID.randomUUID();
        var stranger=java.util.UUID.randomUUID();
        try {
            var party=new TrialParty(java.util.List.of(owner,stranger));
            var archiveFile=dir.resolve("archive");
            try {
                Legacy archive=new Legacy(archiveFile,world);
                var players=java.util.List.of(new Chronicle.Fighter(stranger,"Scribe",75,true,true));
                for(int i=1;i<=11;i++){
                    archive.reserve(owner);
                    var stopped=new Chronicle(i,Legacy.State.INTERRUPTED,1L,"Vessel",450,1,1,false,players);
                    archive.interrupt(stopped);
                    check(stopped.honours(stranger,false).isEmpty());
                    archive.recover();
                }
                archive.reserve(owner);
                var victory=new Chronicle(12,Legacy.State.COMPLETE,2L,"Vessel",18000,7,7,true,players);
                archive.complete(owner,stranger,victory);
                var loaded=new Legacy(archiveFile,world);
                check(loaded.history().size()==10 && loaded.history().getFirst().attempt()==3);
                check(loaded.history().getLast().equals(victory));
                var all=new java.util.HashSet<>(victory.honours(stranger,false));
                all.addAll(victory.honours(owner,true));
                check(all.size()==7 && victory.honours(world,false).isEmpty());
                var left=new Chronicle(12,Legacy.State.COMPLETE,2L,"Vessel",18000,7,7,true,
                    java.util.List.of(new Chronicle.Fighter(stranger,"Scribe",75,false,true)));
                check(left.honours(stranger,false).equals(java.util.List.of("Witness to Creation")));
                System.out.println("PASS: seven honours, failed runs, withdrawn fighters and observer exclusion");
                loaded.advance(loaded.grant(owner));
                check(new Legacy(archiveFile,world).history().equals(archive.history()));
                System.out.println("PASS: history retention, restart and reward settlement preservation");
            } finally {java.nio.file.Files.deleteIfExists(archiveFile);}
            party.remove(owner,true);
            party.remove(owner,true);
            party.remove(world,true);
            check(party.outcome()==TrialParty.Outcome.CONTINUE);
            party.remove(stranger,true);
            check(party.outcome()==TrialParty.Outcome.WIPE);
            var mixed=new TrialParty(java.util.List.of(owner,stranger));
            mixed.remove(owner,false);
            mixed.remove(owner,true);
            mixed.remove(stranger,true);
            check(mixed.outcome()==TrialParty.Outcome.INTERRUPTED);
            check(new TrialParty(java.util.List.of()).outcome()==TrialParty.Outcome.CONTINUE);
            System.out.println("PASS: survivor, duplicate death, observer, wipe, withdrawal and solo trial");
            Legacy first=new Legacy(file,world);
            Legacy other=new Legacy(file,world);
            check(first.eligible(owner)&&java.nio.file.Files.notExists(file));
            first.reserve(owner);
            try {other.reserve(stranger);throw new AssertionError();}catch(java.nio.file.FileAlreadyExistsException expected){}
            Legacy interrupted=new Legacy(file,world);
            check(interrupted.state()==Legacy.State.INTERRUPTED&&!interrupted.eligible(owner));
            interrupted.recover();
            Legacy retry=new Legacy(file,world);
            check(!retry.eligible(stranger)&&retry.eligible(owner));
            retry.reserve(owner);
            try {retry.complete(stranger);throw new AssertionError();}catch(IllegalStateException expected){}
            retry.wipe();
            retry=new Legacy(file,world);
            check(retry.state()==Legacy.State.WIPE && retry.recoverable() && !retry.eligible(owner) && !retry.fallen(owner));
            try {retry.complete(owner);throw new AssertionError();}catch(IllegalStateException expected){}
            retry.recover();
            retry.reserve(owner);
            var contenders=new TrialParty(java.util.List.of(owner,stranger));
            check(contenders.winner()==null);
            contenders.credit(world,500);
            contenders.credit(owner,5);
            contenders.credit(stranger,5);
            check(contenders.winner().equals(owner.toString().compareTo(stranger.toString())<0?owner:stranger));
            contenders.credit(owner,50);
            check(contenders.winner().equals(owner));
            contenders.remove(owner,true);
            check(contenders.winner().equals(stranger));
            check(retry.grant(owner)==null && retry.grant(stranger)==null);
            retry.complete(owner,stranger);
            System.out.println("PASS: survivor eligibility, tie break and contributor removal");
            System.out.println("PASS: persisted wipe, blocked completion and operator retry");
            Legacy finished=new Legacy(file,world);
            var reward=finished.grant(stranger);
            check(reward.delivery()==Legacy.Delivery.PENDING && finished.grant(world)==null);
            check(!finished.grant(owner).serial().equals(reward.serial()));
            finished.advance(reward);
            Legacy reopened=new Legacy(file,world);
            check(reopened.grant(stranger).delivery()==Legacy.Delivery.ISSUING);
            check(reopened.grant(stranger).serial().equals(reward.serial()));
            try {reopened.advance(reward);throw new AssertionError();}catch(IllegalStateException expected){}
            reopened.advance(reopened.grant(stranger));
            Legacy confirmed=new Legacy(file,world);
            check(confirmed.grant(stranger).delivery()==Legacy.Delivery.DELIVERED);
            check(confirmed.grant(owner).delivery()==Legacy.Delivery.PENDING);
            try {confirmed.advance(confirmed.grant(stranger));throw new AssertionError();}catch(IllegalStateException expected){}
            try {finished.advance(finished.grant(owner));throw new AssertionError();}catch(java.io.IOException expected){}
            System.out.println("PASS: serial persistence, interrupted delivery, stale writer and repeat claims");
            finished.interrupt();
            check(finished.fallen(owner)&&!finished.fallen(stranger)&&!finished.eligible(owner));
            try {finished.recover();throw new AssertionError();}catch(IllegalStateException expected){}
            try {new Legacy(file,stranger);throw new AssertionError();}catch(java.io.IOException expected){}
            java.nio.file.Files.writeString(file,"partial");
            try {new Legacy(file,world);throw new AssertionError();}catch(java.io.IOException expected){}
            System.out.println("PASS: trial reservation, restart, recovery, owner lock and invalid records");
        } finally {
            java.nio.file.Files.deleteIfExists(file);
            java.nio.file.Files.deleteIfExists(dir);
        }
        check(!Journey.validSlot(-1) && Journey.validSlot(0) && Journey.validSlot(8) && !Journey.validSlot(9));
        for(int players=0;players<=48;players++){
            Mechanics scaled=new Mechanics(true);
            scaled.awaken();
            for(int tick=1;tick<400;tick++)scaled.advance(48);
            check(scaled.progression.roster()==-1);
            scaled.advance(players);
            int cap=players<=5?800:players>=30?3800:200+120*players;
            check(scaled.hp()==cap&&scaled.progression.roster()==players);
            scaled.advance(0);scaled.advance(48);
            check(scaled.hp()==cap&&scaled.progression.maximum()==cap);
            scaled.hit(false);scaled.restoreHp(5000);check(scaled.hp()==cap);
            int[] steps={100,85,70,55,40,25,10};
            for(int i=1;i<7;i++){
                int boundary=cap*steps[i]/100;
                check(scaled.progression.threshold(i)==boundary);
                scaled.progression.observe(boundary+1);check(!scaled.unlocked(i));
                scaled.progression.observe(boundary);check(scaled.unlocked(i));
            }
        }
        System.out.println("PASS: 49 roster sizes, fixed scaling, healing cap and phase percentages");
        TickProfile stats=new TickProfile();
        check(stats.size()==0&&stats.p95()==0);
        for(int i=1;i<=100;i++)stats.sample(1,i,7,8,9,i*50000000L);
        check(stats.p95()==95&&stats.seconds()==4.95);
        for(int i=101;i<=1300;i++)stats.sample(2,i,0,0,0,i*50000000L);
        check(stats.size()==1200&&stats.p95()==1240&&stats.seconds()==59.95);
        check(stats.report().contains("peak particles 0")&&stats.report().contains("20.00 TPS"));
        stats.clear();check(stats.size()==0&&stats.seconds()==0);
        System.out.println("PASS: p95 rank, rolling window, TPS and cleared samples");
        for(int i=0;i<7;i++){
            int start=10+5*i;
            double y=i==1?4:1.6;
            var origin=new Aftermath.Pose(7,y,-2);
            check(Aftermath.shardPose(start,i,7,y,-2).equals(origin));
            var mid=Aftermath.shardPose((start+56)/2,i,7,y,-2);
            check(mid.y()>Math.max(y,Aftermath.height(56)));
            var end=Aftermath.shardPose(56,i,7,y,-2);
            check(Math.hypot(end.x(),end.z())<1e-8 && Math.abs(end.y()-Aftermath.height(56))<1e-8);
        }
        System.out.println("PASS: seven staggered shard arcs meet at the sword drop");
        {
            var active=new java.util.LinkedHashSet<Integer>();
            for(int i=0;i<48;i++)active.add(i);
            var line=new Aftermath.Returns<>(active);
            active.remove(5);
            active.add(49);
            for(int i=0;i<48;i++)if(i!=5)check(line.next(active)==i);
            check(line.next(active)==null && line.next(active)==null);
            check(new Aftermath.Returns<Integer>(java.util.List.of()).next(active)==null);
            System.out.println("PASS: staged lab returns skip departures and reject late additions and repeats");
        }
        for(int t=246;t<354;t+=3){
            int total=0;
            for(int i=0;i<6;i++){
                int n=Awakening.spanCount(t,i);
                check(n==Awakening.spanCount(t,5-i) && n>=0 && n<=4);
                total+=n;
                var a=Awakening.ray(t,i,4,Awakening.shard(t,i,0,false));
                var b=Awakening.ray(t,i+1,4,Awakening.shard(t,i+1,0,false));
                for(int k=0;k<n;k++){
                    var v=Awakening.spanPoint(a,b,i,k);
                    check(v.z()<0 && v.y()>0 && v.x()>=Math.min(a.x(),b.x()) && v.x()<=Math.max(a.x(),b.x()));
                }
            }
            check(total<=24 && (t!=300 || total==24) && (t<348 || total==0));
        }
        System.out.println("PASS: mirrored crown spans, 24-point cap and retraction");
        for(int t=1;t<=30;t++){
            double offset=markerStart(t);
            check(offset>=0 && offset<4 && markerStart(t-1)==(offset+.5)%4);
            check(lane(offset,HALF_LANE,40) && !lane(offset,HALF_LANE+.01,40));
        }
        System.out.println("PASS: moving warning edges track lane width and direction");
        for(int i=0;i<7;i++){
            int lit=0,off=0;
            for(int t=140;t<400;t++){
                double u=Awakening.strand(t,i,0);
                check(u>=0 && u<=1 && Awakening.strand(t,i,2)<u);
                var v=Awakening.thread(i,u,2,5.3,-1);
                if(u==0)check(Math.abs(Math.hypot(v.x(),v.z())-3)<1e-8 && Awakening.strand(t,i,1)<0);
                if(u==1)check(Math.abs(Math.hypot(v.x()-2,v.z()+1)-.7)<1e-8);
                if(Awakening.courtBeat(t,i)==1)lit=t;
                if(Awakening.courtBeat(t,i)==-1)off=t;
            }
            check(lit==370+2*i && off-lit==10 && off<400);
        }
        System.out.println("PASS: aura launch, moving vessel endpoints and court reset before combat");
        int flashes=0;
        for(int j=0;j<Impact.POINTS;j++){
            if(Impact.flash(0,j)==0)flashes++;
            check(Impact.flash(2,j)==1 && Impact.flash(4,j)==1 && Impact.flash(6,j)==2);
        }
        check(flashes==3);
        System.out.println("PASS: three white impact accents and a tapered final frame");
        Aftermath scene=new Aftermath();
        int pillarsOut=0,landings=0,completions=0;
        for(int i=1;i<=200;i++){
            var beat=scene.advance();
            if(beat==Aftermath.Beat.EXTINGUISH)check(scene.pillar()==pillarsOut++);
            if(beat==Aftermath.Beat.RELIC){check(i==76);landings++;}
            if(beat==Aftermath.Beat.END){check(i==160);completions++;}
        }
        check(pillarsOut==7&&landings==1&&completions==1&&new Aftermath().age()==0);
        check(Aftermath.height(56)>Aftermath.height(75)&&Aftermath.height(76)==.32);
        System.out.println("PASS: seven extinguished pillars, single relic impact and ending cleanup trigger");
        journey();
        System.out.println("PASS: return file reopen, distinct landing pads, capacity, five shelters and island routes");
        Mechanics run=new Mechanics(true);
        run.awaken();
        for(int i=0;i<400;i++)run.advance();
        check(run.unlocked(0)&&!run.unlocked(7)&&!run.cast(SINGULARITY));
        check(run.remaining(SINGULARITY)==0&&run.stability.value()==100);
        int[] gates={800,680,560,440,320,200,80};
        for(int slot=1;slot<=6;slot++){
            while(run.hp()>gates[slot]+10)run.hit(false);
            check(!run.unlocked(slot)&&run.progression.highest()==slot-1);
            run.hit(false);
            check(run.hp()==gates[slot]&&run.unlocked(slot)&&run.progression.highest()==slot);
            check(run.unlocked(7)==(slot>=3));
            run.restoreHp(800);
            check(run.unlocked(slot));
        }
        check(new Mechanics(true).progression.highest()==0&&new Mechanics().unlocked(6));
        Mechanics preview=new Mechanics(true);
        preview.awaken();
        for(int i=0;i<400;i++)preview.advance();
        preview.finale.begin(preview.tick());
        check(!preview.cast(VERDICT));
        for(int i=0;i<Finale.INTRO;i++)preview.advance();
        check(preview.unlocked(6)&&preview.cast(VERDICT));
        for(int i=0;i<Debris.CAP;i++){
            for(int t=0;t<=Debris.DURATION;t++){
                var pose=Debris.pose(t,i);
                check(pose.lift()>=0&&pose.lift()<3&&pose.drift()>=0&&pose.drift()<2);
                if(t==Debris.DURATION)check(pose.lift()==0&&pose.drift()==0&&pose.rotation()==0);
            }
        }
        System.out.println("PASS: exact phase boundaries, recovery, locked costs, finale, debris envelope and return");
        pillars(true);pillars(false);
        System.out.println("PASS: seven pillar objectives, timer reset, solo, group, cooldowns and completion");
        check(Axiom.state(39,100,-1)==Axiom.DORMANT && Axiom.state(40,100,-1)==Axiom.RESONATING);
        for(int i=0;i<7;i++){
            int start=40+6*i;
            check(Awakening.strokeCount(start-1,i)==0 && Awakening.strokeCount(start,i)>0);
            check(Awakening.strokeCount(start+8,i)==18 && Awakening.strokeCount(140,i)==0);
            for(int t=start;t<140;t+=2)for(int j=0;j<Awakening.strokeCount(t,i);j++){
                var point=Awakening.rune(t,i,j);
                check(Math.hypot(point.x(),point.z())<4 && point.y()>0 && point.y()<.78);
            }
            check(Awakening.shard(80,i,0,true).x()==-Awakening.shard(80,i,0,false).x());
            for(int t=80;t<=400;t++){
                var point=Awakening.shard(t,i,0,false);
                var next=Awakening.shard(t+1,i,0,false);
                check(Math.hypot(point.x()-next.x(),Math.hypot(point.y()-next.y(),point.z()-next.z()))<.24);
                if(t>=266 && t<=344)check(point.z()<=-1.2 && point.y()>1.3);
            }
        }
        System.out.println("PASS: seven timed strokes, mirrored hand origin, fragment continuity and shoulder fan");
        for(int layer=0;layer<2;layer++){
            check(Awakening.wave(358+8*layer,layer)==.75);
            for(int t=358;t<400;t++)check(Awakening.wave(t+1,layer)>=Awakening.wave(t,layer));
            check(Awakening.wave(400,layer)==10.75-3*layer);
        }
        int glyphPeak=0,wavePeak=0,waveTotal=0;
        for(int frame=40;frame<400;frame+=2){
            int[] load=new int[2];
            for(int i=0;i<7;i++){
                int age=frame-358-i*8;
                int size=frame<140?Awakening.strokeCount(frame,i):
                    i<2 && age>=0 && age<=32?Awakening.waveSamples(i):0;
                boolean[] seen=new boolean[size];
                for(int half=0;half<2;half++){
                    check(Awakening.sampleTick(frame+half)==frame);
                    for(int j=Awakening.firstIndex(frame+half);j<size;j+=2){
                        check(!seen[j]);
                        seen[j]=true;
                        load[half]++;
                    }
                    if(half==0 && size>0 && size<18)check(seen[size-1]);
                }
                for(boolean emitted:seen)check(emitted);
            }
            check(load[0]==load[1]);
            if(frame<140)glyphPeak=Math.max(glyphPeak,load[0]);
            else{
                wavePeak=Math.max(wavePeak,load[0]);
                waveTotal+=load[0]+load[1];
            }
        }
        check(glyphPeak==63 && wavePeak==42 && waveTotal==1428);
        System.out.println("PASS: paired glyph and wave ticks preserve every point and leading stroke tip");
        System.out.println("PASS: delayed wave fronts, monotonic travel and final radius");
        check(Axiom.state(79,100,-1)==Axiom.RESONATING && Axiom.state(80,100,-1)==Axiom.FRAGMENTED);
        check(Axiom.state(339,100,-1)==Axiom.FRAGMENTED && Axiom.state(340,100,-1)==Axiom.AWAKENED);
        check(Axiom.state(500,26,-1)==Axiom.AWAKENED && Axiom.state(500,25,-1)==Axiom.UNSTABLE);
        check(Axiom.state(1300,1,699)==Axiom.UNSTABLE && Axiom.state(1301,1,700)==Axiom.ABSOLUTE);
        check(Axiom.state(1800,1,1059)==Axiom.ABSOLUTE && Axiom.state(1801,0,1060)==Axiom.BROKEN);
        check(Axiom.vesselHeight(140)==0 && Axiom.vesselHeight(200)==4);
        check(Axiom.vesselHeight(196)==4 && Axiom.vesselHeight(234)==0 && Axiom.vesselHeight(160)==0);
        for(int t=1;t<=400;t++){
            double h=Axiom.vesselHeight(t),delta=h-Axiom.vesselHeight(t-1);
            check(h>=0 && h<=4 && Math.abs(delta)<.177);
            check(t<=200?delta>=0:delta<=0);
        }
        check(Axiom.threadRadius(0)==3 && Math.abs(Axiom.threadRadius(1)-.7)<1e-9);
        System.out.println("PASS: vessel height, lift speed, descent and spiral bounds");
        for(int i=0;i<Regalia.COUNT;i++){
            check(Regalia.pose(i,Regalia.start(i),-1,0,0).scale()==0);
            var assembled=Regalia.pose(i,340,-1,0,0);
            check(assembled.scale()==1 && (i>=7 || assembled.y()>2));
            check(Regalia.pose(i,1400,900,1,0).scale()==0);
            check(Regalia.pose(i,1400,860,1,0).scale()==.5f);
            check(Regalia.model(i,true).endsWith("_fractured"));
        }
        for(int i=0;i<9;i++)for(int t=0;t<500;t++)
            check(Math.abs(Regalia.ripple(i,t,t*.013))<=.18);
        System.out.println("PASS: crown clearance, armour assembly, aura limits and finale collapse");
        check(Regalia.surge(-1)==0 && Regalia.surge(4)==1 && Regalia.surge(12)==0);
        for(int slot=0;slot<7;slot++)for(int age=0;age<=14;age++){
            double power=Regalia.surge(age);
            check(power>=0 && power<=1);
            for(int i=0;i<Regalia.COUNT;i++){
                var base=Regalia.pose(i,420+age,-1,.7,.35);
                var moved=Regalia.respond(base,i,slot,power);
                check(moved.scale()==base.scale());
                if(power==0)check(base.equals(moved));
                if(i==slot)check(Math.abs(moved.y()-base.y()-.46*power)<1e-8);
                if(i==7 || i==8)check(Math.abs(moved.side())>=Math.abs(base.side()));
            }
            for(int layer=0;layer<2;layer++)for(int j=0;j<14;j++){
                double depth=Regalia.auraDepth(layer,j*Math.PI/7,420+age,power);
                check(depth<.14 && depth>=-.561);
            }
        }
        System.out.println("PASS: all seven crown responses, mantle clearance, pulse recovery and aura depth");
        check(CastEffect.of(LANCE)==CastEffect.ENERGY && CastEffect.of(STEP)==CastEffect.SPACE);
        check(CastEffect.of(VERDICT)==CastEffect.CAUSALITY && CastEffect.of(SANCTUARY)==CastEffect.DIMENSIONS);
        for(CastEffect fx:CastEffect.values())for(int age=1;age<=CastEffect.TICKS;age++){
            for(int i=0;i<CastEffect.POINTS;i++){
                var point=fx.point(i,age);
                check(Math.hypot(point.side(),point.forward())<=1.66 && point.height()>0 && point.height()<2.3);
            }
        }
        System.out.println("PASS: seven cast shapes, ability mapping and visual bounds");
        for(CastEffect fx:CastEffect.values()){
            int emitted=0;
            for(int age=1;age<=CastEffect.TICKS;age+=2){
                boolean[] seen=new boolean[CastEffect.POINTS];
                for(int t=age;t<=age+1;t++){
                    int left=0;
                    for(int pair=0;pair<CastEffect.POINTS/2;pair++){
                        int i=CastEffect.sampleIndex(pair,t);
                        check(i/2==pair && !seen[i]);
                        seen[i]=true;
                        if(i%2==0)left++;
                        check(fx.point(i,t)==fx.point(i,t));
                        emitted++;
                    }
                    check(left==4 || left==5);
                }
                for(boolean hit:seen)check(hit);
            }
            check(emitted==108);
        }
        System.out.println("PASS: every school draws both sides every tick and all 18 indices per pair");
        {
            HitTotals totals=new HitTotals();
            totals.record(20,18,4,0);
            totals.record(18,20,0,4);
            totals.record(3.5,2,0,0);
            totals.record(2,2,0,0);
            check(totals.summary().equals("3.50 HP lost • 4.00 absorbed"));
            for(int i=0;i<=200;i++){
                double hp=i/10d,hit=practiceDamage(20,hp);
                check(hit>=0 && hit<=6 && hp-hit>=Math.min(hp,2)-1e-8);
            }
            System.out.println("PASS: ability HP and absorption totals, healing exclusion and fractional reserve");
        }
        check(practiceDamage(20,20)==6 && practiceDamage(5,20)==5 && practiceDamage(6,3.5)==1.5);
        check(practiceDamage(20,2)==0 && practiceDamage(1,1)==0 && practiceDamage(-1,20)==0);
        System.out.println("PASS: rehearsal hit cap and one-heart reserve");
        int stones=0;
        for(int t=0;t<=410;t++){
            int index=Axiom.stoneIndex(t);
            if(index>=0)check(t%2==1 && t<140 && index==stones++);
        }
        check(stones==7);
        for(int i=0;i<7;i++){
            check(Axiom.stoneLift(164+2*i,i)==0 && Axiom.stoneLift(232,i)>2);
            check(Axiom.stoneLift(396,i)==0 && Axiom.stoneLift(400,i)==0);
            for(int t=140;t<400;t+=2)
                check(Math.abs(Axiom.stoneLift(t+2,i)-Axiom.stoneLift(t,i))<.16);
            check(Math.abs(Axiom.orbitAngle(402,i)-Axiom.orbitAngle(400,i)-.018)<1e-9);
        }
        System.out.println("PASS: staggered stone preparation, lift bounds, landing and combat orbit");
        check(Axiom.ringAngle(240,0,0)==-Axiom.ringAngle(240,1,0));
        System.out.println("PASS: seven Axiom states, transition boundaries and opposing rings");
        for(Combo recipe:Combo.values()){
            for(int first:new int[]{recipe.a,recipe.b}){
                int second=recipe.a+recipe.b-first;
                Combo.Window w=new Combo.Window();
                check(w.arm(first,0)&&!w.arm(second,1));
                check(w.commit(second,60,true)==null && w.left(60)==0);
                check(w.arm(first,61)&&w.commit(first,62,true)==null);
                check(w.arm(first,63));w.cancel();check(!w.armed(64));
                check(w.arm(first,65)&&w.commit(second,124,true)==recipe);
                check(!w.arm(first,623)&&w.arm(first,624));
            }
        }
        Combo.Window window=new Combo.Window();
        check(!window.arm(8,0)&&window.arm(6,0)&&window.commit(4,1,false)==null&&window.left(1)==0);
        System.out.println("PASS: ten pairs, both orders, cancellation, expiry, cooldown and missing replay");
        check(Combo.values().length==10);
        Refuge route=new Refuge(Combo.REBUILD,100);
        check(!route.protects(139,10,0,0)&&route.protects(140,24,2,2));
        check(!route.protects(141,25,0,0)&&!route.protects(141,12,2.1,0));
        check(route.protects(299,0,0,0)&&!route.protects(300,0,0,0));
        Refuge tower=new Refuge(Combo.MONUMENT,0);
        check(tower.protects(40,3,0,0)&&!tower.protects(40,3,1,0)&&!tower.protects(40,0,0,3));
        Refuge prison=new Refuge(Combo.PRISON,0);
        check(!prison.strike(39,0)&&prison.strike(40,0)&&!prison.strike(47,0));
        check(prison.captures(47,-4,0,0)&&prison.strike(48,0)&&!prison.strike(56,0));
        check(!prison.captures(49,-4,0,0)&&prison.captures(49,4,0,0));
        check(prison.captures(49,-4,2,0)&&!prison.captures(49,7,0,0));
        check(!prison.captures(200,0,0,0)&&!prison.strike(200,1));
        check(!new Refuge(Combo.PRISON,300).open(0));
        System.out.println("PASS: shelter boundaries, warning, exit hits, lane immunity, expiry and fresh run");
        Stability meter=new Stability();
        check(meter.value()==100);
        int[] thresholds={75,50,25,10,1};
        for(int n:thresholds){
            meter.spend(meter.value()-n,10);
            check(meter.value()==n&&meter.stage().ordinal()==Math.min(4,1+(75-n)/25+(n<=10?1:0)));
        }
        meter.spend(18,20);check(!meter.permitsCombo(false)&&meter.permitsCombo(true));
        meter.tick(179,-1);check(meter.value()==1);
        meter.tick(180,-1);check(meter.value()==2);
        check(!Hazards.seam(10,0,0)&&!Hazards.seam(14,2,0)&&Hazards.seam(15,2,0));
        check(!Hazards.seam(-1,0,0)&&!Hazards.seam(20,2.1,0)&&!Hazards.seam(20,0,3));
        check(Hazards.zone(3,2,4,5)&&!Hazards.zone(3,3,4,5)&&!Hazards.zone(3,0,4,3));
        Mechanics sim=new Mechanics();sim.awaken();
        for(int i=0;i<400;i++)sim.advance();
        check(sim.cast(BARRIER)&&!sim.cast(BARRIER)&&sim.stability.value()==95);
        sim.stability.spend(100,400);
        check(sim.cast(LANCE)&&sim.stability.value()==1&&!sim.finale.active());
        System.out.println("PASS: stability stages, recovery, cast charging, zone and seam boundaries");
        Mechanics m=new Mechanics();
        m.advance();
        check(m.tick()==0 && !m.cast(PULSE));
        check(m.awaken() && !m.awaken());
        for(int i=0;i<399;i++)m.advance();
        m.interrupt();
        m.hit(false);
        check(m.seals()==3 && m.hp()==800 && !m.cast(LANCE));
        m.advance();
        check(m.cast(LANCE) && !m.cast(LANCE) && m.cast(REFLECTION));
        m.hit(true);
        check(m.hp()==800);
        m.hit(false);
        check(m.hp()==790);
        for(int i=0;i<40;i++)m.advance();
        m.hit(true);
        check(m.hp()==780 && m.remaining(LANCE)==40);
        for(int i=0;i<40;i++)m.advance();
        check(m.cast(LANCE));
        for(int i=0;i<8;i++)m.interrupt();
        m.hit(false);
        check(m.hp()==755 && m.seals()==0);
        for(int i=0;i<100;i++)m.hit(false);
        int start=m.tick();
        check(m.finale.active()&&!m.finale.begin(start)&&m.finale.seconds(start)==60);
        m.restoreHp(800);check(m.hp()==0);
        int beats=0;
        for(int i=0;i<Finale.INTRO;i++){
            check(m.finale.intro(m.tick())&&!m.cast(PULSE)&&m.finale.seconds(m.tick())==60);
            if(Finale.beat(i))beats++;
            m.advance();
        }
        check(beats==2&&!m.finale.intro(m.tick())&&m.finale.age(m.tick())==0);
        for(int i=0;i<7;i++)check(Finale.spread(14,i)==6&&Finale.spread(60,i)==1);
        System.out.println("PASS: three-second refusal, two heartbeats and seven returning fragments");
        start+=Finale.INTRO;
        for(int i=1;i<=1200;i++){
            m.advance();
            check(m.finale.locked(m.tick())==(i>=700));
            check(m.finale.strike(m.tick())==(i>=1060));
            check((m.stability.value()==0)==(i>=1060));
            check((m.phase()==Phase.CLEARED)==(i==1200));
            if(i>=700)check(!m.cast(PULSE));
        }
        check(m.finale.radius(start+1199)==41 && m.finale.seconds(m.tick())==0);
        check(Finale.protectedAt(4,0,0)&&!Finale.protectedAt(4,0,1)&&!Finale.protectedAt(0,2,0));
        Finale f=new Finale();f.defer(10);
        for(int i=0;i<10;i++)check(f.reduce(11,10)==5);
        check(f.reduce(12,10)==10 && f.discharge(69)==-1 && f.discharge(70)==10 && f.discharge(71)==-1);
        check(m.phase()==Phase.CLEARED && m.hp()==0 && !m.cast(DOMINION));
        int raised=0;
        for(int t=0;t<=410;t++){
            int index=awakeningPillar(t);
            if(index>=0)check(t>=386 && t<400 && index==raised++);
        }
        check(raised==7);
        check(lane(4.998,1.15,4.999) && !lane(5,0,4.999));
        check(lane(40,1,40) && !lane(-1,0,40) && !lane(41,0,40) && !lane(10,-1.2,40));
        check(pulse(3,0,3) && !pulse(3,1,3) && !pulse(1,0,3));
        check(smooth(-1)==0 && smooth(0.5)==0.5 && smooth(2)==1);
        check(new Mechanics().hp()==800 && new Mechanics().stability.value()==100);
        check(force(0,7)==0 && force(7.1,7)==0 && force(7,7)==.34);
        check(force(1,7)>0 && force(1,7)<force(3,7));
        check(shieldStops(true,true,-1) && shieldStops(true,true,-.5));
        check(!shieldStops(true,true,-.499) && !shieldStops(true,true,0) && !shieldStops(true,true,1));
        check(!shieldStops(false,true,-1) && !shieldStops(true,false,-1));
        System.out.println("PASS: shield facing, inclusive 60 degree edge, lowered shield and excluded attacks");
        check(front(.5,1) && !front(.49,1) && !front(-1,1) && !front(0,0));
        Mechanics g=new Mechanics();
        g.awaken();
        for(int i=0;i<400;i++)g.advance();
        for(Skill s:new Skill[]{PULL,REVERSE,SINGULARITY,BARRIER})check(g.cast(s)&&!g.cast(s));
        check(g.barrier() && !g.guarding());
        for(int i=0;i<60;i++)g.advance();
        check(!g.barrier() && g.remaining(PULL)==100 && g.remaining(SINGULARITY)==500);
        Matter matter=new Matter();
        check(!matter.cast(g,ARSENAL) && g.remaining(ARSENAL)==0);
        check(matter.cast(g,DISASSEMBLE) && !matter.cast(g,BASTION));
        advance(g,matter,24);
        check(matter.cast(g,BASTION) && !matter.block(g.tick()));
        advance(g,matter,12);
        for(int i=0;i<3;i++)check(matter.block(g.tick()));
        check(!matter.block(g.tick()));
        advance(g,matter,1);
        check(matter.form==Matter.Form.RETURN);
        advance(g,matter,24);
        check(matter.form==Matter.Form.EMPTY && !matter.cast(g,DISASSEMBLE));
        advance(g,matter,99);
        check(matter.cast(g,DISASSEMBLE));
        advance(g,matter,24);
        check(matter.cast(g,ARSENAL));
        check(Matter.travel(18,0)==0 && Matter.travel(25,0)==7 && Matter.travel(25,8)==0);
        check(Matter.travel(66,8)==32 && Matter.travel(67,8)==32);
        advance(g,matter,20);
        check(matter.cast(g,RECALL));
        advance(g,matter,24);
        check(matter.form==Matter.Form.EMPTY);
        advance(g,matter,100);
        check(matter.cast(g,DISASSEMBLE));
        advance(g,matter,348);
        check(matter.form==Matter.Form.EMPTY);
        check(Space.standable(64,"GRASS_BLOCK",true,true));
        check(!Space.standable(64,"MAGMA_BLOCK",true,true) && !Space.standable(64,"AIR",true,true));
        check(!Space.standable(64.5,"STONE",true,true) && !Space.standable(64,"STONE",false,true) && !Space.standable(64,"STONE",true,false));
        check(Space.gateDistance(4,0,0,1,0)==4);
        check(Space.gateDistance(-4,0,0,-1,0)==4);
        check(Space.gateDistance(4,3,0,.8,.6)==5);
        check(Space.gateDistance(4,0,0,0,1)<0);
        check(Space.gateDistance(-1,0,0,1,0)<0);
        check(Space.gateDistance(40.1,0,0,1,0)<0);
        check(Space.gateDistance(4,1.4,-.5,1,0)==4);
        check(Space.gateDistance(4,1.4,0,1,0)<0);
        check(Space.gateDistance(4,0,1.1,1,0)<0);
        for(Skill s:new Skill[]{STEP,SEVER,FOLD,EXCHANGE})check(g.cast(s) && !g.cast(s));
        Timeline<Integer> history=new Timeline<>();
        for(int tick=0;tick<=10000;tick+=4)history.sample(tick,tick,740);
        check(history.size()==26 && history.back(10000,v->true).pose()==9900);
        check(history.back(10000,v->v>9900).pose()==9904);
        check(history.back(10000,v->false)==null && history.back(10101,v->true)==null);
        history.sample(10101,null,800);
        check(history.size()==0);
        history.suspend(500);
        check(history.warning(519) && !history.frozen(519) && history.frozen(520));
        check(history.frozen(549) && !history.frozen(550) && !new Timeline<>().frozen(520));
        for(Skill s:new Skill[]{SUSPEND,REWIND,ECHO,HASTE})check(g.cast(s) && !g.cast(s));
        g.interrupt();
        for(int i=0;i<10;i++)g.hit(false);
        g.restoreHp(800);
        check(g.hp()==760 && g.seals()==2 && g.remaining(REWIND)==600);
        g.restoreHp(580);
        check(g.hp()==760);
        g.restoreHp(900);
        check(g.hp()==800);
        m.restoreHp(800);
        check(m.phase()==Phase.CLEARED && m.hp()==0);
        for(int x=-30;x<=30;x++){check(RealmLayout.island(x,0) && RealmLayout.island(0,x));}
        check(!RealmLayout.island(20,20) && RealmLayout.island(30,-4) && RealmLayout.island(30,4));
        check(RealmLayout.goal(30.5,4.5) && !RealmLayout.goal(30.5,-4));
        for(int i=-9;i<=9;i++)check(RealmLayout.hazardous(i,0)!=RealmLayout.hazardous(i,1));
        for(Skill s:new Skill[]{RIFT,EXILE,FRACTURE,SANCTUARY})check(g.cast(s) && !g.cast(s));
        System.out.println("PASS: realm paths, goal, alternating lanes and cooldowns");
        System.out.println("PASS: Time history, freeze boundaries, expiry, heal limits and clear lock");
        System.out.println("PASS: Space landing, clearance, gate and cooldown checks");
        System.out.println("PASS: Matter invalid casts, cooldown, wall, volley, recall and timeout");
        System.out.println("PASS: force limits, barrier arc and four Gravity cooldowns");
        System.out.println("PASS: phase boundaries, cooldowns, guard, pillar, clear, geometry and reset");
    }
    static void advance(Mechanics m,Matter matter,int count){
        for(int i=0;i<count;i++){m.advance();matter.advance(m.tick());}
    }
}

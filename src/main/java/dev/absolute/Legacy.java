package dev.absolute;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;

/** One disposable trial per lab. Called serially by the server thread. */
final class Legacy {
    enum State { UNUSED, ACTIVE, INTERRUPTED, WIPE, RETRY, COMPLETE }
    enum Delivery { PENDING, ISSUING, DELIVERED }
    record Grant(UUID owner, UUID serial, Delivery delivery){
        String encode(){return owner+":"+serial+":"+delivery;}
        static Grant parse(String value){
            String[] fields=value.split(":");
            if(fields.length!=3)throw new IllegalArgumentException();
            return new Grant(UUID.fromString(fields[0]),UUID.fromString(fields[1]),Delivery.valueOf(fields[2]));
        }
    }
    private List<Grant> grants=List.of();
    private List<Chronicle> history=List.of();
    List<Chronicle> history(){return history;}
    int attempt(){return attempt;}
    private final Path file;
    private final UUID lab;
    private UUID vessel;
    private State state=State.UNUSED;
    private int attempt;

    Legacy(Path file, UUID lab) throws IOException {
        this.file=file;
        this.lab=lab;
        if(Files.notExists(file))return;
        String raw=Files.readString(file);
        String[] lines=raw.split("\n");
        String[] parts=lines[0].split(" ");
        try {
            if(parts.length<5 || parts.length>7)throw new IllegalArgumentException();
            vessel=UUID.fromString(parts[2]);
            attempt=Integer.parseInt(parts[3]);
            state=State.valueOf(parts[4]);
            if(parts.length>5){
                grants=Arrays.stream(parts,5,parts.length).map(Grant::parse).toList();
                if(state!=State.COMPLETE || !grants.getFirst().owner().equals(vessel)
                    || grants.stream().map(Grant::owner).distinct().count()!=grants.size()
                    || grants.stream().map(Grant::serial).distinct().count()!=grants.size())
                    throw new IllegalArgumentException();
            }
            history=Arrays.stream(lines,1,lines.length).map(Chronicle::parse).toList();
            int previous=0;
            for(var entry:history){
                if(entry.attempt()<=previous || entry.attempt()>attempt || history.size()>10 ||
                    (entry.result()==State.COMPLETE && (state!=State.COMPLETE || entry.attempt()!=attempt)))
                    throw new IllegalArgumentException();
                previous=entry.attempt();
            }
            if(attempt<1 || state==State.UNUSED || !raw.equals(record(vessel,attempt,state)))
                throw new IllegalArgumentException();
        } catch(IllegalArgumentException ex){throw new IOException("Invalid or foreign trial",ex);}
        if(state==State.ACTIVE)interrupt();
    }
    private String record(UUID id,int n,State next){
        return record(id,n,next,grants,history);
    }
    private String record(UUID id,int n,State next,List<Grant> awards,List<Chronicle> entries){
        String raw="trial-v1 "+lab+" "+id+" "+n+" "+next;
        for(Grant grant:awards)raw+=" "+grant.encode();
        for(var entry:entries)raw+="\n"+entry.encode();
        return raw;
    }
    State state(){return state;}
    boolean eligible(UUID id){return state==State.UNUSED || state==State.RETRY && vessel.equals(id);}
    boolean fallen(UUID id){return state==State.COMPLETE && vessel.equals(id);}
    String status(){return "End trial • "+state+" • attempt "+attempt+(vessel==null?"":" • "+vessel)+(grants.isEmpty()?"":" • "+grants);}
    void reserve(UUID id) throws IOException {
        if(!eligible(id))throw new IllegalStateException();
        save(id,Math.incrementExact(attempt),State.ACTIVE);
    }
    void interrupt() throws IOException {interrupt(null);}
    void interrupt(Chronicle entry) throws IOException {
        if(state==State.ACTIVE)save(vessel,attempt,State.INTERRUPTED,grants,entry);
    }
    void wipe() throws IOException {wipe(null);}
    void wipe(Chronicle entry) throws IOException {
        if(state!=State.ACTIVE)throw new IllegalStateException();
        save(vessel,attempt,State.WIPE,grants,entry);
    }
    boolean recoverable(){return state==State.INTERRUPTED || state==State.WIPE;}
    void recover() throws IOException {
        if(!recoverable())throw new IllegalStateException();
        save(vessel,attempt,State.RETRY);
    }
    Grant grant(UUID owner){
        return grants.stream().filter(g->g.owner().equals(owner)).findFirst().orElse(null);
    }
    void advance(Grant current) throws IOException {
        if(state!=State.COMPLETE || !grants.contains(current) || current.delivery()==Delivery.DELIVERED)
            throw new IllegalStateException();
        var updated=new ArrayList<>(grants);
        updated.set(updated.indexOf(current),new Grant(current.owner(),current.serial(),
            current.delivery()==Delivery.PENDING?Delivery.ISSUING:Delivery.DELIVERED));
        save(vessel,attempt,state,List.copyOf(updated));
    }
    void complete(UUID id) throws IOException {complete(id,null);}
    void complete(UUID id,UUID winner) throws IOException {complete(id,winner,null);}
    void complete(UUID id,UUID winner,Chronicle entry) throws IOException {
        if(state!=State.ACTIVE || !vessel.equals(id))throw new IllegalStateException();
        if(id.equals(winner))throw new IllegalArgumentException();
        var relic=new Grant(id,UUID.randomUUID(),Delivery.PENDING);
        save(id,attempt,State.COMPLETE,winner==null?List.of(relic):
            List.of(relic,new Grant(winner,UUID.randomUUID(),Delivery.PENDING)),entry);
    }
    private void save(UUID id,int n,State next) throws IOException {
        save(id,n,next,grants);
    }
    private void save(UUID id,int n,State next,List<Grant> awards) throws IOException {
        save(id,n,next,awards,null);
    }
    private void save(UUID id,int n,State next,List<Grant> awards,Chronicle entry) throws IOException {
        List<Chronicle> entries=history;
        if(entry!=null){
            if(entry.attempt()!=n || entry.result()!=next)throw new IllegalArgumentException();
            var list=new ArrayList<>(history);
            list.add(entry);
            if(list.size()>10)list.removeFirst();
            entries=List.copyOf(list);
        }
        Files.createDirectories(file.getParent());
        Path temp=Files.createTempFile(file.getParent(),"trial-", ".tmp");
        try {
            try(var ch=FileChannel.open(temp,StandardOpenOption.WRITE)){
                var data=ByteBuffer.wrap(record(id,n,next,awards,entries).getBytes(UTF_8));
                while(data.hasRemaining())ch.write(data);
                ch.force(true);
            }
            if(state==State.UNUSED){
                Files.createLink(file,temp);
            } else {
                if(!Files.readString(file).equals(record(vessel,attempt,state)))throw new IOException("Trial changed");
                Files.move(temp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
            }
            history=entries;
            grants=awards;
            state=next;
            attempt=n;
            vessel=id;
        } finally {Files.deleteIfExists(temp);}
    }
}

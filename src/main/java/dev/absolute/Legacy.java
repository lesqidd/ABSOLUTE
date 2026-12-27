package dev.absolute;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.UUID;
import static java.nio.charset.StandardCharsets.UTF_8;

/** One disposable trial per lab. Called serially by the server thread. */
final class Legacy {
    enum State { UNUSED, ACTIVE, INTERRUPTED, WIPE, RETRY, COMPLETE }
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
        String[] parts=raw.split(" ");
        try {
            if(parts.length!=5)throw new IllegalArgumentException();
            vessel=UUID.fromString(parts[2]);
            attempt=Integer.parseInt(parts[3]);
            state=State.valueOf(parts[4]);
            if(attempt<1 || state==State.UNUSED || !raw.equals(record(vessel,attempt,state)))
                throw new IllegalArgumentException();
        } catch(IllegalArgumentException ex){throw new IOException("Invalid or foreign trial",ex);}
        if(state==State.ACTIVE)interrupt();
    }
    private String record(UUID id,int n,State next){
        return "trial-v1 "+lab+" "+id+" "+n+" "+next;
    }
    State state(){return state;}
    boolean eligible(UUID id){return state==State.UNUSED || state==State.RETRY && vessel.equals(id);}
    boolean fallen(UUID id){return state==State.COMPLETE && vessel.equals(id);}
    String status(){return "End trial • "+state+" • attempt "+attempt+(vessel==null?"":" • "+vessel);}
    void reserve(UUID id) throws IOException {
        if(!eligible(id))throw new IllegalStateException();
        save(id,Math.incrementExact(attempt),State.ACTIVE);
    }
    void interrupt() throws IOException {
        if(state==State.ACTIVE)save(vessel,attempt,State.INTERRUPTED);
    }
    void wipe() throws IOException {
        if(state!=State.ACTIVE)throw new IllegalStateException();
        save(vessel,attempt,State.WIPE);
    }
    boolean recoverable(){return state==State.INTERRUPTED || state==State.WIPE;}
    void recover() throws IOException {
        if(!recoverable())throw new IllegalStateException();
        save(vessel,attempt,State.RETRY);
    }
    void complete(UUID id) throws IOException {
        if(state!=State.ACTIVE || !vessel.equals(id))throw new IllegalStateException();
        save(id,attempt,State.COMPLETE);
    }
    private void save(UUID id,int n,State next) throws IOException {
        Files.createDirectories(file.getParent());
        Path temp=Files.createTempFile(file.getParent(),"trial-", ".tmp");
        try {
            try(var ch=FileChannel.open(temp,StandardOpenOption.WRITE)){
                var data=ByteBuffer.wrap(record(id,n,next).getBytes(UTF_8));
                while(data.hasRemaining())ch.write(data);
                ch.force(true);
            }
            if(state==State.UNUSED){
                Files.createLink(file,temp);
            } else {
                if(!Files.readString(file).equals(record(vessel,attempt,state)))throw new IOException("Trial changed");
                Files.move(temp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
            }
            state=next;
            attempt=n;
            vessel=id;
        } finally {Files.deleteIfExists(temp);}
    }
}

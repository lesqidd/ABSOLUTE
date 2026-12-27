package dev.absolute;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;
import java.io.IOException;

// FIFO is important: a reset may arrive while a previous party is still saving.
// This worker sees immutable return coordinates only, never a player or a world.
final class ReturnWriter implements AutoCloseable {
    private final Journey journal;
    private final ExecutorService io=Executors.newSingleThreadExecutor(r->{
        Thread t=new Thread(r,"Absolute-return-files");
        t.setDaemon(true);
        return t;
    });
    ReturnWriter(Journey journal){this.journal=journal;}
    CompletableFuture<Void> save(Map<UUID,Journey.Return> entries){
        var snapshot=Map.copyOf(entries);
        return CompletableFuture.runAsync(()->{
            try{
                for(var entry:snapshot.entrySet())journal.save(entry.getKey(),entry.getValue());
            }catch(IOException e){throw new CompletionException(e);}
        },io);
    }
    CompletableFuture<Void> remove(UUID id){
        return CompletableFuture.runAsync(()->{
            try{journal.clear(id);}catch(IOException e){throw new CompletionException(e);}
        },io);
    }
    boolean drain(){
        io.shutdown();
        try{return io.awaitTermination(2,TimeUnit.SECONDS);}
        catch(InterruptedException ex){Thread.currentThread().interrupt();return false;}
    }
    public void close(){drain();}
}

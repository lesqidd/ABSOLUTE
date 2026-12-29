package dev.absolute;

import java.util.*;
import java.nio.file.*;
import java.io.IOException;

final class Journey {
    static boolean validSlot(int slot){return slot>=0 && slot<9;}
    record Pad(int x,int z){}
    static List<Pad> pads(int count){
        if(count<1||count>49)throw new IllegalArgumentException("Use 1–49 participants");
        List<Pad> pads=new ArrayList<>();
        pads.add(new Pad(0,0));
        for(int r=1;r<=3;r++)for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++)
            if(Math.max(Math.abs(x),Math.abs(z))==r)pads.add(new Pad(3*x,3*z));
        return List.copyOf(pads.subList(0,count));
    }
    static final int[][] SHELTERS={{0,0},{30,0},{-30,0},{0,30},{0,-30}};
    static boolean protectedAt(double dx,double dy,double dz){
        for(int[] pad:SHELTERS)if(Finale.protectedAt(dx-pad[0],dy,dz-pad[1]))return true;
        return false;
    }
    record Return(UUID world,int x,int y,int z){}
    private final Path folder;
    Journey(Path folder){this.folder=folder;}
    private Path file(UUID player){return folder.resolve(player+".txt");}
    // Only run before accepting saves. Unpublished writes never replace a committed record.
    int discardInterrupted()throws IOException{
        if(!Files.isDirectory(folder))return 0;
        int removed=0;
        try(var files=Files.newDirectoryStream(folder,"pending*.tmp")){
            for(Path path:files){
                if(path.getFileName().toString().matches("pending[0-9]+[.]tmp")
                    && Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS) && Files.deleteIfExists(path))removed++;
            }
        }
        return removed;
    }
    void save(UUID player,Return r)throws IOException{
        Files.createDirectories(folder);
        Path tmp=Files.createTempFile(folder,"pending",".tmp");
        try{
            Files.writeString(tmp,r.world()+" "+r.x()+" "+r.y()+" "+r.z(),
                StandardOpenOption.WRITE,StandardOpenOption.SYNC);
            Files.move(tmp,file(player),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        }finally{Files.deleteIfExists(tmp);}
    }
    Return read(UUID player)throws IOException{
        if(!Files.exists(file(player)))return null;
        String[] parts=Files.readString(file(player)).split(" ");
        try{
            if(parts.length!=4)throw new IllegalArgumentException();
            return new Return(UUID.fromString(parts[0]),Integer.parseInt(parts[1]),Integer.parseInt(parts[2]),Integer.parseInt(parts[3]));
        }catch(IllegalArgumentException ex){throw new IOException("Invalid return record",ex);}
    }
    void clear(UUID id)throws IOException{Files.deleteIfExists(file(id));}
}

package dev.absolute;

import java.time.Instant;
import java.util.*;

/** An immutable trial result stored in the same atomic write as the lock. */
record Chronicle(int attempt, Legacy.State result, long date, String vessel, int ticks, int pillars,
                 int authorities, boolean crossed, List<Fighter> roster) {
    record Fighter(UUID id,String name,int damage,boolean alive,boolean sheltered){
        Fighter {
            if(!name.matches("[A-Za-z0-9_]{1,16}") || damage<0)throw new IllegalArgumentException();
        }
        String encode(){return id+","+name+","+damage+","+alive+","+sheltered;}
        static Fighter parse(String line){
            String[] a=line.split(",");
            if(a.length!=5)throw new IllegalArgumentException();
            return new Fighter(UUID.fromString(a[0]),a[1],Integer.parseInt(a[2]),Boolean.parseBoolean(a[3]),Boolean.parseBoolean(a[4]));
        }
    }
    Chronicle {
        roster=List.copyOf(roster);
        if(attempt<1 || !Set.of(Legacy.State.COMPLETE,Legacy.State.WIPE,Legacy.State.INTERRUPTED).contains(result)
            || !vessel.matches("[A-Za-z0-9_]{1,16}") || ticks<0 || pillars<0 || pillars>7 || authorities<0 || authorities>7
            || roster.size()>48 || roster.stream().map(Fighter::id).distinct().count()!=roster.size())
            throw new IllegalArgumentException();
    }
    String encode(){
        var line=new StringJoiner("|").add(""+attempt).add(result.name()).add(""+date).add(vessel)
            .add(""+ticks).add(""+pillars).add(""+authorities).add(""+crossed);
        roster.forEach(f->line.add(f.encode()));
        return line.toString();
    }
    static Chronicle parse(String line){
        String[] a=line.split("[|]");
        if(a.length<8)throw new IllegalArgumentException();
        return new Chronicle(Integer.parseInt(a[0]),Legacy.State.valueOf(a[1]),Long.parseLong(a[2]),a[3],
            Integer.parseInt(a[4]),Integer.parseInt(a[5]),Integer.parseInt(a[6]),Boolean.parseBoolean(a[7]),
            Arrays.stream(a,8,a.length).map(Fighter::parse).toList());
    }
    List<String> honours(UUID id,boolean owner){
        if(result!=Legacy.State.COMPLETE)return List.of();
        if(owner)return List.of("Witness to Creation","The Fall of Divinity");
        for(Fighter f:roster)if(f.id.equals(id)){
            var titles=new ArrayList<String>();
            titles.add("Witness to Creation");
            if(f.alive){
                if(pillars==7)titles.add("The Seven Seals");
                if(authorities>=2 && f.damage>0)titles.add("Defier of Gravity");
                if(crossed)titles.add("Beyond the End");
                titles.add("Outcome Accepted");
                if(f.sheltered)titles.add("Survivor of Absolute Zero");
            }
            return List.copyOf(titles);
        }
        return List.of();
    }
    String summary(){
        return "#"+attempt+" • "+vessel+" • "+result+" • "+Instant.ofEpochMilli(date)+" • "+ticks/20+"s";
    }
    String stats(){
        return roster.stream().filter(Fighter::alive).count()+"/"+roster.size()+" remaining • "+
            roster.stream().mapToLong(Fighter::damage).sum()+" damage • "+pillars+"/7 pillars • "+authorities+"/7 authorities";
    }
    String names(boolean remaining){
        var names=new StringJoiner(", ");
        roster.stream().filter(f->!remaining || f.alive).forEach(f->names.add(f.name));
        return names.setEmptyValue("none").toString();
    }
}

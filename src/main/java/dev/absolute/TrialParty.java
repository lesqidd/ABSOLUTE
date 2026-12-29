package dev.absolute;

import java.util.*;

/** Fixed trial roster. Only a confirmed combat death counts toward a wipe. */
final class TrialParty {
    enum Outcome { CONTINUE, WIPE, INTERRUPTED }
    private final Set<UUID> alive;
    private final int initial;
    private int deaths;
    private final Map<UUID,Integer> damage=new HashMap<>();
    void credit(UUID fighter,int amount){
        if(amount>0 && alive.contains(fighter))damage.merge(fighter,amount,Integer::sum);
    }
    List<Chronicle.Fighter> snapshot(Map<UUID,String> names,Set<UUID> sheltered){
        return names.entrySet().stream().sorted(Map.Entry.comparingByValue()).map(e->
            new Chronicle.Fighter(e.getKey(),e.getValue(),damage.getOrDefault(e.getKey(),0),
                alive.contains(e.getKey()),sheltered.contains(e.getKey()))).toList();
    }
    UUID winner(){
        return alive.stream().filter(damage::containsKey)
            .sorted(Comparator.<UUID>comparingInt(damage::get).reversed().thenComparing(UUID::toString))
            .findFirst().orElse(null);
    }
    TrialParty(Collection<UUID> ids){
        alive=new HashSet<>(ids);
        initial=alive.size();
    }
    void remove(UUID id,boolean combatDeath){
        if(alive.remove(id) && combatDeath)deaths++;
    }
    Outcome outcome(){
        if(initial==0 || !alive.isEmpty())return Outcome.CONTINUE;
        return deaths==initial?Outcome.WIPE:Outcome.INTERRUPTED;
    }
    String summary(){
        return alive.size()+"/"+initial+" remaining • "+deaths+" dead • "+(initial-alive.size()-deaths)+" withdrawn";
    }
}

package dev.absolute;

import java.util.*;

/** Fixed trial roster. Only a confirmed combat death counts toward a wipe. */
final class TrialParty {
    enum Outcome { CONTINUE, WIPE, INTERRUPTED }
    private final Set<UUID> alive;
    private final int initial;
    private int deaths;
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

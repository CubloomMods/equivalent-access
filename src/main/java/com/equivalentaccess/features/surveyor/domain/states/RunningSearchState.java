package com.equivalentaccess.features.surveyor.domain.states;

import com.equivalentaccess.features.surveyor.domain.entities.SearchProgressEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.RunningSearchGateway;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** The searches running for players, one each at most. */
public final class RunningSearchState {
    /** The searches by player. */
    private final Map<UUID, Search> searches = new HashMap<>();

    /** One running search: for which place, and the tick it is given up at. */
    private record Search(String place, long until, RunningSearchGateway running) {}

    /** Starts a player's search, which is given up at tick {@code until}. */
    public void start(UUID player, String place, long until, RunningSearchGateway running) {
        searches.put(player, new Search(place, until, running));
    }

    /** Whether a search of this player is still within its time. */
    public boolean busy(UUID player, long now) {
        Search search = searches.get(player);
        return search != null && now < search.until();
    }

    /**
     * Works on the player's search for this place, ending it when it is over or out of time; empty
     * when none is running for the place.
     */
    public Optional<SearchProgressEntity> step(UUID player, String place, long now) {
        Search search = searches.get(player);
        if (search == null || !search.place().equals(place)) return Optional.empty();
        SearchProgressEntity progress =
                now >= search.until()
                        ? SearchProgressEntity.done(Optional.empty())
                        : search.running().step();
        if (!progress.pending()) searches.remove(player);
        return Optional.of(progress);
    }

    /** Forgets a player who left. */
    public void forget(UUID player) {
        searches.remove(player);
    }
}

package com.equivalentaccess.features.surveyor.domain.states;

import com.equivalentaccess.core.constants.Constants;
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

    /** One running search: its place, when it is given up and when it last worked. */
    private record Search(String place, long until, long worked, RunningSearchGateway running) {}

    /** Starts a player's search, which is given up at tick {@code until}. */
    public void start(
            UUID player, String place, long now, long until, RunningSearchGateway running) {
        searches.put(player, new Search(place, until, now, running));
    }

    /**
     * Whether a search of this player is under way. One whose compass stopped working on it,
     * because it was put away, does not count.
     */
    public boolean busy(UUID player, long now) {
        Search search = searches.get(player);
        return search != null
                && now < search.until()
                && now - search.worked() <= Constants.Compass.ABANDONED_TICKS;
    }

    /**
     * Makes way for a new search: false while one is under way. A left behind one is dropped, so
     * that a later compass of its place searches from where the player then stands.
     */
    public boolean claim(UUID player, long now) {
        if (busy(player, now)) return false;
        forget(player);
        return true;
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
        if (progress.pending()) {
            searches.put(player, new Search(place, search.until(), now, search.running()));
        } else {
            searches.remove(player);
        }
        return Optional.of(progress);
    }

    /** Forgets a player who left. */
    public void forget(UUID player) {
        searches.remove(player);
    }
}

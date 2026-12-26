package com.equivalentaccess.features.estate.domain.throttles;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Lets each player's request through only so often, so that asking cannot be used to stall. */
public final class RequestThrottle {
    /** The fewest ticks between two answers to one player. */
    private final int ticks;

    /** When each player was last answered. */
    private final Map<UUID, Long> answered = new HashMap<>();

    /** Answers each player at most once in {@code ticks}. */
    public RequestThrottle(int ticks) {
        this.ticks = ticks;
    }

    /** True when this request is to be answered, which starts the player's wait. */
    public boolean allows(UUID player, long now) {
        Long last = answered.get(player);
        if (last != null && now - last < ticks) return false;
        answered.put(player, now);
        return true;
    }

    /** Forgets a player who left. */
    public void forget(UUID player) {
        answered.remove(player);
    }
}

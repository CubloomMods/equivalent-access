package com.equivalentaccess.features.chronicle.domain.states;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Remembers which of one player's stories were full, so each filling is told once. */
public final class FullWatchState {
    /** The stories that were full when last looked. */
    private Set<String> full = new HashSet<>();

    /** Takes the stories full now and returns those that were not full the last time. */
    public List<String> newlyFull(List<String> now) {
        List<String> fresh = now.stream().filter(id -> !full.contains(id)).toList();
        full = new HashSet<>(now);
        return fresh;
    }
}

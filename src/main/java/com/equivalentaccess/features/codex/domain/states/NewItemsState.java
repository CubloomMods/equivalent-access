package com.equivalentaccess.features.codex.domain.states;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Which catalog entries were learned while the window has been open. What the window first shows is
 * not new.
 */
public final class NewItemsState {
    /** Every item seen in a catalogue so far. */
    private final Set<String> known = new HashSet<>();

    /** Those not yet looked at. */
    private final Set<String> fresh = new HashSet<>();

    /** Whether a first catalogue arrived, which marks nothing as new. */
    private boolean started;

    /** Takes the latest catalog. */
    public void receive(Collection<String> ids) {
        for (String id : ids) {
            if (known.add(id) && started) fresh.add(id);
        }
        started = true;
    }

    /** True until the player has looked at it. */
    public boolean isNew(String id) {
        return fresh.contains(id);
    }

    /** The player has looked at it. */
    public void seen(String id) {
        fresh.remove(id);
    }

    /** Forgets everything, for the next time the window opens. */
    public void reset() {
        known.clear();
        fresh.clear();
        started = false;
    }
}

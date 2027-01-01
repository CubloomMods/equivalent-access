package com.equivalentaccess.features.chronicle.client.states;

import com.equivalentaccess.core.constants.Constants;

/** How long the open page has shown what it shows, so that its scene starts at the beginning. */
public final class SceneClockState {
    /** What is shown; empty when nothing is. */
    private String shown = "";

    /** When it appeared. */
    private long since;

    /** Ticks {@code key} has been shown at {@code millis}; 0 when it has just taken over. */
    public long ticks(String key, long millis) {
        if (!key.equals(shown)) {
            shown = key;
            since = millis;
        }
        return (millis - since) / Constants.Income.MILLIS_PER_TICK;
    }

    /** Makes whatever is shown next start again, even the same thing. */
    public void forget() {
        shown = "";
    }
}

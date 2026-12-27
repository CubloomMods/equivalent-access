package com.equivalentaccess.features.estate.domain.states;

import java.util.Optional;

/** The one purchase waiting for the server's answer, so that a second click does not repeat it. */
public final class PendingAskState {
    /** How long an answer is waited for, in ticks; a refusal sends none that confirms. */
    private final int ticks;

    /** The holding asked for. */
    private Optional<String> holding = Optional.empty();

    /** When it was asked. */
    private float since;

    /** Waits at most {@code ticks} for each answer. */
    public PendingAskState(int ticks) {
        this.ticks = ticks;
    }

    /** Remembers that this holding was just asked for. */
    public void ask(String holdingId, float now) {
        holding = Optional.of(holdingId);
        since = now;
    }

    /** True while an answer about this holding is still expected. */
    public boolean awaits(String holdingId, float now) {
        return holding.filter(holdingId::equals).isPresent() && now - since <= ticks;
    }

    /** Stops waiting, after the answer or a fresh start. */
    public void clear() {
        holding = Optional.empty();
    }
}

package com.equivalentaccess.features.chronicle.domain.states;

import java.util.Optional;

/** The one purchase waiting for the server's answer, so that a second click does not repeat it. */
public final class PendingAskState {
    /** How long an answer is waited for, in ticks; a refusal sends none that confirms. */
    private final int ticks;

    /** The story asked for. */
    private Optional<String> story = Optional.empty();

    /** When it was asked. */
    private float since;

    /** Waits at most {@code ticks} for each answer. */
    public PendingAskState(int ticks) {
        this.ticks = ticks;
    }

    /** Remembers that this story was just asked for. */
    public void ask(String storyId, float now) {
        story = Optional.of(storyId);
        since = now;
    }

    /** True while an answer about this story is still expected. */
    public boolean awaits(String storyId, float now) {
        return story.filter(storyId::equals).isPresent() && now - since <= ticks;
    }

    /** Stops waiting, after the answer or a fresh start. */
    public void clear() {
        story = Optional.empty();
    }
}

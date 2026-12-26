package com.equivalentaccess.features.bestiary.domain.queues;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * The creatures still to be learned, each once. What a player opened goes to the front, so that the
 * page being read never waits behind hundreds of others.
 */
public final class SurveyQueue {
    /** The creatures to learn, next first. */
    private final Deque<String> order = new ArrayDeque<>();

    /** The same creatures, to keep each in the queue once. */
    private final Set<String> waiting = new HashSet<>();

    /** Waits its turn, unless it is waiting already. */
    public void want(String entityId) {
        if (waiting.add(entityId)) order.addLast(entityId);
    }

    /** Goes to the front, whether it was waiting or not. */
    public void first(String entityId) {
        if (!waiting.add(entityId)) order.remove(entityId);
        order.addFirst(entityId);
    }

    /** Takes the one to learn now. */
    public Optional<String> next() {
        Optional<String> id = Optional.ofNullable(order.pollFirst());
        id.ifPresent(waiting::remove);
        return id;
    }

    /** Forgets everything waiting. */
    public void clear() {
        order.clear();
        waiting.clear();
    }
}

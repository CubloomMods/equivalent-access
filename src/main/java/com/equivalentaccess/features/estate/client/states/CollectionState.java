package com.equivalentaccess.features.estate.client.states;

import java.util.Optional;

/**
 * A collection the player asked for.
 *
 * @param holding the one collected, or empty for all of them
 * @param amount what was waiting to be collected there
 * @param balance the balance before it
 * @param fromX where the button is, from the window's left edge
 * @param fromY the same from its top edge
 */
public record CollectionState(
        Optional<String> holding, long amount, long balance, int fromX, int fromY) {}

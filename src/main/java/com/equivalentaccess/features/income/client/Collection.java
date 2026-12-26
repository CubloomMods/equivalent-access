package com.equivalentaccess.features.income.client;

/**
 * A collection the player asked for.
 *
 * @param waiting what was waiting to be collected
 * @param balance the balance before it
 * @param fromX where the button is, from the window's left edge
 * @param fromY the same from its top edge
 */
record Collection(long waiting, long balance, int fromX, int fromY) {}

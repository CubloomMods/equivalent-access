package com.equivalentaccess.features.bestiary.domain.entities;

/**
 * What a creature's line in the list counts toward.
 *
 * @param done kills so far
 * @param whole kills the bar is full at, 0 for no bar
 * @param title the milestone worked toward, or the last one reached; empty for none
 * @param unlocking whether the bar is toward the sigil, not a milestone
 */
public record RowBarEntity(int done, int whole, String title, boolean unlocking) {}

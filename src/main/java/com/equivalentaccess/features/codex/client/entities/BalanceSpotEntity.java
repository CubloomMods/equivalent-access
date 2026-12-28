package com.equivalentaccess.features.codex.client.entities;

/**
 * Where a page wrote a balance this frame, on the screen.
 *
 * @param amount the copper it stands for
 * @param left its left edge
 * @param top its top edge
 * @param width how wide the writing is
 */
public record BalanceSpotEntity(long amount, int left, int top, int width) {}

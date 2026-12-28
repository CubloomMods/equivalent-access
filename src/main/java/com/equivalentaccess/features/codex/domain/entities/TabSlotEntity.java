package com.equivalentaccess.features.codex.domain.entities;

/**
 * Where one tab lies along the row.
 *
 * @param x from the row's left edge
 * @param width how wide the tab is drawn and clicked
 */
public record TabSlotEntity(int x, int width) {}

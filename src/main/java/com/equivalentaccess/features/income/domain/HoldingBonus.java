package com.equivalentaccess.features.income.domain;

/**
 * A reward for owning many of one holding: from then on they all pay more. Bonuses multiply each
 * other.
 *
 * @param at how many must be owned
 * @param times what their income is multiplied by
 */
public record HoldingBonus(int at, int times) {}

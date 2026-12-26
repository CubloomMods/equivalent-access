package com.equivalentaccess.features.income.domain;

/**
 * What a balance buys of one holding.
 *
 * @param count how many
 * @param copper what they cost together
 */
public record Quote(int count, long copper) {}

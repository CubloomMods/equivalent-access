package com.equivalentaccess.features.estate.domain.entities;

/**
 * What a balance buys of one holding.
 *
 * @param count how many
 * @param amount what they cost together
 */
public record QuoteEntity(int count, long amount) {}

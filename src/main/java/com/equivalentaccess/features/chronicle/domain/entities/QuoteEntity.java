package com.equivalentaccess.features.chronicle.domain.entities;

/**
 * What a balance buys of one story.
 *
 * @param count how many
 * @param amount what they cost together
 */
public record QuoteEntity(int count, long amount) {}

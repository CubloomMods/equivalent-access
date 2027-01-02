package com.equivalentaccess.shared.settings.entities;

/**
 * What a number game rule starts from and may be.
 *
 * @param start the value a new world has
 * @param most the largest value it takes; the smallest is 0
 */
public record PercentRuleEntity(int start, int most) {}

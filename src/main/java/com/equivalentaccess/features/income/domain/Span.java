package com.equivalentaccess.features.income.domain;

import com.equivalentaccess.core.constants.Enums;

/**
 * A wait as a player reads it.
 *
 * @param amount how many of the unit, rounded up
 * @param unit minutes, hours or days
 */
public record Span(long amount, Enums.SpanUnit unit) {}

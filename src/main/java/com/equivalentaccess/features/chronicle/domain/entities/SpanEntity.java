package com.equivalentaccess.features.chronicle.domain.entities;

import com.equivalentaccess.core.constants.Enums;

/**
 * A wait as a player reads it.
 *
 * @param amount how many of the unit, rounded up
 * @param unit minutes, hours or days
 */
public record SpanEntity(long amount, Enums.SpanUnit unit) {}

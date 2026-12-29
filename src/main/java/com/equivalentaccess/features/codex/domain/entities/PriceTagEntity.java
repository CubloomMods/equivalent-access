package com.equivalentaccess.features.codex.domain.entities;

import com.equivalentaccess.core.constants.Enums;

/** One line of a price tooltip: which price, and the amount. */
public record PriceTagEntity(Enums.PriceLine line, long amount) {}

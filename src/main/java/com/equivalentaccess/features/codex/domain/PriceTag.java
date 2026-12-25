package com.equivalentaccess.features.codex.domain;

import com.equivalentaccess.core.constants.Enums;

/** One line of a price tooltip: which price, and the copper. */
public record PriceTag(Enums.PriceLine line, long copper) {}

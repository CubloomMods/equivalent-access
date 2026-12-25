package com.equivalentaccess.features.shop.domain;

import com.equivalentaccess.features.condition.domain.FactSource;

/**
 * What an entry costs one player. The server works it out from the player's own data every time it
 * shows or sells the entry.
 */
public sealed interface Price permits FixedPrice, PerMissingPrice {
    /** The price in coins for the player the facts describe. */
    long of(FactSource facts);
}

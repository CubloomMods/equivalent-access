package com.equivalentaccess.features.codex.shop.domain.entities;

import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;

/**
 * What an entry costs one player. The server works it out from the player's own data every time it
 * shows or sells the entry.
 */
public sealed interface PriceEntity permits FixedPriceEntity, PerMissingPriceEntity {
    /** The price in coins for the player the facts describe. */
    long of(FactGateway facts);
}

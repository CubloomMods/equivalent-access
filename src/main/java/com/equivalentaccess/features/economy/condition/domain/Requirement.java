package com.equivalentaccess.features.economy.condition.domain;

import java.util.Optional;

/**
 * A condition that may be demanded of a player, such as before a shop entry can be bought. Every
 * reason comes in two sizes: a sentence and a brief form.
 */
public sealed interface Requirement
        permits StatRequirement,
                MinimumRequirement,
                BelowRequirement,
                KnownRequirement,
                LacksRequirement {
    /** Why this is not met for the player the facts describe; empty when it is. */
    Optional<UnmetRequirement> unmet(FactSource facts);
}

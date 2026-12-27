package com.equivalentaccess.features.economy.domain.entities;

import com.equivalentaccess.features.economy.domain.gateways.FactGateway;
import java.util.Optional;

/**
 * A condition that may be demanded of a player, such as before a shop entry can be bought. Every
 * reason comes in two sizes: a sentence and a brief form.
 */
public sealed interface RequirementEntity
        permits StatRequirementEntity,
                MinimumRequirementEntity,
                BelowRequirementEntity,
                KnownRequirementEntity,
                LacksRequirementEntity {
    /** Why this is not met for the player the facts describe; empty when it is. */
    Optional<UnmetRequirementEntity> unmet(FactGateway facts);

    /** How far the player is towards it, met or not. */
    RequirementStandingEntity standing(FactGateway facts);
}

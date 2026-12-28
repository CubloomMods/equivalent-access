package com.equivalentaccess.features.economy.domain.entities;

import com.equivalentaccess.features.economy.domain.gateways.FactGateway;
import java.util.Optional;

/**
 * {@code value} must not be in a list fact yet, which keeps a player from paying for something they
 * already have.
 */
public record LacksRequirementEntity(String fact, String value, String reason)
        implements RequirementEntity {
    /** Unmet once the value is in the list. */
    @Override
    public Optional<UnmetRequirementEntity> unmet(FactGateway facts) {
        return facts.values(fact).contains(value)
                ? Optional.of(new UnmetRequirementEntity(reason, reason))
                : Optional.empty();
    }

    /** How far the player is, as two whole numbers. */
    @Override
    public RequirementStandingEntity standing(FactGateway facts) {
        boolean met = unmet(facts).isEmpty();
        return new RequirementStandingEntity("fact", reason, met ? 1 : 0, 1, met);
    }
}

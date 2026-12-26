package com.equivalentaccess.features.economy.condition.domain.entities;

import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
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
}

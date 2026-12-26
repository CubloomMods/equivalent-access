package com.equivalentaccess.features.economy.condition.domain.entities;

import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import java.util.Optional;

/**
 * A numeric fact must stay below {@code max}; missing data counts as 0. {@code label} is the reason
 * shown when it does not, and {@code brief} its short form.
 */
public record BelowRequirementEntity(String fact, double max, String label, String brief)
        implements RequirementEntity {
    /** Unmet once the fact reaches {@code max}. */
    @Override
    public Optional<UnmetRequirementEntity> unmet(FactGateway facts) {
        if (facts.number(fact).orElse(0) < max) return Optional.empty();
        return Optional.of(new UnmetRequirementEntity(label, brief));
    }
}

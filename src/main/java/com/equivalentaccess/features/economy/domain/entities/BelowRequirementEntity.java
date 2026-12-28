package com.equivalentaccess.features.economy.domain.entities;

import com.equivalentaccess.features.economy.domain.gateways.FactGateway;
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

    /** How far the player is, as two whole numbers. */
    @Override
    public RequirementStandingEntity standing(FactGateway facts) {
        boolean met = unmet(facts).isEmpty();
        return new RequirementStandingEntity("fact", label, met ? 1 : 0, 1, met);
    }
}

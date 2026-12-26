package com.equivalentaccess.features.economy.condition.domain;

import java.util.Optional;

/**
 * A numeric fact must stay below {@code max}; missing data counts as 0. {@code label} is the reason
 * shown when it does not, and {@code brief} its short form.
 */
public record BelowRequirement(String fact, double max, String label, String brief)
        implements Requirement {
    /** Unmet once the fact reaches {@code max}. */
    @Override
    public Optional<UnmetRequirement> unmet(FactSource facts) {
        if (facts.number(fact).orElse(0) < max) return Optional.empty();
        return Optional.of(new UnmetRequirement(label, brief));
    }
}

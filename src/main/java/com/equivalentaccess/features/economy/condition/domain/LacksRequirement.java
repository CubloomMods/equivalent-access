package com.equivalentaccess.features.economy.condition.domain;

import java.util.Optional;

/**
 * {@code value} must not be in a list fact yet, which keeps a player from paying for something they
 * already have.
 */
public record LacksRequirement(String fact, String value, String reason) implements Requirement {
    /** Unmet once the value is in the list. */
    @Override
    public Optional<UnmetRequirement> unmet(FactSource facts) {
        return facts.values(fact).contains(value)
                ? Optional.of(new UnmetRequirement(reason, reason))
                : Optional.empty();
    }
}

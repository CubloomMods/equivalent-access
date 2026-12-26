package com.equivalentaccess.features.economy.condition.domain.entities;

import com.equivalentaccess.features.economy.condition.domain.formatters.RequirementNumberFormatter;
import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * A numeric fact must be at least {@code min}, such as proficiency in a school of magic. {@code
 * brief} names it in a few letters.
 */
public record MinimumRequirementEntity(String fact, double min, String label, String brief)
        implements RequirementEntity {
    /** Unmet while the fact is missing or below {@code min}. */
    @Override
    public Optional<UnmetRequirementEntity> unmet(FactGateway facts) {
        OptionalDouble have = facts.number(fact);
        if (have.isPresent() && have.getAsDouble() >= min) return Optional.empty();
        String sentence =
                "Needs "
                        + label
                        + " "
                        + RequirementNumberFormatter.plain(min)
                        + " (you have "
                        + RequirementNumberFormatter.plain(have.orElse(0))
                        + ")";
        return Optional.of(
                new UnmetRequirementEntity(
                        sentence, brief + " " + RequirementNumberFormatter.plain(min)));
    }
}

package com.equivalentaccess.features.economy.condition.domain;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * A numeric fact must be at least {@code min}, such as proficiency in a school of magic. {@code
 * brief} names it in a few letters.
 */
public record MinimumRequirement(String fact, double min, String label, String brief)
        implements Requirement {
    /** Unmet while the fact is missing or below {@code min}. */
    @Override
    public Optional<UnmetRequirement> unmet(FactSource facts) {
        OptionalDouble have = facts.number(fact);
        if (have.isPresent() && have.getAsDouble() >= min) return Optional.empty();
        String sentence =
                "Needs "
                        + label
                        + " "
                        + Numbers.plain(min)
                        + " (you have "
                        + Numbers.plain(have.orElse(0))
                        + ")";
        return Optional.of(new UnmetRequirement(sentence, brief + " " + Numbers.plain(min)));
    }
}

package com.equivalentaccess.features.economy.condition.domain;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/** At least {@code count} of the values in {@code of} must be present in a list fact. */
public record KnownRequirement(String fact, int count, List<String> of, String label, String brief)
        implements Requirement {
    /** Keeps its own copy of the listed values. */
    public KnownRequirement {
        of = List.copyOf(of);
    }

    /** How many are needed: never more than the list has. */
    public int needed() {
        return Math.min(count, of.size());
    }

    /** How many of the listed values the player has. */
    public int have(FactSource facts) {
        Set<String> present = facts.values(fact);
        return (int) of.stream().filter(present::contains).count();
    }

    /** Unmet while fewer than {@link #needed()} values are present. */
    @Override
    public Optional<UnmetRequirement> unmet(FactSource facts) {
        int have = have(facts);
        if (have >= needed()) return Optional.empty();
        String sentence = "Needs " + needed() + " " + label + " (you know " + have + ")";
        return Optional.of(new UnmetRequirement(sentence, brief));
    }
}

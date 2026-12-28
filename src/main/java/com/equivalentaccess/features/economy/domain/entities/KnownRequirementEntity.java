package com.equivalentaccess.features.economy.domain.entities;

import com.equivalentaccess.features.economy.domain.gateways.FactGateway;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** At least {@code count} of the values in {@code of} must be present in a list fact. */
public record KnownRequirementEntity(
        String fact, int count, List<String> of, String label, String brief)
        implements RequirementEntity {
    /** Keeps its own copy of the listed values. */
    public KnownRequirementEntity {
        of = List.copyOf(of);
    }

    /** How many are needed: never more than the list has. */
    public int needed() {
        return Math.min(count, of.size());
    }

    /** How many of the listed values the player has. */
    public int have(FactGateway facts) {
        Set<String> present = facts.values(fact);
        return (int) of.stream().filter(present::contains).count();
    }

    /** Unmet while fewer than {@link #needed()} values are present. */
    @Override
    public Optional<UnmetRequirementEntity> unmet(FactGateway facts) {
        int have = have(facts);
        if (have >= needed()) return Optional.empty();
        String sentence = "Needs " + needed() + " " + label + " (you know " + have + ")";
        return Optional.of(new UnmetRequirementEntity(sentence, brief));
    }

    /** How far the player is, as two whole numbers. */
    @Override
    public RequirementStandingEntity standing(FactGateway facts) {
        return new RequirementStandingEntity(
                "fact", label, have(facts), needed(), unmet(facts).isEmpty());
    }
}

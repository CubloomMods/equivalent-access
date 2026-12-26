package com.equivalentaccess.features.economy.condition.domain;

import java.util.List;
import java.util.Optional;

/** Questions about a list of requirements as a whole. */
public final class Requirements {
    /** Holds functions only: never made. */
    private Requirements() {}

    /** The full reason of the first unmet requirement; empty when all are met. */
    public static Optional<String> firstUnmet(List<Requirement> requirements, FactSource facts) {
        return first(requirements, facts).map(UnmetRequirement::full);
    }

    /** The same reason in its brief form, for narrow places. */
    public static Optional<String> firstUnmetBrief(
            List<Requirement> requirements, FactSource facts) {
        return first(requirements, facts).map(UnmetRequirement::brief);
    }

    /** True when a "lacks" requirement fails: the player already has what is offered. */
    public static boolean isOwned(List<Requirement> requirements, FactSource facts) {
        return requirements.stream()
                .anyMatch(r -> r instanceof LacksRequirement && r.unmet(facts).isPresent());
    }

    /** The first requirement not met, if any. */
    private static Optional<UnmetRequirement> first(
            List<Requirement> requirements, FactSource facts) {
        for (Requirement requirement : requirements) {
            Optional<UnmetRequirement> reason = requirement.unmet(facts);
            if (reason.isPresent()) return reason;
        }
        return Optional.empty();
    }
}

package com.equivalentaccess.features.condition.domain;

import java.util.List;
import java.util.Optional;

/** Questions about a list of requirements as a whole. */
public final class Requirements {
    private Requirements() {}

    /** The full reason of the first unmet requirement, or an empty string when all are met. */
    public static String firstUnmet(List<Requirement> requirements, FactSource facts) {
        return first(requirements, facts).map(UnmetRequirement::full).orElse("");
    }

    /** The same reason in its brief form, for narrow places. */
    public static String firstUnmetBrief(List<Requirement> requirements, FactSource facts) {
        return first(requirements, facts).map(UnmetRequirement::brief).orElse("");
    }

    /** True when a "lacks" requirement fails: the player already has what is offered. */
    public static boolean isOwned(List<Requirement> requirements, FactSource facts) {
        return requirements.stream()
                .anyMatch(r -> r instanceof LacksRequirement && r.unmet(facts).isPresent());
    }

    private static Optional<UnmetRequirement> first(
            List<Requirement> requirements, FactSource facts) {
        for (Requirement requirement : requirements) {
            Optional<UnmetRequirement> reason = requirement.unmet(facts);
            if (reason.isPresent()) return reason;
        }
        return Optional.empty();
    }
}

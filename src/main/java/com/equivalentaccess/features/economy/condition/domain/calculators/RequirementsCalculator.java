package com.equivalentaccess.features.economy.condition.domain.calculators;

import com.equivalentaccess.features.economy.condition.domain.entities.LacksRequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.RequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.UnmetRequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import java.util.List;
import java.util.Optional;

/** Questions about a list of requirements as a whole. */
public final class RequirementsCalculator {
    /** Holds functions only: never made. */
    private RequirementsCalculator() {}

    /** The full reason of the first unmet requirement; empty when all are met. */
    public static Optional<String> firstUnmet(
            List<RequirementEntity> requirements, FactGateway facts) {
        return first(requirements, facts).map(UnmetRequirementEntity::full);
    }

    /** The same reason in its brief form, for narrow places. */
    public static Optional<String> firstUnmetBrief(
            List<RequirementEntity> requirements, FactGateway facts) {
        return first(requirements, facts).map(UnmetRequirementEntity::brief);
    }

    /** True when a "lacks" requirement fails: the player already has what is offered. */
    public static boolean isOwned(List<RequirementEntity> requirements, FactGateway facts) {
        return requirements.stream()
                .anyMatch(r -> r instanceof LacksRequirementEntity && r.unmet(facts).isPresent());
    }

    /** The first requirement not met, if any. */
    private static Optional<UnmetRequirementEntity> first(
            List<RequirementEntity> requirements, FactGateway facts) {
        for (RequirementEntity requirement : requirements) {
            Optional<UnmetRequirementEntity> reason = requirement.unmet(facts);
            if (reason.isPresent()) return reason;
        }
        return Optional.empty();
    }
}

package com.equivalentaccess.features.milestones.domain.entities;

import com.equivalentaccess.features.economy.condition.domain.calculators.RequirementsCalculator;
import com.equivalentaccess.features.economy.condition.domain.entities.RequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.StatRequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import java.util.List;
import java.util.Optional;

/**
 * Something a player achieves once.
 *
 * @param requires every condition that must hold, the first one being what progress counts
 * @param knowledgeSet a set the player learns
 * @param commands run as the server, with %player% replaced
 * @param message shown to the player
 * @param task the code of the FTB Quests custom task this completes
 */
public record MilestoneEntity(
        String id,
        List<RequirementEntity> requires,
        Optional<String> knowledgeSet,
        List<String> commands,
        Optional<String> message,
        Optional<String> task) {
    /** Keeps its own copies of the lists. */
    public MilestoneEntity {
        requires = List.copyOf(requires);
        commands = List.copyOf(commands);
    }

    /** True when a condition reads the player's saved data, not only a statistic. */
    public boolean readsPlayerData() {
        return requires.stream().anyMatch(r -> !(r instanceof StatRequirementEntity));
    }

    /** How far the player is towards the first condition. */
    public ProgressEntity progress(FactGateway facts) {
        return ProgressEntity.of(requires, facts);
    }

    /** True when every condition holds. */
    public boolean reachedBy(FactGateway facts) {
        return RequirementsCalculator.firstUnmet(requires, facts).isEmpty();
    }
}

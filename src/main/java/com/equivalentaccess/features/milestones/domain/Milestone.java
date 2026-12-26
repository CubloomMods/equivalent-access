package com.equivalentaccess.features.milestones.domain;

import com.equivalentaccess.features.economy.condition.domain.FactSource;
import com.equivalentaccess.features.economy.condition.domain.Requirement;
import com.equivalentaccess.features.economy.condition.domain.Requirements;
import com.equivalentaccess.features.economy.condition.domain.StatRequirement;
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
public record Milestone(
        String id,
        List<Requirement> requires,
        Optional<String> knowledgeSet,
        List<String> commands,
        Optional<String> message,
        Optional<String> task) {
    /** Keeps its own copies of the lists. */
    public Milestone {
        requires = List.copyOf(requires);
        commands = List.copyOf(commands);
    }

    /** True when a condition reads the player's saved data, not only a statistic. */
    public boolean readsPlayerData() {
        return requires.stream().anyMatch(r -> !(r instanceof StatRequirement));
    }

    /** How far the player is towards the first condition. */
    public Progress progress(FactSource facts) {
        return Progress.of(requires, facts);
    }

    /** True when every condition holds. */
    public boolean reachedBy(FactSource facts) {
        return Requirements.firstUnmet(requires, facts).isEmpty();
    }
}

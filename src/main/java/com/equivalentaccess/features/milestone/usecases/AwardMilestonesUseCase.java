package com.equivalentaccess.features.milestone.usecases;

import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.condition.domain.FactSource;
import com.equivalentaccess.features.milestone.domain.Milestone;
import com.equivalentaccess.features.milestone.domain.MilestoneRepository;
import com.equivalentaccess.features.milestone.domain.MilestoneRewards;
import com.equivalentaccess.features.milestone.domain.MilestoneSet;
import java.util.ArrayList;
import java.util.List;

/** Grants a player each milestone they have reached, once. */
public final class AwardMilestonesUseCase {
    /** The pack's milestones. */
    private final MilestoneRepository milestones;

    /** Awards the milestones of {@code milestones}. */
    public AwardMilestonesUseCase(MilestoneRepository milestones) {
        this.milestones = milestones;
    }

    /** Checks the pending milestones and returns the ids granted now. */
    public List<String> execute(AwardMilestonesParams params) {
        MilestoneSet set = milestones.current();
        List<Milestone> pending =
                set.pending(params.reached().ids(), params.statistics(), params.savedData());
        if (pending.isEmpty()) return List.of();
        FactSource facts = params.facts().apply(set.facts());
        List<String> granted = new ArrayList<>();
        for (Milestone m : pending) {
            if (!m.reachedBy(facts)) continue;
            // Recorded before the rewards, so a failing reward is not granted again and again.
            params.reached().add(m.id());
            ModConstants.LOG.info("Milestone '{}' reached", m.id());
            reward(params.rewards(), m);
            granted.add(m.id());
        }
        return granted;
    }

    /** Gives a milestone's knowledge and commands. */
    private static void reward(MilestoneRewards rewards, Milestone m) {
        m.knowledgeSet()
                .filter(set -> !rewards.learn(set))
                .ifPresent(set ->
                        ModConstants.LOG.warn(
                                "Milestone '{}': unknown knowledge set '{}'", m.id(), set));
        m.commands().forEach(rewards::run);
        m.message().ifPresent(rewards::say);
    }
}

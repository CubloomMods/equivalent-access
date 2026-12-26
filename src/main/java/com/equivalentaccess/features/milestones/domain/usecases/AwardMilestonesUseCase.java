package com.equivalentaccess.features.milestones.domain.usecases;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import com.equivalentaccess.features.milestones.domain.entities.MilestoneEntity;
import com.equivalentaccess.features.milestones.domain.entities.MilestoneSetEntity;
import com.equivalentaccess.features.milestones.domain.gateways.MilestoneRewardsGateway;
import com.equivalentaccess.features.milestones.domain.repositories.MilestoneRepository;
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
        MilestoneSetEntity set = milestones.current();
        List<MilestoneEntity> pending =
                set.pending(params.reached().ids(), params.statistics(), params.savedData());
        if (pending.isEmpty()) return List.of();
        FactGateway facts = params.facts().apply(set.facts());
        List<String> granted = new ArrayList<>();
        for (MilestoneEntity m : pending) {
            if (!m.reachedBy(facts)) continue;
            // Recorded before the rewards, so a failing reward is not granted again and again.
            params.reached().add(m.id());
            Constants.Mod.LOG.info("Milestone '{}' reached", m.id());
            reward(params.rewards(), m);
            granted.add(m.id());
        }
        return granted;
    }

    /** Gives a milestone's knowledge and commands. */
    private static void reward(MilestoneRewardsGateway rewards, MilestoneEntity m) {
        m.knowledgeSet()
                .filter(set -> !rewards.learn(set))
                .ifPresent(set ->
                        Constants.Mod.LOG.warn(
                                "Milestone '{}': unknown knowledge set '{}'", m.id(), set));
        m.commands().forEach(rewards::run);
        m.message().ifPresent(rewards::say);
    }
}

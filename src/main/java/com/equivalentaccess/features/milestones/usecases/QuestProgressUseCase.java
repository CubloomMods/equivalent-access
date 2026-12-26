package com.equivalentaccess.features.milestones.usecases;

import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import com.equivalentaccess.features.milestones.domain.Milestone;
import com.equivalentaccess.features.milestones.domain.MilestoneRepository;
import com.equivalentaccess.features.milestones.domain.MilestoneSet;
import com.equivalentaccess.features.milestones.domain.Progress;
import java.util.List;
import java.util.Optional;

/** How far a player is towards a quest task that milestones complete. */
public final class QuestProgressUseCase {
    /** The pack's milestones. */
    private final MilestoneRepository milestones;

    /** Follows the milestones of {@code milestones}. */
    public QuestProgressUseCase(MilestoneRepository milestones) {
        this.milestones = milestones;
    }

    /** The furthest of the ways to reach the task's goal; empty when no milestone names it. */
    public Optional<Progress> execute(QuestProgressParams params) {
        MilestoneSet set = milestones.current();
        List<Milestone> named = set.forTask(params.taskCode());
        if (named.isEmpty()) return Optional.empty();
        FactGateway facts = params.facts().apply(set.facts());
        return Optional.of(Progress.best(named.stream().map(m -> m.progress(facts)).toList()));
    }
}

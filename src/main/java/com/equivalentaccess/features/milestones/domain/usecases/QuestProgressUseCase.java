package com.equivalentaccess.features.milestones.domain.usecases;

import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import com.equivalentaccess.features.milestones.domain.entities.MilestoneEntity;
import com.equivalentaccess.features.milestones.domain.entities.MilestoneSetEntity;
import com.equivalentaccess.features.milestones.domain.entities.ProgressEntity;
import com.equivalentaccess.features.milestones.domain.repositories.MilestoneRepository;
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
    public Optional<ProgressEntity> execute(QuestProgressParams params) {
        MilestoneSetEntity set = milestones.current();
        List<MilestoneEntity> named = set.forTask(params.taskCode());
        if (named.isEmpty()) return Optional.empty();
        FactGateway facts = params.facts().apply(set.facts());
        return Optional.of(
                ProgressEntity.best(named.stream().map(m -> m.progress(facts)).toList()));
    }
}

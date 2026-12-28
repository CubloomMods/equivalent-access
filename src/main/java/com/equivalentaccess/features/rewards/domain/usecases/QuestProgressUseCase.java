package com.equivalentaccess.features.rewards.domain.usecases;

import com.equivalentaccess.features.economy.domain.gateways.FactGateway;
import com.equivalentaccess.features.rewards.domain.entities.ProgressEntity;
import com.equivalentaccess.features.rewards.domain.entities.RewardEntity;
import com.equivalentaccess.features.rewards.domain.entities.RewardSetEntity;
import com.equivalentaccess.features.rewards.domain.repositories.RewardRepository;
import java.util.List;
import java.util.Optional;

/** How far a player is towards a quest task that rewards complete. */
public final class QuestProgressUseCase {
    /** The pack's rewards. */
    private final RewardRepository rewards;

    /** Follows the rewards of {@code rewards}. */
    public QuestProgressUseCase(RewardRepository rewards) {
        this.rewards = rewards;
    }

    /** The furthest of the ways to reach the task's goal; empty when no reward names it. */
    public Optional<ProgressEntity> execute(QuestProgressParams params) {
        RewardSetEntity set = rewards.current();
        List<RewardEntity> named = set.forTask(params.taskCode());
        if (named.isEmpty()) return Optional.empty();
        FactGateway facts = params.facts().apply(set.facts());
        return Optional.of(
                ProgressEntity.best(named.stream().map(m -> m.progress(facts)).toList()));
    }
}

package com.equivalentaccess.features.rewards.domain.usecases;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.domain.gateways.FactGateway;
import com.equivalentaccess.features.rewards.domain.entities.RewardEntity;
import com.equivalentaccess.features.rewards.domain.entities.RewardSetEntity;
import com.equivalentaccess.features.rewards.domain.gateways.RewardDeliveryGateway;
import com.equivalentaccess.features.rewards.domain.repositories.RewardRepository;
import java.util.ArrayList;
import java.util.List;

/** Grants a player each reward they have reached, once. */
public final class AwardRewardsUseCase {
    /** The pack's rewards. */
    private final RewardRepository rewards;

    /** Awards the rewards of {@code rewards}. */
    public AwardRewardsUseCase(RewardRepository rewards) {
        this.rewards = rewards;
    }

    /** Checks the pending rewards and returns the ids granted now. */
    public List<String> execute(AwardRewardsParams params) {
        RewardSetEntity set = rewards.current();
        List<RewardEntity> pending =
                set.pending(params.reached().ids(), params.statistics(), params.savedData());
        if (pending.isEmpty()) return List.of();
        FactGateway facts = params.facts().apply(set.facts());
        List<String> granted = new ArrayList<>();
        for (RewardEntity m : pending) {
            if (!m.reachedBy(facts)) continue;
            // Recorded before the rewards, so a failing reward is not granted again and again.
            params.reached().add(m.id());
            Constants.Mod.LOG.info("Reward '{}' reached", m.id());
            reward(params.delivery(), m);
            granted.add(m.id());
        }
        return granted;
    }

    /** Gives a reward's knowledge and commands. */
    private static void reward(RewardDeliveryGateway delivery, RewardEntity m) {
        m.knowledgeSet()
                .filter(set -> !delivery.learn(set))
                .ifPresent(set ->
                        Constants.Mod.LOG.warn(
                                "Reward '{}': unknown knowledge set '{}'", m.id(), set));
        m.commands().forEach(delivery::run);
        m.message().ifPresent(delivery::say);
    }
}

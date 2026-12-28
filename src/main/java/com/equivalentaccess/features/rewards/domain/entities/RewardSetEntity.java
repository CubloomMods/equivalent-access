package com.equivalentaccess.features.rewards.domain.entities;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The rewards of a pack, and the facts their conditions may read. */
public record RewardSetEntity(Map<String, String> facts, List<RewardEntity> rewards) {
    /** Keeps its own copies of the collections. */
    public RewardSetEntity {
        facts = Map.copyOf(facts);
        rewards = List.copyOf(rewards);
    }

    /** The rewards that complete the quest task with this code. */
    public List<RewardEntity> forTask(String taskCode) {
        return rewards.stream()
                .filter(m -> m.task().map(taskCode::equalsIgnoreCase).orElse(false))
                .toList();
    }

    /**
     * The rewards not yet reached, limited to the kinds this pass checks: statistics are cheap and
     * checked often, saved data less often.
     */
    public List<RewardEntity> pending(Set<String> reached, boolean statistics, boolean savedData) {
        List<RewardEntity> out = new ArrayList<>();
        for (RewardEntity m : rewards) {
            if (reached.contains(m.id())) continue;
            if (m.readsPlayerData() ? savedData : statistics) out.add(m);
        }
        return out;
    }
}

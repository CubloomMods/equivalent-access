package com.equivalentaccess.features.milestones.domain.entities;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The milestones of a pack, and the facts their conditions may read. */
public record MilestoneSetEntity(Map<String, String> facts, List<MilestoneEntity> milestones) {
    /** Keeps its own copies of the collections. */
    public MilestoneSetEntity {
        facts = Map.copyOf(facts);
        milestones = List.copyOf(milestones);
    }

    /** The milestones that complete the quest task with this code. */
    public List<MilestoneEntity> forTask(String taskCode) {
        return milestones.stream()
                .filter(m -> m.task().map(taskCode::equalsIgnoreCase).orElse(false))
                .toList();
    }

    /**
     * The milestones not yet reached, limited to the kinds this pass checks: statistics are cheap
     * and checked often, saved data less often.
     */
    public List<MilestoneEntity> pending(
            Set<String> reached, boolean statistics, boolean savedData) {
        List<MilestoneEntity> out = new ArrayList<>();
        for (MilestoneEntity m : milestones) {
            if (reached.contains(m.id())) continue;
            if (m.readsPlayerData() ? savedData : statistics) out.add(m);
        }
        return out;
    }
}

package com.equivalentaccess.features.milestones.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The milestones of a pack, and the facts their conditions may read. */
public record MilestoneSet(Map<String, String> facts, List<Milestone> milestones) {
    /** Keeps its own copies of the collections. */
    public MilestoneSet {
        facts = Map.copyOf(facts);
        milestones = List.copyOf(milestones);
    }

    /** The milestones that complete the quest task with this code. */
    public List<Milestone> forTask(String taskCode) {
        return milestones.stream()
                .filter(m -> m.task().map(taskCode::equalsIgnoreCase).orElse(false))
                .toList();
    }

    /**
     * The milestones not yet reached, limited to the kinds this pass checks: statistics are cheap
     * and checked often, saved data less often.
     */
    public List<Milestone> pending(Set<String> reached, boolean statistics, boolean savedData) {
        List<Milestone> out = new ArrayList<>();
        for (Milestone m : milestones) {
            if (reached.contains(m.id())) continue;
            if (m.readsPlayerData() ? savedData : statistics) out.add(m);
        }
        return out;
    }
}

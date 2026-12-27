package com.equivalentaccess.features.skills.domain.entities;

import java.util.List;

/**
 * One rank as a player is shown it.
 *
 * @param sealed whether a seal stands before it
 */
public record RankViewEntity(
        String name,
        int color,
        boolean sealed,
        boolean open,
        long price,
        List<String> missing,
        boolean buyable,
        List<SkillViewEntity> skills) {
    /** Keeps its own copies of the lists. */
    public RankViewEntity {
        missing = List.copyOf(missing);
        skills = List.copyOf(skills);
    }
}

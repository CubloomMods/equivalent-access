package com.equivalentaccess.features.skills.domain.entities;

import java.util.List;

/**
 * One rank as a player is shown it.
 *
 * @param sealed whether a seal stands before it
 * @param earned whether that seal is only earned, never sold
 */
public record RankViewEntity(
        String name,
        int color,
        boolean sealed,
        boolean open,
        long price,
        List<NeedEntity> needs,
        boolean buyable,
        List<SkillViewEntity> skills,
        boolean earned) {
    /** Keeps its own copies of the lists. */
    public RankViewEntity {
        needs = List.copyOf(needs);
        skills = List.copyOf(skills);
    }

    /** A rank whose seal, if any, is sold. */
    public RankViewEntity(
            String name,
            int color,
            boolean sealed,
            boolean open,
            long price,
            List<NeedEntity> needs,
            boolean buyable,
            List<SkillViewEntity> skills) {
        this(name, color, sealed, open, price, needs, buyable, skills, false);
    }

    /** True when the seal or a skill can be bought now. */
    public boolean hasSomethingToBuy() {
        return buyable || skills.stream().anyMatch(SkillViewEntity::buyable);
    }
}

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
        boolean ready,
        List<SkillViewEntity> skills,
        boolean earned,
        String description) {
    /** Keeps its own copies of the lists. */
    public RankViewEntity {
        needs = List.copyOf(needs);
        skills = List.copyOf(skills);
    }

    /** A rank with nothing written about it. */
    public RankViewEntity(
            String name,
            int color,
            boolean sealed,
            boolean open,
            long price,
            List<NeedEntity> needs,
            boolean ready,
            List<SkillViewEntity> skills,
            boolean earned) {
        this(name, color, sealed, open, price, needs, ready, skills, earned, "");
    }

    /** A rank whose seal, if any, is sold. */
    public RankViewEntity(
            String name,
            int color,
            boolean sealed,
            boolean open,
            long price,
            List<NeedEntity> needs,
            boolean ready,
            List<SkillViewEntity> skills) {
        this(name, color, sealed, open, price, needs, ready, skills, false);
    }

    /** Whether the seal can be bought with this many coins. */
    public boolean buyable(long balance) {
        return ready && balance >= price;
    }

    /** True when the seal or a skill can be bought with this many coins. */
    public boolean hasSomethingToBuy(long balance) {
        return buyable(balance) || skills.stream().anyMatch(s -> s.buyable(balance));
    }
}

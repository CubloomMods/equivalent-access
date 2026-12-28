package com.equivalentaccess.features.skills.domain.entities;

import java.util.List;

/**
 * Where one rank stands for one player.
 *
 * @param price what the seal costs now, 0 when there is none
 * @param needs the seal's conditions while it is closed, met or not
 * @param ready the seal can be bought by a player with the coins
 */
public record RankStandingEntity(
        RankEntity rank,
        boolean open,
        long price,
        List<NeedEntity> needs,
        boolean ready,
        List<SkillStandingEntity> skills) {
    /** Keeps its own copies of the lists. */
    public RankStandingEntity {
        needs = List.copyOf(needs);
        skills = List.copyOf(skills);
    }

    /** True when the seal or a skill of this rank can be bought now. */
    public boolean hasSomethingToBuy() {
        return ready || skills.stream().anyMatch(SkillStandingEntity::ready);
    }
}

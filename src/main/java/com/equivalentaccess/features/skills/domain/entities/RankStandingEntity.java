package com.equivalentaccess.features.skills.domain.entities;

import java.util.List;

/**
 * Where one rank stands for one player.
 *
 * @param price what the seal costs now, 0 when there is none
 * @param missing why the seal's conditions are not met, one sentence each
 * @param buyable the seal can be bought now
 */
public record RankStandingEntity(
        RankEntity rank,
        boolean open,
        long price,
        List<String> missing,
        boolean buyable,
        List<SkillStandingEntity> skills) {
    /** Keeps its own copies of the lists. */
    public RankStandingEntity {
        missing = List.copyOf(missing);
        skills = List.copyOf(skills);
    }

    /** True when the seal or a skill of this rank can be bought now. */
    public boolean hasSomethingToBuy() {
        return buyable || skills.stream().anyMatch(SkillStandingEntity::buyable);
    }
}

package com.equivalentaccess.features.skills.domain.entities;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;

/**
 * Where one skill stands for one player.
 *
 * @param needs the earlier skills and conditions, met or not
 * @param buyable it can be bought now, with the coins the player has
 */
public record SkillStandingEntity(
        SkillEntity skill,
        Enums.SkillState state,
        long price,
        List<NeedEntity> needs,
        boolean buyable) {
    /** Keeps its own copies of the lists. */
    public SkillStandingEntity {
        needs = List.copyOf(needs);
    }
}

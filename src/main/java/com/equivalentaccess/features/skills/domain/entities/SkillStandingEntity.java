package com.equivalentaccess.features.skills.domain.entities;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;

/**
 * Where one skill stands for one player.
 *
 * @param missing why its conditions are not met, one sentence each
 * @param buyable it can be bought now, with the coins the player has
 */
public record SkillStandingEntity(
        SkillEntity skill,
        Enums.SkillState state,
        long price,
        List<PrerequisiteEntity> after,
        List<String> missing,
        boolean buyable) {
    /** Keeps its own copies of the lists. */
    public SkillStandingEntity {
        after = List.copyOf(after);
        missing = List.copyOf(missing);
    }
}

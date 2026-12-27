package com.equivalentaccess.features.skills.domain.entities;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;

/**
 * One skill as a player is shown it.
 *
 * @param note a few words on the card, empty when the pack wrote none
 * @param also the id of the second school, empty when there is none
 */
public record SkillViewEntity(
        String id,
        String name,
        String iconJson,
        String note,
        Enums.SkillState state,
        long price,
        List<PrerequisiteEntity> after,
        List<String> missing,
        boolean buyable,
        String also) {
    /** Keeps its own copies of the lists. */
    public SkillViewEntity {
        after = List.copyOf(after);
        missing = List.copyOf(missing);
    }
}

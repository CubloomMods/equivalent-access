package com.equivalentaccess.features.skills.client.entities;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.skills.domain.entities.NeedEntity;
import java.util.List;

/**
 * What the card says of a skill or a seal.
 *
 * @param jump the number of the rank whose seal the button leads to, empty when it leads nowhere
 * @param other the id of the skill's second school, empty when it has none
 * @param extra the words of the pack's button, empty when there is none
 * @param extraSchool the school that button opens, empty when it runs commands
 * @param seal whether it is a rank's seal, titled by the rank's name
 */
public record SkillCardEntity(
        String target,
        String title,
        String iconJson,
        String note,
        boolean seal,
        List<NeedEntity> lines,
        long price,
        Enums.CardButton button,
        String jump,
        String other,
        String extra,
        String extraSchool) {
    /** Keeps its own copy of the lines. */
    public SkillCardEntity {
        lines = List.copyOf(lines);
    }
}

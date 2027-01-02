package com.equivalentaccess.features.skills.client.entities;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.skills.domain.entities.NeedEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillTextEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillViewEntity;
import java.util.List;

/**
 * What the card says of a skill or a seal.
 *
 * @param jump the number of the rank whose seal the button leads to, empty when it leads nowhere
 * @param other the id of the skill's second school, empty when it has none
 * @param extra the words of the pack's button, empty when there is none
 * @param extraSchool the school that button opens, empty when it runs commands
 * @param text what the pack says about it
 * @param unlocks the skills a seal opens, empty for a skill
 * @param color the school's colour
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
        String extraSchool,
        SkillTextEntity text,
        List<SkillViewEntity> unlocks,
        String schoolName,
        String rankName,
        int color) {
    /** Keeps its own copy of the lines. */
    public SkillCardEntity {
        lines = List.copyOf(lines);
        unlocks = List.copyOf(unlocks);
    }
}

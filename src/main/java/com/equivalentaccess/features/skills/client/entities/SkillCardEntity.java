package com.equivalentaccess.features.skills.client.entities;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;

/**
 * What the card says of a skill or a seal.
 *
 * @param jump where the button leads: a rank's number or a school's id
 * @param seal whether it is a rank's seal, titled by the rank's name
 */
public record SkillCardEntity(
        String target,
        String title,
        String iconJson,
        String note,
        boolean seal,
        List<CardLineEntity> lines,
        long price,
        Enums.CardButton button,
        String jump) {
    /** Keeps its own copy of the lines. */
    public SkillCardEntity {
        lines = List.copyOf(lines);
    }
}

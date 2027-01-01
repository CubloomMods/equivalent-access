package com.equivalentaccess.features.skills.domain.entities;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;

/**
 * One skill as a player is shown it.
 *
 * @param note a few words on the card, empty when the pack wrote none
 * @param buttonLabel the words of the pack's button, empty when the skill has none
 * @param buttonSchool the school that button opens, empty when it runs commands
 * @param also the id of the second school, empty when there is none
 */
public record SkillViewEntity(
        String id,
        String name,
        String iconJson,
        String note,
        Enums.SkillState state,
        long price,
        List<NeedEntity> needs,
        boolean ready,
        String also,
        String buttonLabel,
        String buttonSchool,
        SkillTextEntity text) {
    /** Keeps its own copies of the lists. */
    public SkillViewEntity {
        needs = List.copyOf(needs);
    }

    /** A skill with nothing written about it. */
    public SkillViewEntity(
            String id,
            String name,
            String iconJson,
            String note,
            Enums.SkillState state,
            long price,
            List<NeedEntity> needs,
            boolean ready,
            String also,
            String buttonLabel,
            String buttonSchool) {
        this(
                id,
                name,
                iconJson,
                note,
                state,
                price,
                needs,
                ready,
                also,
                buttonLabel,
                buttonSchool,
                SkillTextEntity.NONE);
    }

    /** Whether the skill can be bought with this many coins. */
    public boolean buyable(long balance) {
        return ready && balance >= price;
    }

    /** A skill without a button of the pack. */
    public SkillViewEntity(
            String id,
            String name,
            String iconJson,
            String note,
            Enums.SkillState state,
            long price,
            List<NeedEntity> needs,
            boolean ready,
            String also) {
        this(id, name, iconJson, note, state, price, needs, ready, also, "", "");
    }
}

package com.equivalentaccess.features.skills.domain.entities;

import com.equivalentaccess.features.codex.domain.entities.PriceEntity;
import com.equivalentaccess.features.economy.domain.entities.RequirementEntity;
import java.util.List;
import java.util.Optional;

/**
 * One thing a rank sells.
 *
 * @param iconJson the icon's item stack as the pack wrote it
 * @param after ids of skills of the same school that must be owned first
 * @param commands run when it is bought, as the buyer
 * @param verify while this holds the skill is owned, however it was learned
 * @param reapply the commands run again after a death or a return from the End
 * @param also the id of the second school of the skill
 */
public record SkillEntity(
        String id,
        String name,
        String iconJson,
        Optional<String> note,
        PriceEntity price,
        List<SkillRequirementEntity> requires,
        List<String> after,
        List<String> commands,
        List<RequirementEntity> verify,
        boolean reapply,
        Optional<String> also,
        Optional<SkillButtonEntity> button,
        SkillTextEntity text) {
    /** Keeps its own copies of the lists. */
    public SkillEntity {
        requires = List.copyOf(requires);
        after = List.copyOf(after);
        commands = List.copyOf(commands);
        verify = List.copyOf(verify);
    }

    /** A skill with nothing written about it. */
    public SkillEntity(
            String id,
            String name,
            String iconJson,
            Optional<String> note,
            PriceEntity price,
            List<SkillRequirementEntity> requires,
            List<String> after,
            List<String> commands,
            List<RequirementEntity> verify,
            boolean reapply,
            Optional<String> also,
            Optional<SkillButtonEntity> button) {
        this(
                id,
                name,
                iconJson,
                note,
                price,
                requires,
                after,
                commands,
                verify,
                reapply,
                also,
                button,
                SkillTextEntity.NONE);
    }

    /** A skill without a button of the pack. */
    public SkillEntity(
            String id,
            String name,
            String iconJson,
            Optional<String> note,
            PriceEntity price,
            List<SkillRequirementEntity> requires,
            List<String> after,
            List<String> commands,
            List<RequirementEntity> verify,
            boolean reapply,
            Optional<String> also) {
        this(
                id,
                name,
                iconJson,
                note,
                price,
                requires,
                after,
                commands,
                verify,
                reapply,
                also,
                Optional.empty());
    }
}

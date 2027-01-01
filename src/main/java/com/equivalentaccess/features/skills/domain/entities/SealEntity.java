package com.equivalentaccess.features.skills.domain.entities;

import com.equivalentaccess.features.codex.domain.entities.PriceEntity;
import com.equivalentaccess.features.economy.domain.entities.RequirementEntity;
import java.util.List;

/**
 * What opens a rank.
 *
 * @param verify while this holds the rank is open; without it, the seal is open once bought
 * @param description a text or language key about the rank, empty when not written
 */
public record SealEntity(
        PriceEntity price,
        List<SkillRequirementEntity> requires,
        List<String> commands,
        List<RequirementEntity> verify,
        String description) {
    /** Keeps its own copies of the lists. */
    public SealEntity {
        requires = List.copyOf(requires);
        commands = List.copyOf(commands);
        verify = List.copyOf(verify);
    }

    /** A seal with nothing written about it. */
    public SealEntity(
            PriceEntity price,
            List<SkillRequirementEntity> requires,
            List<String> commands,
            List<RequirementEntity> verify) {
        this(price, requires, commands, verify, "");
    }

    /** A check without commands: buying could not make it hold, so the seal is not sold. */
    public boolean earnedOnly() {
        return commands.isEmpty() && !verify.isEmpty();
    }
}

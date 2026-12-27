package com.equivalentaccess.features.skills.domain.entities;

import java.util.List;
import java.util.Optional;

/** One rank of a school: its seal, if any, and its skills. */
public record RankEntity(
        String name, int color, Optional<SealEntity> seal, List<SkillEntity> skills) {
    /** Keeps its own copy of the skills. */
    public RankEntity {
        skills = List.copyOf(skills);
    }
}

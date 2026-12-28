package com.equivalentaccess.features.skills.client.entities;

import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillViewEntity;

/** One skill a search found, and where it lives. */
public record SearchResultEntity(SchoolViewEntity school, int rank, SkillViewEntity skill) {
    /** How the result is pointed at. */
    public String key() {
        return school.id() + "/" + skill.id();
    }
}

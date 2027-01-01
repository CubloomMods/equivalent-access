package com.equivalentaccess.features.skills.domain.mappers;

import com.equivalentaccess.features.skills.domain.entities.RankStandingEntity;
import com.equivalentaccess.features.skills.domain.entities.RankViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolStandingEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SealEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillStandingEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillViewEntity;

/** Turns where a player stands into what they are shown: no commands and no conditions. */
public final class SchoolViewMapper {
    /** Holds functions only: never made. */
    private SchoolViewMapper() {}

    /** The school as it is shown. */
    public static SchoolViewEntity view(SchoolStandingEntity standing) {
        return new SchoolViewEntity(
                standing.school().id(),
                standing.school().name(),
                standing.school().iconJson(),
                standing.school().color(),
                standing.ranks().stream().map(SchoolViewMapper::rank).toList());
    }

    /** One rank as it is shown. */
    private static RankViewEntity rank(RankStandingEntity r) {
        return new RankViewEntity(
                r.rank().name(),
                r.rank().color(),
                r.rank().seal().isPresent(),
                r.open(),
                r.price(),
                r.needs(),
                r.ready(),
                r.skills().stream().map(SchoolViewMapper::skill).toList(),
                r.rank().seal().map(SealEntity::earnedOnly).orElse(false),
                r.rank().seal().map(SealEntity::description).orElse(""));
    }

    /** One skill as it is shown. */
    private static SkillViewEntity skill(SkillStandingEntity s) {
        SkillEntity skill = s.skill();
        return new SkillViewEntity(
                skill.id(),
                skill.name(),
                skill.iconJson(),
                skill.note().orElse(""),
                s.state(),
                s.price(),
                s.needs(),
                s.ready(),
                skill.also().orElse(""),
                skill.button().map(b -> b.label()).orElse(""),
                skill.button().map(b -> b.school()).orElse(""),
                skill.text());
    }
}

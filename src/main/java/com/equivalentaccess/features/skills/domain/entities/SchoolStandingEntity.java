package com.equivalentaccess.features.skills.domain.entities;

import java.util.List;

/** Where one school stands for one player. */
public record SchoolStandingEntity(SchoolEntity school, List<RankStandingEntity> ranks) {
    /** Keeps its own copy of the ranks. */
    public SchoolStandingEntity {
        ranks = List.copyOf(ranks);
    }
}

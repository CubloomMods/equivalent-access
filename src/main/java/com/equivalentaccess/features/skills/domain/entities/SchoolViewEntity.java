package com.equivalentaccess.features.skills.domain.entities;

import java.util.List;

/** One school as a player is shown it. */
public record SchoolViewEntity(
        String id, String name, String iconJson, int color, List<RankViewEntity> ranks) {
    /** Keeps its own copy of the ranks. */
    public SchoolViewEntity {
        ranks = List.copyOf(ranks);
    }

    /** True when something in any rank can be bought now. */
    public boolean hasSomethingToBuy() {
        return ranks.stream().anyMatch(RankViewEntity::hasSomethingToBuy);
    }
}

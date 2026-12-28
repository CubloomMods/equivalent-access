package com.equivalentaccess.features.skills.domain.entities;

import java.util.List;

/** One school as a player is shown it. */
public record SchoolViewEntity(
        String id, String name, String iconJson, int color, List<RankViewEntity> ranks) {
    /** Keeps its own copy of the ranks. */
    public SchoolViewEntity {
        ranks = List.copyOf(ranks);
    }

    /** How many ranks are open counting from the first, without a gap. */
    public int reached() {
        int count = 0;
        while (count < ranks.size() && ranks.get(count).open()) count++;
        return count;
    }

    /** True when something in any rank can be bought with this many coins. */
    public boolean hasSomethingToBuy(long balance) {
        return ranks.stream().anyMatch(r -> r.hasSomethingToBuy(balance));
    }
}

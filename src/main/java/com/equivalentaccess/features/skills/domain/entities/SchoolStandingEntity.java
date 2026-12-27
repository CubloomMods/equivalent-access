package com.equivalentaccess.features.skills.domain.entities;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;

/** Where one school stands for one player. */
public record SchoolStandingEntity(SchoolEntity school, List<RankStandingEntity> ranks) {
    /** Keeps its own copy of the ranks. */
    public SchoolStandingEntity {
        ranks = List.copyOf(ranks);
    }

    /** How many ranks are open counting from the first, without a gap. */
    public int reached() {
        int count = 0;
        while (count < ranks.size() && ranks.get(count).open()) count++;
        return count;
    }

    /** How many skills the player owns. */
    public int owned() {
        return (int)
                ranks.stream()
                        .flatMap(r -> r.skills().stream())
                        .filter(s -> s.state() == Enums.SkillState.OWNED)
                        .count();
    }

    /** How many skills the school has. */
    public int total() {
        return ranks.stream().mapToInt(r -> r.skills().size()).sum();
    }
}

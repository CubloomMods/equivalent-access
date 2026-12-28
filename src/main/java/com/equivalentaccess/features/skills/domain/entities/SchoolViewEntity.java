package com.equivalentaccess.features.skills.domain.entities;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;
import java.util.OptionalDouble;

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

    /** How many skills of all ranks are the player's. */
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

    /** The part of its skills the player owns, from 0 to 1; 0 for a school without skills. */
    public double share() {
        return total() == 0 ? 0 : (double) owned() / total();
    }

    /** The part of its ranks reached, from 0 to 1; empty for a school that has no seal. */
    public OptionalDouble tierShare() {
        if (ranks.stream().noneMatch(RankViewEntity::sealed)) return OptionalDouble.empty();
        return OptionalDouble.of((double) reached() / ranks.size());
    }

    /** True when something in any rank can be bought with this many coins. */
    public boolean hasSomethingToBuy(long balance) {
        return ranks.stream().anyMatch(r -> r.hasSomethingToBuy(balance));
    }
}

package com.equivalentaccess.features.skills.domain.entities;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * One school of skills, as one file of the pack describes it.
 *
 * @param facts places in the player's saved data its conditions and prices may read
 */
public record SchoolEntity(
        String id,
        String name,
        String iconJson,
        int color,
        int order,
        Map<String, String> facts,
        List<RankEntity> ranks) {
    /** Keeps its own copies of the collections. */
    public SchoolEntity {
        facts = Map.copyOf(facts);
        ranks = List.copyOf(ranks);
    }

    /** The skill with this id, in any rank. */
    public Optional<SkillEntity> skill(String skillId) {
        return ranks.stream()
                .flatMap(r -> r.skills().stream())
                .filter(s -> s.id().equals(skillId))
                .findFirst();
    }

    /** The index of the rank that holds the skill, or -1. */
    public int rankOf(String skillId) {
        for (int i = 0; i < ranks.size(); i++) {
            if (ranks.get(i).skills().stream().anyMatch(s -> s.id().equals(skillId))) return i;
        }
        return -1;
    }
}

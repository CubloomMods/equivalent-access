package com.equivalentaccess.features.skills.client.calculators;

import com.equivalentaccess.features.skills.client.entities.SearchResultEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Finds skills by name in every school. */
public final class SkillSearchCalculator {
    /** Holds functions only: never made. */
    private SkillSearchCalculator() {}

    /** The skills whose name holds the query, in the order of schools and ranks. */
    public static List<SearchResultEntity> search(List<SchoolViewEntity> schools, String query) {
        String wanted = query.strip().toLowerCase(Locale.ROOT);
        List<SearchResultEntity> found = new ArrayList<>();
        if (wanted.isEmpty()) return found;
        for (SchoolViewEntity school : schools) {
            for (int rank = 0; rank < school.ranks().size(); rank++) {
                for (var skill : school.ranks().get(rank).skills()) {
                    if (skill.name().toLowerCase(Locale.ROOT).contains(wanted)) {
                        found.add(new SearchResultEntity(school, rank, skill));
                    }
                }
            }
        }
        return found;
    }
}

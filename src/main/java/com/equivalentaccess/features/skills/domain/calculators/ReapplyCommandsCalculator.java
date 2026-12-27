package com.equivalentaccess.features.skills.domain.calculators;

import com.equivalentaccess.features.skills.domain.entities.SchoolEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillEntity;
import java.util.List;
import java.util.function.BiPredicate;

/** Which commands a player's bought skills run again after a death. */
public final class ReapplyCommandsCalculator {
    /** Holds functions only: never made. */
    private ReapplyCommandsCalculator() {}

    /** The commands of every bought skill that asks for it, in the schools' order. */
    public static List<String> commands(
            List<SchoolEntity> schools, BiPredicate<String, String> bought) {
        return schools.stream()
                .flatMap(school ->
                        school.ranks().stream()
                                .flatMap(r -> r.skills().stream())
                                .filter(SkillEntity::reapply)
                                .filter(s -> bought.test(school.id(), s.id()))
                                .flatMap(s -> s.commands().stream()))
                .toList();
    }
}

package com.equivalentaccess.features.skills.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.skills.client.entities.SearchResultEntity;
import com.equivalentaccess.features.skills.domain.entities.RankViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillViewEntity;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SkillSearchCalculator}. */
class SkillSearchCalculatorTest {
    /** A school of one rank with one skill of this name. */
    private static SchoolViewEntity school(String id, String name) {
        SkillViewEntity skill =
                new SkillViewEntity(
                        name,
                        name,
                        "{}",
                        "",
                        Enums.SkillState.OPEN,
                        0,
                        List.of(),
                        List.of(),
                        false,
                        "");
        return new SchoolViewEntity(
                id,
                id,
                "{}",
                0,
                List.of(
                        new RankViewEntity(
                                "r", 0, false, true, 0, List.of(), false, List.of(skill))));
    }

    @Nested
    @DisplayName("Method search() behaves correctly")
    class Search {
        @Test
        void searchFindsNamesInEverySchoolWhateverTheirCase() {
            List<SchoolViewEntity> schools =
                    List.of(school("a", "Flood Flush"), school("b", "Flame Slice"));
            assertEquals(
                    List.of("a/Flood Flush", "b/Flame Slice"),
                    SkillSearchCalculator.search(schools, " FL ").stream()
                            .map(SearchResultEntity::key)
                            .toList());
        }

        @Test
        void searchFindsNothingForNoWords() {
            assertEquals(List.of(), SkillSearchCalculator.search(List.of(school("a", "x")), "  "));
        }
    }
}

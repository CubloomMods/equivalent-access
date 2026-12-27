package com.equivalentaccess.features.skills.domain.mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.codex.domain.entities.FixedPriceEntity;
import com.equivalentaccess.features.economy.domain.entities.NoFacts;
import com.equivalentaccess.features.skills.domain.calculators.SkillTreeCalculator;
import com.equivalentaccess.features.skills.domain.entities.RankEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillEntity;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SchoolViewMapper}. */
class SchoolViewMapperTest {
    @Nested
    @DisplayName("Method view() behaves correctly")
    class View {
        @Test
        void viewCarriesWhatIsShownOfASchool() {
            SkillEntity skill =
                    new SkillEntity(
                            "a",
                            "A",
                            "{}",
                            Optional.empty(),
                            new FixedPriceEntity(7),
                            List.of(),
                            List.of(),
                            List.of("secret"),
                            List.of(),
                            false,
                            Optional.of("other"));
            SchoolEntity school =
                    new SchoolEntity(
                            "s",
                            "S",
                            "{}",
                            3,
                            0,
                            Map.of(),
                            List.of(new RankEntity("r", 4, Optional.empty(), List.of(skill))));
            SchoolViewEntity view =
                    SchoolViewMapper.view(
                            SkillTreeCalculator.stand(school, new NoFacts(), (i, k) -> false, 7));
            assertEquals("S", view.name());
            assertEquals(4, view.ranks().get(0).color());
            assertEquals("other", view.ranks().get(0).skills().get(0).also());
            assertEquals("", view.ranks().get(0).skills().get(0).note());
            assertEquals(7, view.ranks().get(0).skills().get(0).price());
        }
    }
}

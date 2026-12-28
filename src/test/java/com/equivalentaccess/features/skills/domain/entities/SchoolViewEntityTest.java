package com.equivalentaccess.features.skills.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SchoolViewEntity}. */
class SchoolViewEntityTest {
    /** A rank that is open or not. */
    private static RankViewEntity rank(boolean open) {
        return new RankViewEntity("r", 0, false, open, 0, List.of(), false, List.of());
    }

    @Nested
    @DisplayName("Method hasSomethingToBuy() behaves correctly")
    class HasSomethingToBuy {
        /** A school whose one skill is ready and costs 5. */
        private final SchoolViewEntity school =
                new SchoolViewEntity(
                        "a",
                        "a",
                        "{}",
                        0,
                        List.of(
                                new RankViewEntity(
                                        "r",
                                        0,
                                        false,
                                        true,
                                        0,
                                        List.of(),
                                        false,
                                        List.of(
                                                new SkillViewEntity(
                                                        "s",
                                                        "s",
                                                        "{}",
                                                        "",
                                                        Enums.SkillState.OPEN,
                                                        5,
                                                        List.of(),
                                                        true,
                                                        "")))));

        @Test
        void hasSomethingToBuyIsTrueOnceTheCoinsReachThePrice() {
            assertTrue(school.hasSomethingToBuy(5));
        }

        @Test
        void hasSomethingToBuyIsFalseOneCoinShort() {
            assertFalse(school.hasSomethingToBuy(4));
        }
    }

    @Nested
    @DisplayName("Method share() behaves correctly")
    class Share {
        /** A school of one rank whose skills are in these states. */
        private SchoolViewEntity school(Enums.SkillState... states) {
            List<SkillViewEntity> skills =
                    Arrays.stream(states)
                            .map(s ->
                                    new SkillViewEntity(
                                            "s", "s", "{}", "", s, 0, List.of(), false, ""))
                            .toList();
            return new SchoolViewEntity(
                    "a",
                    "a",
                    "{}",
                    0,
                    List.of(new RankViewEntity("r", 0, false, true, 0, List.of(), false, skills)));
        }

        @Test
        void shareIsThePartOfTheSkillsOwned() {
            assertEquals(0.0, school(Enums.SkillState.OPEN).share());
            assertEquals(0.5, school(Enums.SkillState.OWNED, Enums.SkillState.LOCKED).share());
            assertEquals(1.0, school(Enums.SkillState.OWNED).share());
        }

        @Test
        void shareCountsTheSkillsOfEveryRank() {
            SchoolViewEntity one = school(Enums.SkillState.OWNED);
            SchoolViewEntity two = school(Enums.SkillState.OPEN, Enums.SkillState.OPEN);
            SchoolViewEntity both =
                    new SchoolViewEntity(
                            "a", "a", "{}", 0, List.of(one.ranks().get(0), two.ranks().get(0)));
            assertEquals(1, both.owned());
            assertEquals(3, both.total());
            assertEquals(1.0 / 3, both.share());
        }

        @Test
        void shareIsZeroForASchoolWithoutSkills() {
            assertEquals(0.0, school().share());
        }
    }

    @Nested
    @DisplayName("Method tierShare() behaves correctly")
    class TierShare {
        /** A rank with a seal or not, open or not. */
        private RankViewEntity tier(boolean sealed, boolean open) {
            return new RankViewEntity("r", 0, sealed, open, 0, List.of(), false, List.of());
        }

        /** A school of these ranks. */
        private SchoolViewEntity school(RankViewEntity... ranks) {
            return new SchoolViewEntity("a", "a", "{}", 0, List.of(ranks));
        }

        @Test
        void tierShareIsThePartOfTheRanksReachedInOrder() {
            assertEquals(
                    0.5, school(tier(false, true), tier(true, false)).tierShare().orElseThrow());
            assertEquals(
                    0.0, school(tier(true, false), tier(true, true)).tierShare().orElseThrow());
            assertEquals(1.0, school(tier(true, true), tier(true, true)).tierShare().orElseThrow());
        }

        @Test
        void tierShareIsEmptyForASchoolWithoutSeals() {
            assertTrue(school(tier(false, true)).tierShare().isEmpty());
        }
    }

    @Nested
    @DisplayName("Method reached() behaves correctly")
    class Reached {
        @Test
        void reachedCountsTheOpenRanksUpToTheFirstClosedOne() {
            SchoolViewEntity school =
                    new SchoolViewEntity(
                            "a", "a", "{}", 0, List.of(rank(true), rank(false), rank(true)));
            assertEquals(1, school.reached());
        }

        @Test
        void reachedCountsEveryRankWhenAllAreOpen() {
            SchoolViewEntity school =
                    new SchoolViewEntity("a", "a", "{}", 0, List.of(rank(true), rank(true)));
            assertEquals(2, school.reached());
        }

        @Test
        void reachedIsZeroWhenTheFirstRankIsClosed() {
            SchoolViewEntity school = new SchoolViewEntity("a", "a", "{}", 0, List.of(rank(false)));
            assertEquals(0, school.reached());
        }
    }
}

package com.equivalentaccess.features.skills.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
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
        void reachedIsZeroWhenTheFirstRankIsClosed() {
            SchoolViewEntity school = new SchoolViewEntity("a", "a", "{}", 0, List.of(rank(false)));
            assertEquals(0, school.reached());
        }
    }
}

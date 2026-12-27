package com.equivalentaccess.features.skills.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.skills.client.entities.CardLineEntity;
import com.equivalentaccess.features.skills.client.entities.SkillCardEntity;
import com.equivalentaccess.features.skills.domain.entities.RankViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillViewEntity;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SkillCardCalculator}. */
class SkillCardCalculatorTest {
    /** A skill in this state. */
    private static SkillViewEntity skill(String id, Enums.SkillState state, long price) {
        return new SkillViewEntity(id, id, "{}", "", state, price, List.of(), List.of(), false, "");
    }

    /** A rank of these skills. */
    private static RankViewEntity rank(boolean sealed, boolean open, SkillViewEntity... skills) {
        return new RankViewEntity("r", 0, sealed, open, 5, List.of(), false, List.of(skills));
    }

    /** A school of these ranks. */
    private static SchoolViewEntity school(String id, RankViewEntity... ranks) {
        return new SchoolViewEntity(id, id, "{}", 0, List.of(ranks));
    }

    @Nested
    @DisplayName("Method card() behaves correctly")
    class Card {
        @Test
        void cardOffersToBuyAnOpenSkillThePlayerCanPay() {
            SchoolViewEntity school =
                    school("a", rank(false, true, skill("x", Enums.SkillState.OPEN, 10)));
            assertEquals(
                    Enums.CardButton.BUY,
                    SkillCardCalculator.card(List.of(school), school, 0, "x", 10)
                            .orElseThrow()
                            .button());
            assertEquals(
                    Enums.CardButton.LOCKED,
                    SkillCardCalculator.card(List.of(school), school, 0, "x", 9)
                            .orElseThrow()
                            .button());
        }

        @Test
        void cardSaysThatTheRankOfALockedSkillIsClosed() {
            SchoolViewEntity school =
                    school("a", rank(true, false, skill("x", Enums.SkillState.LOCKED, 1)));
            SkillCardEntity card =
                    SkillCardCalculator.card(List.of(school), school, 0, "x", 10).orElseThrow();
            assertEquals(List.of(new CardLineEntity("closed", "r", false)), card.lines());
        }

        @Test
        void cardOfAClosedSealIsBoughtOnlyWhenTheServerSaysSo() {
            SchoolViewEntity school = school("a", rank(true, false));
            SkillCardEntity card =
                    SkillCardCalculator.card(List.of(school), school, 0, "#0", 5).orElseThrow();
            assertTrue(card.seal());
            assertEquals(Enums.CardButton.LOCKED, card.button());
            SchoolViewEntity ready =
                    school(
                            "a",
                            new RankViewEntity("r", 0, true, false, 5, List.of(), true, List.of()));
            assertEquals(
                    Enums.CardButton.BUY,
                    SkillCardCalculator.card(List.of(ready), ready, 0, "#0", 5)
                            .orElseThrow()
                            .button());
        }

        @Test
        void cardOfASkillBehindAClosedSealLeadsToIt() {
            SchoolViewEntity school =
                    school("a", rank(true, false, skill("x", Enums.SkillState.LOCKED, 1)));
            SkillCardEntity card =
                    SkillCardCalculator.card(List.of(school), school, 0, "x", 10).orElseThrow();
            assertEquals(Enums.CardButton.GO_SEAL, card.button());
            assertEquals("0", card.jump());
        }

        @Test
        void cardOfALockedTwoSchoolSkillLeadsToTheOtherSchool() {
            SkillViewEntity both =
                    new SkillViewEntity(
                            "x",
                            "x",
                            "{}",
                            "",
                            Enums.SkillState.LOCKED,
                            1,
                            List.of(),
                            List.of(),
                            false,
                            "b");
            SchoolViewEntity school = school("a", rank(false, true, both));
            SkillCardEntity card =
                    SkillCardCalculator.card(List.of(school, school("b")), school, 0, "x", 10)
                            .orElseThrow();
            assertEquals(Enums.CardButton.GO_SCHOOL, card.button());
            assertEquals("b", card.jump());
        }

        @Test
        void cardIsEmptyForSomethingTheRankNoLongerHas() {
            assertTrue(
                    SkillCardCalculator.card(
                                    List.of(), school("a", rank(false, true)), 0, "gone", 1)
                            .isEmpty());
        }
    }
}

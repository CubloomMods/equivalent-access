package com.equivalentaccess.features.skills.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.skills.client.entities.SkillCardEntity;
import com.equivalentaccess.features.skills.domain.entities.NeedEntity;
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
        return new SkillViewEntity(id, id, "{}", "", state, price, List.of(), false, "");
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
        void cardSaysAnEarnedSealIsToBeEarnedEvenWithARankClosedBelow() {
            RankViewEntity earned =
                    new RankViewEntity("r", 0, true, false, 0, List.of(), false, List.of(), true);
            SchoolViewEntity water = school("a", rank(true, false), earned);
            assertEquals(
                    Enums.CardButton.EARN,
                    SkillCardCalculator.card(List.of(water), water, 1, "#1", 100)
                            .orElseThrow()
                            .button());
        }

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
                    Enums.CardButton.NEED,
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
            assertEquals(List.of(new NeedEntity("rank", "r", "", 0, 1, false)), card.lines());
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
        void cardOfASealNamesTheSkillsItOpensAndCarriesItsText() {
            SchoolViewEntity school =
                    school(
                            "a",
                            new RankViewEntity(
                                    "r",
                                    0,
                                    true,
                                    false,
                                    5,
                                    List.of(),
                                    true,
                                    List.of(skill("x", Enums.SkillState.LOCKED, 1)),
                                    false,
                                    "first steps"));
            SkillCardEntity card =
                    SkillCardCalculator.card(List.of(school), school, 0, "#0", 5).orElseThrow();
            assertEquals(List.of(skill("x", Enums.SkillState.LOCKED, 1)), card.unlocks());
            assertEquals("first steps", card.text().description());
        }

        @Test
        void cardNamesTheSchoolAndRankOfWhatIsOpen() {
            SchoolViewEntity school =
                    school("a", rank(true, false, skill("x", Enums.SkillState.LOCKED, 1)));
            for (String target : List.of("x", "#0")) {
                SkillCardEntity card =
                        SkillCardCalculator.card(List.of(school), school, 0, target, 5)
                                .orElseThrow();
                assertEquals(school.name(), card.schoolName());
                assertEquals("r", card.rankName());
                assertEquals(school.color(), card.color());
            }
        }

        @Test
        void cardShowsTheCoinsShortAsARequirement() {
            SchoolViewEntity school =
                    school("a", rank(false, true, skill("x", Enums.SkillState.OPEN, 10)));
            assertEquals(
                    List.of(new NeedEntity("coins", "", "", 9, 10, false)),
                    SkillCardCalculator.card(List.of(school), school, 0, "x", 9)
                            .orElseThrow()
                            .lines());
        }

        @Test
        void cardOfASealFollowsTheCoinsThePlayerHasNow() {
            SchoolViewEntity school =
                    school(
                            "a",
                            new RankViewEntity("r", 0, true, false, 5, List.of(), true, List.of()));
            assertEquals(
                    Enums.CardButton.NEED,
                    SkillCardCalculator.card(List.of(school), school, 0, "#0", 4)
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
        void cardOffersNoSealWhenTheRankShownIsOpen() {
            SchoolViewEntity school =
                    school(
                            "a",
                            rank(true, false),
                            rank(true, true, skill("x", Enums.SkillState.OPEN, 10)));
            assertEquals(
                    Enums.CardButton.NEED,
                    SkillCardCalculator.card(List.of(school), school, 1, "x", 9)
                            .orElseThrow()
                            .button());
        }

        @Test
        void cardLeadsToTheLowestSealOfTheClosedRanksInTheWay() {
            SchoolViewEntity school =
                    school("a", rank(false, true), rank(true, false), rank(true, false));
            SkillCardEntity card =
                    SkillCardCalculator.card(List.of(school), school, 2, "#2", 100).orElseThrow();
            assertEquals(Enums.CardButton.GO_SEAL, card.button());
            assertEquals("1", card.jump());
        }

        @Test
        void cardOfASealIgnoresARankClosedFurtherDown() {
            SchoolViewEntity school =
                    school("a", rank(true, false), rank(false, true), rank(true, false));
            assertEquals(
                    Enums.CardButton.LOCKED,
                    SkillCardCalculator.card(List.of(school), school, 2, "#2", 100)
                            .orElseThrow()
                            .button());
        }

        @Test
        void cardOfATwoSchoolSkillNamesTheOtherSchool() {
            SkillViewEntity both =
                    new SkillViewEntity(
                            "x", "x", "{}", "", Enums.SkillState.LOCKED, 1, List.of(), false, "b");
            SchoolViewEntity school = school("a", rank(false, true, both));
            SkillCardEntity card =
                    SkillCardCalculator.card(List.of(school, school("b")), school, 0, "x", 10)
                            .orElseThrow();
            assertEquals(Enums.CardButton.LOCKED, card.button());
            assertEquals("b", card.other());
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

package com.equivalentaccess.features.skills.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.skills.client.entities.SkillTargetEntity;
import com.equivalentaccess.features.skills.client.states.SkillsPageState;
import com.equivalentaccess.features.skills.domain.entities.RankViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillViewEntity;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SkillsLayoutCalculator}. */
class SkillsLayoutCalculatorTest {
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

    /** The targets of this kind. */
    private static List<SkillTargetEntity> of(
            List<SkillTargetEntity> targets, Enums.SkillTarget kind) {
        return targets.stream().filter(t -> t.kind() == kind).toList();
    }

    @Nested
    @DisplayName("Method targets() behaves correctly")
    class Targets {
        @Test
        void targetsPutsOnePlaceForEachSchoolOnTheWheelStartingAtTheTop() {
            List<SchoolViewEntity> schools = List.of(school("a"), school("b"));
            List<SkillTargetEntity> targets =
                    SkillsLayoutCalculator.targets(schools, new SkillsPageState());
            assertEquals(3, targets.size());
            assertEquals(SkillsLayoutCalculator.WHEEL_X, targets.get(0).centreX());
            assertTrue(targets.get(0).centreY() < targets.get(1).centreY());
        }

        @Test
        void targetsOfARingHoldItsSealSkillsRailAndArrows() {
            SchoolViewEntity water =
                    school(
                            "a",
                            rank(true, false, skill("x", Enums.SkillState.LOCKED, 1)),
                            rank(false, true));
            SkillsPageState state = new SkillsPageState();
            state.open(water);
            List<SkillTargetEntity> targets =
                    SkillsLayoutCalculator.targets(List.of(water, school("b")), state);
            assertEquals("#0", of(targets, Enums.SkillTarget.SEAL).get(0).key());
            assertEquals("x", of(targets, Enums.SkillTarget.SKILL).get(0).key());
            assertEquals(2, of(targets, Enums.SkillTarget.RANK).size());
            assertEquals("b", of(targets, Enums.SkillTarget.NEXT).get(0).key());
            assertEquals(0, of(targets, Enums.SkillTarget.BUTTON).size());
        }

        @Test
        void targetsSwapTheArrowsForTheButtonAndRaiseTheRingUnderACard() {
            SchoolViewEntity water =
                    school("a", rank(false, true, skill("x", Enums.SkillState.OPEN, 1)));
            SkillsPageState state = new SkillsPageState();
            state.open(water);
            state.toggle("x");
            List<SkillTargetEntity> targets =
                    SkillsLayoutCalculator.targets(List.of(water, school("b")), state);
            assertEquals(1, of(targets, Enums.SkillTarget.BUTTON).size());
            assertEquals(0, of(targets, Enums.SkillTarget.NEXT).size());
            assertTrue(
                    of(targets, Enums.SkillTarget.SKILL).get(0).y()
                            < SkillsLayoutCalculator.ringY(false, 0)
                                    - SkillsLayoutCalculator.radius(false, 0));
        }
    }

    @Nested
    @DisplayName("Method targets() with a search behaves correctly")
    class Search {
        @Test
        void targetsOfASearchHoldTheResultsThatFitAndWhatClosesIt() {
            SkillViewEntity[] many = new SkillViewEntity[8];
            for (int i = 0; i < many.length; i++) {
                many[i] = skill("ball " + i, Enums.SkillState.OPEN, 1);
            }
            SkillsPageState state = new SkillsPageState();
            state.search("ball");
            state.scrollBy(10);
            List<SkillTargetEntity> targets =
                    SkillsLayoutCalculator.targets(
                            List.of(school("a", rank(false, true, many))), state);
            assertEquals(6, of(targets, Enums.SkillTarget.RESULT).size());
            assertEquals("a/ball 2", targets.get(0).key());
            assertEquals(1, of(targets, Enums.SkillTarget.SEARCH).size());
        }
    }

    @Nested
    @DisplayName("Method cardY() behaves correctly")
    class CardY {
        @Test
        void cardYGrowsUpwardsPastThreeLines() {
            assertEquals(131, SkillsLayoutCalculator.cardY(0));
            assertEquals(131, SkillsLayoutCalculator.cardY(3));
            assertEquals(101, SkillsLayoutCalculator.cardY(6));
            assertEquals(29, SkillsLayoutCalculator.cardY(30));
        }

        @Test
        void cardYLeavesOnlyTheButtonUnderATallCard() {
            SchoolViewEntity water =
                    school("a", rank(false, true, skill("x", Enums.SkillState.OPEN, 1)));
            SkillsPageState state = new SkillsPageState();
            state.open(water);
            state.toggle("x");
            state.cardLines(6);
            List<SkillTargetEntity> targets = SkillsLayoutCalculator.targets(List.of(water), state);
            assertEquals(1, targets.size());
            assertEquals(Enums.SkillTarget.BUTTON, targets.get(0).kind());
        }
    }

    @Nested
    @DisplayName("Method node() behaves correctly")
    class Node {
        @Test
        void nodeShrinksOnAFullRingButNotBelowItsIcon() {
            assertEquals(22, SkillsLayoutCalculator.node(59, 6));
            assertEquals(20, SkillsLayoutCalculator.node(59, 16));
            assertEquals(16, SkillsLayoutCalculator.node(40, 16));
        }
    }
}

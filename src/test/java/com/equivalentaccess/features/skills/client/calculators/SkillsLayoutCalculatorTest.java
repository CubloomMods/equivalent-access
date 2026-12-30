package com.equivalentaccess.features.skills.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.skills.client.entities.SkillTargetEntity;
import com.equivalentaccess.features.skills.client.states.SkillsPageState;
import com.equivalentaccess.features.skills.domain.entities.RankViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillViewEntity;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SkillsLayoutCalculator}. */
class SkillsLayoutCalculatorTest {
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
        void targetsOfARingHoldItsSealSkillsRailArrowsAndHome() {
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
            assertEquals(1, of(targets, Enums.SkillTarget.HOME).size());
            assertEquals(0, of(targets, Enums.SkillTarget.BUTTON).size());
        }

        @Test
        void targetsKeepTheRingWhereItIsWhenACardOpens() {
            SchoolViewEntity water =
                    school("a", rank(false, true, skill("x", Enums.SkillState.OPEN, 1)));
            SkillsPageState state = new SkillsPageState();
            state.open(water);
            List<SkillTargetEntity> closed =
                    SkillsLayoutCalculator.targets(List.of(water, school("b")), state);
            state.toggle("x");
            List<SkillTargetEntity> open =
                    SkillsLayoutCalculator.targets(List.of(water, school("b")), state);
            assertEquals(of(closed, Enums.SkillTarget.SKILL), of(open, Enums.SkillTarget.SKILL));
            assertEquals(1, of(open, Enums.SkillTarget.BUTTON).size());
            assertEquals(0, of(open, Enums.SkillTarget.NEXT).size());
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
    @DisplayName("Method drawn() behaves correctly")
    class Drawn {
        @Test
        void drawnKeepsTheRingUnderATallCardAndHidesButtonsToNowhere() {
            SkillViewEntity lost =
                    new SkillViewEntity(
                            "x",
                            "x",
                            "{}",
                            "",
                            Enums.SkillState.OPEN,
                            1,
                            List.of(),
                            false,
                            "gone",
                            "Go",
                            "gone");
            SchoolViewEntity water = school("a", rank(false, true, lost));
            SkillsPageState state = new SkillsPageState();
            state.open(water);
            state.toggle("x");
            state.cardLines(10);
            assertEquals(
                    1,
                    of(SkillsLayoutCalculator.drawn(List.of(water), state), Enums.SkillTarget.SKILL)
                            .size());
            List<SkillTargetEntity> pointable =
                    SkillsLayoutCalculator.targets(List.of(water), state);
            assertEquals(0, of(pointable, Enums.SkillTarget.EXTRA).size());
            assertEquals(0, of(pointable, Enums.SkillTarget.OTHER_SCHOOL).size());
        }
    }

    @Nested
    @DisplayName("Method targets() of a full ring behaves correctly")
    class FullRing {
        /** Whether two places share a pixel. */
        private boolean overlap(SkillTargetEntity a, SkillTargetEntity b) {
            return a.x() < b.x() + b.width()
                    && b.x() < a.x() + a.width()
                    && a.y() < b.y() + b.height()
                    && b.y() < a.y() + a.height();
        }

        @Test
        void targetsOfARingOfAnySizeNeverLieOverEachOther() {
            for (int count = 1; count <= Constants.Skills.MAX_SKILLS; count++) {
                for (boolean sealed : new boolean[] {false, true}) {
                    SkillViewEntity[] skills = new SkillViewEntity[count];
                    for (int i = 0; i < count; i++) {
                        skills[i] = skill("s" + i, Enums.SkillState.OPEN, 1);
                    }
                    RankViewEntity[] ranks = new RankViewEntity[Constants.Skills.MAX_RANKS];
                    for (int i = 0; i < ranks.length; i++) {
                        ranks[i] = rank(sealed, true, skills);
                    }
                    SchoolViewEntity full = school("a", ranks);
                    SkillsPageState state = new SkillsPageState();
                    state.open(full);
                    List<SkillTargetEntity> targets =
                            SkillsLayoutCalculator.targets(List.of(full, school("b")), state);
                    for (int i = 0; i < targets.size(); i++) {
                        for (int j = 0; j < i; j++) {
                            assertFalse(
                                    overlap(targets.get(i), targets.get(j)),
                                    count
                                            + (sealed ? " sealed: " : " open: ")
                                            + targets.get(i)
                                            + " over "
                                            + targets.get(j));
                        }
                    }
                }
            }
        }
    }

    @Nested
    @DisplayName("Method targets() of the wheel behaves correctly")
    class Wheel {
        @Test
        void targetsOfAFullWheelNeverLieOverEachOtherAndStayInTheWindow() {
            List<SchoolViewEntity> schools =
                    IntStream.range(0, Constants.Skills.MAX_SCHOOLS)
                            .mapToObj(i -> school("s" + i))
                            .toList();
            List<SkillTargetEntity> targets =
                    SkillsLayoutCalculator.targets(schools, new SkillsPageState());
            for (int i = 0; i < targets.size(); i++) {
                assertTrue(targets.get(i).y() + targets.get(i).height() <= 212);
                for (int j = 0; j < i; j++) {
                    SkillTargetEntity a = targets.get(i);
                    SkillTargetEntity b = targets.get(j);
                    assertFalse(
                            a.x() < b.x() + b.width()
                                    && b.x() < a.x() + a.width()
                                    && a.y() < b.y() + b.height()
                                    && b.y() < a.y() + a.height());
                }
            }
        }
    }

    @Nested
    @DisplayName("Method targets() of the rank tabs behaves correctly")
    class Tabs {
        /** The tabs of a school of this many ranks. */
        private List<SkillTargetEntity> tabs(int ranks) {
            RankViewEntity[] all = new RankViewEntity[ranks];
            for (int i = 0; i < ranks; i++) all[i] = rank(false, true);
            SchoolViewEntity school = school("a", all);
            SkillsPageState state = new SkillsPageState();
            state.open(school);
            return of(
                    SkillsLayoutCalculator.targets(List.of(school), state), Enums.SkillTarget.RANK);
        }

        @Test
        void targetsShareTheSameWidthAmongAnyNumberOfRankTabs() {
            for (int ranks = 1; ranks <= Constants.Skills.MAX_RANKS; ranks++) {
                List<SkillTargetEntity> tabs = tabs(ranks);
                SkillTargetEntity last = tabs.get(ranks - 1);
                assertEquals(ranks, tabs.size());
                assertEquals(8, tabs.get(0).x());
                assertTrue(last.x() + last.width() <= 172);
                assertTrue(last.x() + last.width() > 164);
            }
        }
    }

    @Nested
    @DisplayName("Method targets() of the school arrows behaves correctly")
    class Arrows {
        /** A ring's places of this kind, the first of this many schools shown. */
        private List<SkillTargetEntity> places(int count, Enums.SkillTarget kind) {
            List<SchoolViewEntity> schools =
                    IntStream.range(0, count)
                            .mapToObj(i -> school("s" + i, rank(false, true)))
                            .toList();
            SkillsPageState state = new SkillsPageState();
            state.open(schools.get(0));
            return of(SkillsLayoutCalculator.targets(schools, state), kind);
        }

        @Test
        void targetsHoldNoArrowsForOneSchoolButStillTheWayHome() {
            assertEquals(0, places(1, Enums.SkillTarget.NEXT).size());
            assertEquals(1, places(1, Enums.SkillTarget.HOME).size());
        }

        @Test
        void targetsPointTheArrowsAtTheNeighboursCountingRound() {
            assertEquals("s2", places(3, Enums.SkillTarget.PREVIOUS).get(0).key());
            assertEquals("s1", places(3, Enums.SkillTarget.NEXT).get(0).key());
        }
    }

    @Nested
    @DisplayName("Method aboveCard() behaves correctly")
    class AboveCard {
        /** The page over the sheet counts; the sheet and what is outside the window do not. */
        @Test
        void aboveCardIsTrueOnlyOnThePageOverTheSheet() {
            int card = SkillsLayoutCalculator.cardY(6);
            assertTrue(SkillsLayoutCalculator.aboveCard(10, card - 1, 6));
            assertFalse(SkillsLayoutCalculator.aboveCard(10, card, 6));
            assertFalse(SkillsLayoutCalculator.aboveCard(10, -1, 6));
            assertFalse(SkillsLayoutCalculator.aboveCard(-1, 10, 6));
            assertFalse(SkillsLayoutCalculator.aboveCard(180, 10, 6));
        }

        /** The cross is there only with a sheet, inside it. */
        @Test
        void aboveCardLeavesTheCrossInsideTheSheet() {
            SchoolViewEntity water =
                    school("a", rank(false, true, skill("x", Enums.SkillState.LOCKED, 1)));
            SkillsPageState state = new SkillsPageState();
            state.open(water);
            assertEquals(
                    0,
                    of(
                                    SkillsLayoutCalculator.targets(List.of(water), state),
                                    Enums.SkillTarget.CLOSE)
                            .size());

            state.toggle("x");
            state.cardLines(6);
            SkillTargetEntity cross =
                    of(
                                    SkillsLayoutCalculator.targets(List.of(water), state),
                                    Enums.SkillTarget.CLOSE)
                            .get(0);
            assertFalse(SkillsLayoutCalculator.aboveCard(cross.centreX(), cross.centreY(), 6));
        }
    }

    @Nested
    @DisplayName("Method cardY() behaves correctly")
    class CardY {
        @Test
        void cardYGrowsUpwardsPastFourLines() {
            assertEquals(128, SkillsLayoutCalculator.cardY(0));
            assertEquals(128, SkillsLayoutCalculator.cardY(4));
            assertEquals(110, SkillsLayoutCalculator.cardY(6));
            assertEquals(29, SkillsLayoutCalculator.cardY(30));
        }

        @Test
        void cardYLeavesNothingUnderATallCardToPointAt() {
            SchoolViewEntity water =
                    school("a", rank(false, true, skill("x", Enums.SkillState.OPEN, 1)));
            SkillsPageState state = new SkillsPageState();
            state.open(water);
            state.toggle("x");
            state.cardLines(10);
            int card = SkillsLayoutCalculator.cardY(10);
            assertTrue(
                    SkillsLayoutCalculator.targets(List.of(water), state).stream()
                            .allMatch(t ->
                                    t.kind() == Enums.SkillTarget.BUTTON
                                            || t.kind() == Enums.SkillTarget.CLOSE
                                            || t.y() + t.height() <= card));
        }
    }

    @Nested
    @DisplayName("Method node() behaves correctly")
    class Node {
        @Test
        void nodeShrinksOnlyOnTheFullestRings() {
            assertEquals(22, SkillsLayoutCalculator.node(1));
            assertEquals(22, SkillsLayoutCalculator.node(10));
            assertEquals(20, SkillsLayoutCalculator.node(11));
            assertEquals(18, SkillsLayoutCalculator.node(13));
        }
    }
}

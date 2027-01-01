package com.equivalentaccess.features.skills.client.states;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.skills.domain.entities.RankViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SkillsPageState}. */
class SkillsPageStateTest {
    /** A rank that is open or not. */
    private static RankViewEntity rank(boolean open) {
        return new RankViewEntity("r", 0, true, open, 0, List.of(), false, List.of());
    }

    /** A school whose first two ranks of three are open. */
    private static final SchoolViewEntity SCHOOL =
            new SchoolViewEntity("a", "A", "{}", 0, List.of(rank(true), rank(true), rank(false)));

    @Nested
    @DisplayName("Method home() behaves correctly")
    class Home {
        @Test
        void homeReturnsToTheWheelFromAnOpenCard() {
            SchoolViewEntity water = new SchoolViewEntity("a", "a", "{}", 0, List.of());
            SkillsPageState state = new SkillsPageState();
            state.open(water);
            state.toggle("x");
            state.home();
            assertEquals(Optional.empty(), state.school(List.of(water)));
            assertEquals(Optional.empty(), state.card());
        }
    }

    @Nested
    @DisplayName("Class SkillsPageState behaves correctly")
    class Place {
        @Test
        void openShowsTheHighestRankOpenToThePlayer() {
            SkillsPageState state = new SkillsPageState();
            state.open(SCHOOL);
            assertEquals(1, state.rank(SCHOOL));
        }

        @Test
        void toggleOpensACardAndClosesItAgain() {
            SkillsPageState state = new SkillsPageState();
            state.toggle("x");
            assertEquals(Optional.of("x"), state.card());
            state.toggle("x");
            assertTrue(state.card().isEmpty());
        }

        @Test
        void announceShowsTheOpenedRankForAWhileAndClosesItsSealsCard() {
            SkillsPageState state = new SkillsPageState();
            state.toggle("#1");
            state.announce(1, 100);
            assertTrue(state.card().isEmpty());
            assertEquals(Optional.of(1), state.opened(99));
            assertTrue(state.opened(100).isEmpty());
        }

        @Test
        void backClosesTheCardThenTheSchoolAndThenNothing() {
            SkillsPageState state = new SkillsPageState();
            state.open(SCHOOL);
            state.toggle("x");
            assertTrue(state.back());
            assertTrue(state.school(List.of(SCHOOL)).isPresent());
            assertTrue(state.back());
            assertTrue(state.school(List.of(SCHOOL)).isEmpty());
            assertFalse(state.back());
        }
    }

    /** Cases for {@code closeCard()}. */
    @Nested
    @DisplayName("Method closeCard() behaves correctly")
    class CloseCard {
        /** The card goes and the rank stays. */
        @Test
        void closeCardWithAnOpenCardClosesOnlyTheCard() {
            SkillsPageState state = new SkillsPageState();
            state.show(1);
            state.toggle("x");

            state.closeCard();

            assertEquals(Optional.empty(), state.card());
        }
    }

    @Nested
    @DisplayName("Method confirm() behaves correctly")
    class Confirm {
        @Test
        void confirmIsForgottenWhenAnotherPlaceOpens() {
            SkillsPageState state = new SkillsPageState();
            state.toggle("x");
            state.confirm("x");
            assertTrue(state.confirming("x"));
            state.toggle("y");
            assertFalse(state.confirming("x"));
        }

        @Test
        void confirmIsForgottenWhenThePanelCloses() {
            SkillsPageState state = new SkillsPageState();
            state.toggle("x");
            state.confirm("x");
            state.closeCard();
            assertFalse(state.confirming("x"));
        }
    }
}

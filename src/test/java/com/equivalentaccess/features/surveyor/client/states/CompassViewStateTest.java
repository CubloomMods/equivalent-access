package com.equivalentaccess.features.surveyor.client.states;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.CompassMetalsEntity;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import com.equivalentaccess.features.surveyor.domain.entities.MetalStandingEntity;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CompassViewState}. */
class CompassViewStateTest {
    /** The state under test. */
    private final CompassViewState view = new CompassViewState();

    /** The player's choices. */
    private final CompassPageState state = new CompassPageState();

    /** How often a name was asked for. */
    private int named;

    /** How often choices were computed. */
    private int computed;

    /** One place, owned or for sale. */
    private static List<CompassRowEntity> rows(Enums.CompassStanding standing) {
        return List.of(
                new CompassRowEntity(
                        "a", Optional.empty(), 1, "ruins", "m", List.of(), standing, false));
    }

    /** The lines of these rows, counting the names asked for while searching. */
    private void look(List<CompassRowEntity> rows) {
        view.lines(
                rows,
                state,
                row -> {
                    named++;
                    return row.id();
                });
    }

    /** Cases for {@code lines()}. */
    @Nested
    @DisplayName("Method lines() behaves correctly")
    class Lines {
        /** Drawing again works nothing out again, even for an equal list of rows. */
        @Test
        void linesAreWorkedOutOnceForTheSameRowsAndChoices() {
            state.search("a");
            look(rows(Enums.CompassStanding.STORED));
            look(rows(Enums.CompassStanding.STORED));

            assertEquals(1, named);
        }

        /** New words or changed rows are worked out. */
        @Test
        void linesAreWorkedOutAgainAfterAChange() {
            state.search("a");
            look(rows(Enums.CompassStanding.STORED));
            look(rows(Enums.CompassStanding.FOR_SALE));
            state.search("ab");
            look(rows(Enums.CompassStanding.FOR_SALE));

            assertEquals(3, named);
        }
    }

    /** Cases for what the player chooses in {@code lines()}. */
    @Nested
    @DisplayName("Class CompassViewState behaves correctly")
    class Choosing {
        /** The number of lines shown of one stored place. */
        private int shown() {
            return view.lines(rows(Enums.CompassStanding.STORED), state, row -> row.id()).size();
        }

        /** Each choice of the page is followed at once. */
        @Test
        void linesFollowsEveryChoice() {
            assertEquals(1, shown());

            state.toggleGroup("ruins");
            assertEquals(2, shown());

            state.pickMod(Optional.of("other"), List.of());
            assertEquals(0, shown());

            state.pickMod(Optional.empty(), List.of());
            state.pickDimension(Optional.of("x:moon"));
            assertEquals(0, shown());

            state.pickDimension(Optional.empty());
            state.toggleYours();
            assertEquals(2, shown());
        }
    }

    /** Cases for {@code standing()}. */
    @Nested
    @DisplayName("Method standing() behaves correctly")
    class Standing {
        /** The coin of these rows with these shares. */
        private MetalStandingEntity coin(Enums.CompassStanding standing, int copper) {
            return view.standing(
                    rows(standing),
                    new CompassMetalsEntity(copper, 60),
                    Optional.empty(),
                    Optional.empty());
        }

        /** A coin is kept while nothing changes, and follows the rows. */
        @Test
        void standingIsKeptUntilTheRowsOrSharesChange() {
            MetalStandingEntity first = coin(Enums.CompassStanding.STORED, 25);

            assertSame(first, coin(Enums.CompassStanding.STORED, 25));
            assertNotSame(first, coin(Enums.CompassStanding.STORED, 30));
            assertEquals(Enums.Metal.NONE, coin(Enums.CompassStanding.FOR_SALE, 25).metal());
        }
    }

    /** Cases for {@code choices()}. */
    @Nested
    @DisplayName("Method choices() behaves correctly")
    class Choices {
        /** Asks for the choices of a picker with these words. */
        private void ask(Enums.Picker picker, String words) {
            view.choices(
                    rows(Enums.CompassStanding.STORED),
                    picker,
                    words,
                    Optional.empty(),
                    () -> {
                        computed++;
                        return List.of();
                    });
        }

        /** The same question is answered once; another picker or word is computed. */
        @Test
        void choicesAreComputedOnceForTheSameQuestion() {
            ask(Enums.Picker.SOURCE, "");
            ask(Enums.Picker.SOURCE, "");
            ask(Enums.Picker.DIMENSION, "");
            ask(Enums.Picker.DIMENSION, "a");

            assertEquals(3, computed);
        }
    }
}

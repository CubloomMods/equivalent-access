package com.equivalentaccess.features.codex.shop.client.states;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link RowStatusState}. */
class RowStatusStateTest {
    /** A text, with an empty one meaning none. */
    private static Optional<String> text(String value) {
        return Optional.of(value).filter(v -> !v.isEmpty());
    }

    /** Cases for {@code of()}. */
    @Nested
    @DisplayName("Method of() behaves correctly")
    class OfCalls {
        /** An available entry shows its price and note. */
        @Test
        void ofShowsThePriceAndNoteWhenAvailable() {
            assertEquals(
                    new RowStatusState("3.0k", "Elementary", Enums.RowTone.NORMAL),
                    RowStatusState.of(false, true, text(""), text("Elementary"), "3.0k"));
        }

        /** A locked entry names what is missing. */
        @Test
        void ofNamesWhatIsMissingWhenLocked() {
            var s = RowStatusState.of(false, true, text("Water 25"), text("Intermediate"), "20k");
            assertEquals("Locked", s.button());
            assertEquals("Water 25", s.line());
            assertEquals(Enums.RowTone.LOCKED, s.tone());
        }

        /** The brief lock text fits the narrow line. */
        @Test
        void ofPutsTheBriefLockTextOnTheLine() {
            assertEquals(
                    "Water 25",
                    RowStatusState.of(false, false, text("Water 25"), text("note"), "1").line());
        }

        /** Owned beats locked and teaching entries say learned. */
        @Test
        void ofPrefersOwnedOverLocked() {
            var learned =
                    RowStatusState.of(
                            true, true, text("Already learned"), text("Elementary"), "3.0k");
            assertEquals("Learned", learned.button());
            assertEquals(Enums.RowTone.DONE, learned.tone());
            assertEquals(
                    "Owned", RowStatusState.of(true, false, text(""), text("Rare"), "5k").button());
        }
    }
}

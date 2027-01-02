package com.equivalentaccess.shared.settings.states;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SwitchStateTest {
    @Nested
    @DisplayName("Method changed() behaves correctly")
    class Changed {
        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        void isFalseAtTheFirstLook(boolean start) {
            assertFalse(new SwitchState(() -> start).changed());
        }

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        void isFalseWhileTheSwitchStays(boolean start) {
            SwitchState watched = new SwitchState(() -> start);
            watched.changed();
            assertFalse(watched.changed());
        }

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        void isTrueOnceWhenTheSwitchMoves(boolean start) {
            AtomicBoolean on = new AtomicBoolean(start);
            SwitchState watched = new SwitchState(on::get);
            watched.changed();
            on.set(!start);
            assertTrue(watched.changed());
            assertFalse(watched.changed());
        }

        @Test
        void isTrueAgainWhenTheSwitchMovesBack() {
            AtomicBoolean on = new AtomicBoolean(true);
            SwitchState watched = new SwitchState(on::get);
            watched.changed();
            on.set(false);
            watched.changed();
            on.set(true);
            assertTrue(watched.changed());
        }
    }
}

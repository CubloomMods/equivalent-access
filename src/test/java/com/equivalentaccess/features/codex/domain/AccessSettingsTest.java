package com.equivalentaccess.features.codex.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums.CodexWay;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link AccessSettings}. */
class AccessSettingsTest {
    /** Cases for {@code allows()}. */
    @Nested
    @DisplayName("Method allows() behaves correctly")
    class Allows {
        /** The table switch opens the table and nothing else. */
        @Test
        void allowsWithOnlyTheTableOnAllowsOnlyTheTable() {
            AccessSettings settings = new AccessSettings(true, false, false);

            assertTrue(settings.allows(CodexWay.TABLE));
            assertFalse(settings.allows(CodexWay.TABLET));
            assertFalse(settings.allows(CodexWay.KEY));
        }

        /** The tablet switch opens the tablet and nothing else. */
        @Test
        void allowsWithOnlyTheTabletOnAllowsOnlyTheTablet() {
            AccessSettings settings = new AccessSettings(false, true, false);

            assertFalse(settings.allows(CodexWay.TABLE));
            assertTrue(settings.allows(CodexWay.TABLET));
            assertFalse(settings.allows(CodexWay.KEY));
        }

        /** The key switch opens the key and nothing else. */
        @Test
        void allowsWithOnlyTheKeyOnAllowsOnlyTheKey() {
            AccessSettings settings = new AccessSettings(false, false, true);

            assertFalse(settings.allows(CodexWay.TABLE));
            assertFalse(settings.allows(CodexWay.TABLET));
            assertTrue(settings.allows(CodexWay.KEY));
        }
    }
}

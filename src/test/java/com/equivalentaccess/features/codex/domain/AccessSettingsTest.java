package com.equivalentaccess.features.codex.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums.CodexWay;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class AccessSettingsTest {
    @Nested
    @DisplayName("Method allows() behaves correctly")
    class Allows {
        @Test
        void allowsWithOnlyTheTableOnAllowsOnlyTheTable() {
            AccessSettings settings = new AccessSettings(true, false, false);

            assertTrue(settings.allows(CodexWay.TABLE));
            assertFalse(settings.allows(CodexWay.TABLET));
            assertFalse(settings.allows(CodexWay.KEY));
        }

        @Test
        void allowsWithOnlyTheTabletOnAllowsOnlyTheTablet() {
            AccessSettings settings = new AccessSettings(false, true, false);

            assertFalse(settings.allows(CodexWay.TABLE));
            assertTrue(settings.allows(CodexWay.TABLET));
            assertFalse(settings.allows(CodexWay.KEY));
        }

        @Test
        void allowsWithOnlyTheKeyOnAllowsOnlyTheKey() {
            AccessSettings settings = new AccessSettings(false, false, true);

            assertFalse(settings.allows(CodexWay.TABLE));
            assertFalse(settings.allows(CodexWay.TABLET));
            assertTrue(settings.allows(CodexWay.KEY));
        }
    }
}

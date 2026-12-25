package com.equivalentaccess.features.transmutation;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.CodexConstants;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CodexRequest}. */
class CodexRequestTest {
    private static final long LIFETIME = CodexConstants.REQUEST_LIFETIME_MILLIS;

    private final CodexRequest request = new CodexRequest();

    /** Cases for {@code take()}. */
    @Nested
    @DisplayName("Method take() behaves correctly")
    class TakeCalls {
        /** Without the key project e keeps its screen. */
        @Test
        void takeIsFalseWithoutARequest() {
            assertFalse(request.take(0));
        }

        /** A request is good for one screen only. */
        @Test
        void takeConsumesTheRequest() {
            request.make(1_000);
            assertTrue(request.take(1_050));
            assertFalse(request.take(1_100));
        }

        /** A request still counts at the end of its lifetime. */
        @Test
        void takeAcceptsARequestAtTheEndOfItsLifetime() {
            request.make(1_000);
            assertTrue(request.take(1_000 + LIFETIME));
        }

        /** A stale request is dropped. */
        @Test
        void takeDropsAStaleRequest() {
            request.make(1_000);
            assertFalse(request.take(1_001 + LIFETIME));
            assertFalse(request.take(1_000));
        }
    }

    /** Cases for {@code make()}. */
    @Nested
    @DisplayName("Method make() behaves correctly")
    class MakeCalls {
        /** Pressing again restarts the lifetime. */
        @Test
        void makeRestartsTheLifetime() {
            request.make(0);
            request.make(LIFETIME);
            assertTrue(request.take(LIFETIME + 1));
        }

        /** The key works again after a screen was taken. */
        @Test
        void makeWorksAgainAfterATake() {
            request.make(0);
            assertTrue(request.take(1));
            request.make(2);
            assertTrue(request.take(3));
        }
    }
}

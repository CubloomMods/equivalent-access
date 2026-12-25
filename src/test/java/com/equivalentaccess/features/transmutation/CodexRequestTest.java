package com.equivalentaccess.features.transmutation;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.CodexConstants;
import org.junit.jupiter.api.Test;

class CodexRequestTest {
    private static final long LIFETIME = CodexConstants.REQUEST_LIFETIME_MILLIS;

    private final CodexRequest request = new CodexRequest();

    @Test
    void withoutTheKeyProjectEKeepsItsScreen() {
        assertFalse(request.take(0));
    }

    @Test
    void aRequestIsGoodForOneScreenOnly() {
        request.make(1_000);
        assertTrue(request.take(1_050));
        assertFalse(request.take(1_100));
    }

    @Test
    void aRequestStillCountsAtTheEndOfItsLifetime() {
        request.make(1_000);
        assertTrue(request.take(1_000 + LIFETIME));
    }

    @Test
    void aStaleRequestIsDropped() {
        request.make(1_000);
        assertFalse(request.take(1_001 + LIFETIME));
        assertFalse(request.take(1_000));
    }

    @Test
    void pressingAgainRestartsTheLifetime() {
        request.make(0);
        request.make(LIFETIME);
        assertTrue(request.take(LIFETIME + 1));
    }

    @Test
    void theKeyWorksAgainAfterAScreenWasTaken() {
        request.make(0);
        assertTrue(request.take(1));
        request.make(2);
        assertTrue(request.take(3));
    }
}

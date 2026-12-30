package com.equivalentaccess.shared.throttles;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Constants;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link RequestThrottle}. */
class RequestThrottleTest {
    /** One answer in ten ticks. */
    private final RequestThrottle throttle = new RequestThrottle(10);

    /** A player who asks. */
    private final UUID player = new UUID(0, 1);

    /** Cases for {@code allows()}. */
    @Nested
    @DisplayName("Method allows() behaves correctly")
    class AllowsCalls {
        /** A flood gets one answer for each wait. */
        @Test
        void allowsOneRequestInEachWait() {
            assertTrue(throttle.allows(player, 100));
            assertFalse(throttle.allows(player, 109));
            assertTrue(throttle.allows(player, 110));
        }

        /**
         * A holding bought again a tick after the last is bought, so that fast clicks all count.
         */
        @Test
        void allowsTheNextPurchaseOfAHoldingOneTickLater() {
            RequestThrottle purchases = new RequestThrottle(Constants.Income.ACTION_TICKS);

            assertTrue(purchases.allows(player, 100));
            assertTrue(purchases.allows(player, 101));
            assertFalse(purchases.allows(player, 101));
        }

        /** One player's requests do not hold up another's. */
        @Test
        void allowsEachPlayerApart() {
            throttle.allows(player, 100);

            assertTrue(throttle.allows(new UUID(0, 2), 100));
        }

        /** A player who left and came back is answered at once. */
        @Test
        void allowsAForgottenPlayerAgain() {
            throttle.allows(player, 100);
            throttle.forget(player);

            assertTrue(throttle.allows(player, 101));
        }
    }
}

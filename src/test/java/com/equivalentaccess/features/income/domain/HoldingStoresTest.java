package com.equivalentaccess.features.income.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link HoldingStores}. */
class HoldingStoresTest {
    /** A default cap of two hours. */
    private final HoldingStores stores = new HoldingStores(() -> new IncomeSettings(0, 120));

    /** Cases for {@code capMinutes()}. */
    @Nested
    @DisplayName("Method capMinutes() behaves correctly")
    class CapMinutesCalls {
        /** A holding's own cap wins, also when it removes it. */
        @Test
        void capMinutesPrefersTheHoldingsOwn() {
            assertEquals(120, stores.capMinutes(new Holding("g", "G", "i", 1, 1, 1), 0));
            assertEquals(
                    0,
                    stores.capMinutes(
                            new Holding(
                                    "g",
                                    "G",
                                    "i",
                                    1,
                                    1,
                                    1,
                                    List.of(),
                                    Optional.of(0),
                                    Optional.empty()),
                            0));
        }
    }
}

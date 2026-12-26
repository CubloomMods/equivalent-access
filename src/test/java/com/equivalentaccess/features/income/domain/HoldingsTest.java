package com.equivalentaccess.features.income.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link Holdings}. */
class HoldingsTest {
    /** A default cap of two hours. */
    private final Holdings holdings = new Holdings(() -> new IncomeSettings(0, 20, 120));

    /** Cases for {@code capMinutes()}. */
    @Nested
    @DisplayName("Method capMinutes() behaves correctly")
    class CapMinutesCalls {
        /** A generator's own cap wins, also when it removes it. */
        @Test
        void capMinutesPrefersTheGeneratorsOwn() {
            assertEquals(120, holdings.capMinutes(new Generator("g", "G", "i", 1, 1, 1)));
            assertEquals(
                    0,
                    holdings.capMinutes(
                            new Generator(
                                    "g",
                                    "G",
                                    "i",
                                    1,
                                    1,
                                    1,
                                    List.of(),
                                    Optional.of(0),
                                    Optional.empty())));
        }
    }
}

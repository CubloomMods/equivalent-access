package com.equivalentaccess.features.economy.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.economy.Changes;
import com.equivalentaccess.features.economy.domain.entities.PackPricesEntity;
import com.equivalentaccess.features.economy.domain.gateways.GameItemsGateway;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PackPricesCalculator}. */
class PackPricesCalculatorTest {
    /** A game that only knows these tags. */
    private static GameItemsGateway game(Map<String, List<String>> tags) {
        return new TagsOnlyGame(tags);
    }

    /** Cases for {@code calculate()}. */
    @Nested
    @DisplayName("Method calculate() behaves correctly")
    class Calculate {
        /** An item's own price beats its tag, and the later tag name beats the earlier. */
        @Test
        void calculatePrefersTheItemsOwnPriceOverItsTags() {
            PackPricesEntity pack =
                    PackPricesCalculator.calculate(
                            Changes.of(Map.of("a:one", 9L), Map.of("c:x", 1L, "c:y", 2L), Map.of()),
                            game(
                                    Map.of(
                                            "c:x", List.of("a:one", "a:two"),
                                            "c:y", List.of("a:two"))));

            assertEquals(Map.of("a:one", 9L, "a:two", 2L), pack.prices());
            assertEquals(Map.of("a:two", "c:y"), pack.tags());
            assertTrue(pack.named("a:one"));
            assertFalse(pack.named("a:two"));
        }
    }
}

package com.equivalentaccess.features.trade.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.value.domain.EconomySettings;
import com.equivalentaccess.features.value.domain.PriceList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class AppraiserTest {
    private final Appraiser appraiser =
            new Appraiser(
                    new PriceList(
                            () -> Map.of("a:gem", 100L, "a:box", 40L),
                            () -> new EconomySettings(100, 75)));

    private static TradeStack stack(String id, int count, TradeStack... inside) {
        return new TradeStack(id, count, 0, 0, false, List.of(inside));
    }

    @Nested
    @DisplayName("Method appraise() behaves correctly")
    class Appraise {
        @Test
        void appraiseOfAStackPaysEachWithItsContents() {
            SaleQuote quote = appraiser.appraise(stack("a:box", 2, stack("a:gem", 3)));

            assertEquals(2 * (30 + 225), quote.total());
            assertEquals(Set.of("a:box", "a:gem"), quote.learns());
        }

        @Test
        void appraiseListsWhatHasNoValue() {
            SaleQuote quote = appraiser.appraise(stack("a:box", 1, stack("a:rock", 1)));

            assertEquals(Set.of("a:rock"), quote.untradable());
        }
    }
}

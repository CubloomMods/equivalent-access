package com.equivalentaccess.features.economy.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.economy.domain.entities.PackPricesEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOriginEntity;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ValueOriginsCalculator}. */
class ValueOriginsCalculatorTest {
    /** An origin of this kind from these. */
    private static ValueOriginEntity origin(Enums.ValueOrigin kind, String... from) {
        return new ValueOriginEntity(kind, List.of(from));
    }

    /** Cases for {@code calculate()}. */
    @Nested
    @DisplayName("Method calculate() behaves correctly")
    class Calculate {
        /** Each way a value can come about is named. */
        @Test
        void calculateNamesEachSource() {
            Map<String, ValueOriginEntity> found =
                    ValueOriginsCalculator.calculate(
                            Set.of("a:copy", "a:own", "a:tagged", "a:built", "a:made"),
                            Set.of("a:own", "a:tagged", "a:built"),
                            Map.of("a:copy", "a:built"),
                            new PackPricesEntity(
                                    Map.of("a:own", 1L, "a:tagged", 2L, "a:gone", 0L),
                                    Map.of("a:tagged", "c:t")));

            assertEquals(
                    Map.of(
                            "a:copy", origin(Enums.ValueOrigin.COPIED, "a:built"),
                            "a:own", origin(Enums.ValueOrigin.PACK_ITEM),
                            "a:tagged", origin(Enums.ValueOrigin.PACK_TAG, "c:t"),
                            "a:built", origin(Enums.ValueOrigin.BUILT_IN),
                            "a:made", origin(Enums.ValueOrigin.RECIPE),
                            "a:gone", origin(Enums.ValueOrigin.REMOVED)),
                    found);
        }
    }
}

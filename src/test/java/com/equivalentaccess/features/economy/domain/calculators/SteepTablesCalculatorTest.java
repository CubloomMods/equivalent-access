package com.equivalentaccess.features.economy.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.ListPriceEntity;
import com.equivalentaccess.features.economy.domain.entities.ListRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SteepTablesCalculator}. */
class SteepTablesCalculatorTest {
    /** The problems of one item with one list rule of one name. */
    private static List<String> problems(Optional<Long> perLevel, long... levels) {
        List<AmountEntity> listed =
                java.util.Arrays.stream(levels).mapToObj(AmountEntity::of).toList();
        ValueRuleEntity rule =
                new ListRuleEntity(
                        new DataKeyEntity("a:c", Optional.empty()),
                        Map.of(
                                "x",
                                new ListPriceEntity(
                                        listed.stream().findFirst().orElse(AmountEntity.of(10)),
                                        listed)),
                        perLevel.map(AmountEntity::of));
        return SteepTablesCalculator.problems(Map.of("a:item", List.of(rule)));
    }

    /** Cases for {@code problems()}. */
    @Nested
    @DisplayName("Method problems() behaves correctly")
    class Problems {
        /** Doubling breaks even, so it is not named. */
        @Test
        void problemsAllowsUpToDoubling() {
            assertEquals(
                    List.of(),
                    Stream.of(
                                    problems(Optional.empty()),
                                    problems(Optional.of(2L)),
                                    problems(Optional.empty(), 100, 200, 400),
                                    problems(Optional.empty(), 100, 50))
                            .flatMap(List::stream)
                            .toList());
        }

        /** A larger step or a list that more than doubles is named. */
        @Test
        void problemsNamesWhatPaysForJoining() {
            assertEquals(
                    List.of(
                            "values.json: a:item: per_level is above 2,"
                                    + " so joining two and selling makes money"),
                    problems(Optional.of(3L)));
            assertEquals(
                    List.of(
                            "values.json: a:item: x more than doubles from one level to the next,"
                                    + " so joining two and selling makes money"),
                    problems(Optional.empty(), 100, 200, 500));
        }
    }
}

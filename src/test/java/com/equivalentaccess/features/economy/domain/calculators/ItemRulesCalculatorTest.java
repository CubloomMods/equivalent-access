package com.equivalentaccess.features.economy.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.Changes;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.TableRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ItemRulesCalculator}. */
class ItemRulesCalculatorTest {
    /** A rule that reads this component. */
    private static ValueRuleEntity rule(String component) {
        DataKeyEntity key = new DataKeyEntity(component, Optional.empty(), "id", "level");
        return new TableRuleEntity(key, Map.of());
    }

    /** Cases for {@code calculate()}. */
    @Nested
    @DisplayName("Method calculate() behaves correctly")
    class Calculate {
        /** A tag's rules reach its items, after their own. */
        @Test
        void calculateAddsTagRulesAfterTheItemsOwn() {
            ValueRuleEntity own = rule("a:own");
            ValueRuleEntity shared = rule("a:shared");

            Map<String, List<ValueRuleEntity>> found =
                    ItemRulesCalculator.calculate(
                            Changes.of(
                                    Map.of(),
                                    Map.of(),
                                    Map.of(),
                                    true,
                                    Map.of("a:ore", List.of(own), "#c:ores", List.of(shared))),
                            new TagsOnlyGame(Map.of("c:ores", List.of("a:ore", "a:gem"))));

            assertEquals(Map.of("a:ore", List.of(own, shared), "a:gem", List.of(shared)), found);
        }
    }
}

package com.equivalentaccess.features.economy.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.ItemValueEntity;
import com.equivalentaccess.features.economy.domain.entities.RulePoolEntity;
import com.equivalentaccess.features.economy.domain.entities.TableRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link RulePoolCalculator}. */
class RulePoolCalculatorTest {
    /** A table rule over this component. */
    private static ValueRuleEntity rule(String component) {
        return new TableRuleEntity(
                new DataKeyEntity(component, Optional.empty()), Map.of("x", AmountEntity.of(1)));
    }

    /** An item with these rules. */
    private static ItemValueEntity item(ValueRuleEntity... rules) {
        return new ItemValueEntity(
                Optional.empty(), Optional.empty(), Optional.empty(), List.of(rules));
    }

    /** Cases for {@code pool()}. */
    @Nested
    @DisplayName("Method pool() behaves correctly")
    class Pool {
        /** A shared rule is kept once and each item's order stays. */
        @Test
        void poolKeepsEachRuleOnce() {
            ItemValueEntity first = item(rule("a:one"), rule("a:two"));
            ItemValueEntity second = item(rule("a:two"), rule("a:one"));

            RulePoolEntity pool = RulePoolCalculator.pool(List.of(first, second, item()));

            assertEquals(List.of(rule("a:one"), rule("a:two")), pool.rules());
            assertEquals(List.of(0, 1), pool.positionsOf(first));
            assertEquals(List.of(1, 0), pool.positionsOf(second));
        }
    }
}

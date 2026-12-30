package com.equivalentaccess.features.economy.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ItemValueEntity}. */
class ItemValueEntityTest {
    /** Which variant a stack is. */
    private static final DataKeyEntity KIND = new DataKeyEntity("a:kind", Optional.empty());

    /** How good a stack is. */
    private static final DataKeyEntity LEVEL = new DataKeyEntity("a:gear", Optional.of("level"));

    /** A price for one kind, then a factor for two levels. */
    private static final List<ValueRuleEntity> RULES =
            List.of(
                    new TableRuleEntity(
                            KIND,
                            Map.of(
                                    "fire",
                                    AmountEntity.of(100),
                                    "other:ice",
                                    AmountEntity.of(50),
                                    "dud",
                                    AmountEntity.ZERO)),
                    new ScaleRuleEntity(
                            LEVEL, Map.of("1", AmountEntity.of(3, 2), "2", AmountEntity.of(2))));

    /** What a stack reading this is worth. */
    private static Optional<AmountEntity> worth(
            Optional<AmountEntity> base, Map<DataKeyEntity, DataReadEntity> data) {
        return new ItemValueEntity(base, Optional.of("a:tome"), Optional.empty(), RULES)
                .worth("a:tome", data);
    }

    /** Cases for {@code worth()}. */
    @Nested
    @DisplayName("Method worth() behaves correctly")
    class Worth {
        /** Rules apply in order: the table's price, then the factor. */
        @Test
        void worthAppliesEachRuleInOrder() {
            assertEquals(
                    Optional.of(AmountEntity.of(150)),
                    worth(
                            Optional.empty(),
                            Map.of(
                                    KIND,
                                    new TextReadEntity("a:fire"),
                                    LEVEL,
                                    new TextReadEntity("1"))));
        }

        /** A short name is the item's mod's; another mod's is written in full. */
        @Test
        void worthReadsShortNamesAsTheItemsMod() {
            assertEquals(
                    Optional.of(AmountEntity.of(50)),
                    worth(Optional.empty(), Map.of(KIND, new TextReadEntity("other:ice"))));
            assertEquals(
                    Optional.of(AmountEntity.of(7)),
                    worth(
                            Optional.of(AmountEntity.of(7)),
                            Map.of(KIND, new TextReadEntity("other:fire"))));
        }

        /** Data that is missing or not listed leaves the item's own value, or none. */
        @Test
        void worthOfUnlistedDataKeepsTheItemsValue() {
            assertEquals(
                    Optional.of(AmountEntity.of(7)),
                    worth(Optional.of(AmountEntity.of(7)), Map.of(LEVEL, new TextReadEntity("9"))));
            assertEquals(Optional.empty(), worth(Optional.empty(), Map.of()));
            assertEquals(
                    Optional.empty(),
                    worth(Optional.empty(), Map.of(LEVEL, new TextReadEntity("2"))));
        }

        /** A price of 0 cannot be traded. */
        @Test
        void worthOfZeroIsNone() {
            assertEquals(
                    Optional.empty(),
                    worth(
                            Optional.of(AmountEntity.of(7)),
                            Map.of(KIND, new TextReadEntity("a:dud"))));
        }
    }
}

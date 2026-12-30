package com.equivalentaccess.features.economy.domain.entities;

import com.equivalentaccess.core.constants.Constants;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A price for each name of a list, added to the value.
 *
 * @param prices by name; a short name takes the mod of the data component
 * @param perLevel what each level above 1 multiplies the price by; empty for price times level
 */
public record ListRuleEntity(
        DataKeyEntity key, Map<String, ListPriceEntity> prices, Optional<AmountEntity> perLevel)
        implements ValueRuleEntity {
    /** Keeps its own copy. */
    public ListRuleEntity {
        prices = Map.copyOf(prices);
    }

    /** The value plus every listed entry; a text counts as one entry of level 1. */
    @Override
    public Optional<AmountEntity> apply(
            Optional<AmountEntity> value, DataReadEntity read, String namespace) {
        String component = key.component();
        String owner = component.substring(0, Math.max(0, component.indexOf(':')));
        AmountEntity sum = AmountEntity.ZERO;
        for (ReadEntryEntity entry : entries(read)) {
            Optional<ListPriceEntity> price = ValueRuleEntity.listed(prices, entry.name(), owner);
            if (price.isPresent()) {
                sum =
                        sum.plus(price.get().at(entry.level(), perLevel))
                                .atMost(Constants.Value.MOST_WORTH);
            }
        }
        if (sum.isZero()) return value;
        return Optional.of(
                value.orElse(AmountEntity.ZERO).plus(sum).atMost(Constants.Value.MOST_WORTH));
    }

    /** What was read, as a list. */
    private static List<ReadEntryEntity> entries(DataReadEntity read) {
        return switch (read) {
            case ListReadEntity list -> list.entries();
            case TextReadEntity one -> List.of(new ReadEntryEntity(one.text(), AmountEntity.of(1)));
        };
    }
}

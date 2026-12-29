package com.equivalentaccess.features.economy.domain.repositories;

import com.equivalentaccess.features.economy.domain.entities.ItemValueEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOriginEntity;
import java.util.Map;
import java.util.Optional;

/** What is known about every item. */
public interface ValueRepository {
    /** By item id; the same map until something changes. */
    Map<String, ItemValueEntity> items();

    /** Where the item's value comes from; empty for one that has none and was not removed. */
    default Optional<ValueOriginEntity> origin(String itemId) {
        return Optional.ofNullable(items().get(itemId)).flatMap(ItemValueEntity::origin);
    }
}

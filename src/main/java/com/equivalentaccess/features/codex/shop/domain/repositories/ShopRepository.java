package com.equivalentaccess.features.codex.shop.domain.repositories;

import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntity;
import java.util.List;
import java.util.Optional;

/** The shops the pack defines. */
public interface ShopRepository {
    /** Every shop. */
    List<ShopEntity> all();

    /** The shop with this id. */
    default Optional<ShopEntity> find(String id) {
        return all().stream().filter(s -> s.id().equals(id)).findFirst();
    }
}

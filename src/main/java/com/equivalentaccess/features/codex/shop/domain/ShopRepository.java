package com.equivalentaccess.features.codex.shop.domain;

import java.util.List;
import java.util.Optional;

/** The shops the pack defines. */
public interface ShopRepository {
    /** Every shop. */
    List<Shop> all();

    /** The shop with this id. */
    default Optional<Shop> find(String id) {
        return all().stream().filter(s -> s.id().equals(id)).findFirst();
    }
}

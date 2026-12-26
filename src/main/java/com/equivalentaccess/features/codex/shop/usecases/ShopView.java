package com.equivalentaccess.features.codex.shop.usecases;

import com.equivalentaccess.features.codex.shop.domain.Shop;
import java.util.List;

/** A shop and its rows for one player. */
public record ShopView(Shop shop, List<ShopRow> rows) {
    /** Keeps its own copies of what it is given. */
    public ShopView {
        rows = List.copyOf(rows);
    }
}

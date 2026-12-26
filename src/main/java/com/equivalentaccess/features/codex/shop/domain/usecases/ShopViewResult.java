package com.equivalentaccess.features.codex.shop.domain.usecases;

import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntity;
import java.util.List;

/** A shop and its rows for one player. */
public record ShopViewResult(ShopEntity shop, List<ShopRowResult> rows) {
    /** Keeps its own copies of what it is given. */
    public ShopViewResult {
        rows = List.copyOf(rows);
    }
}

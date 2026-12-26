package com.equivalentaccess.features.shop.usecases;

import com.equivalentaccess.features.condition.domain.FactSource;
import com.equivalentaccess.features.condition.domain.Requirements;
import com.equivalentaccess.features.shop.domain.Shop;
import com.equivalentaccess.features.shop.domain.ShopEntry;
import com.equivalentaccess.features.shop.domain.ShopRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Works out what a player sees of a shop. Entries whose stack does not exist are left out. */
public final class DescribeShopUseCase {
    /** The pack's shops. */
    private final ShopRepository shops;

    /** Describes the shops of {@code shops}. */
    public DescribeShopUseCase(ShopRepository shops) {
        this.shops = shops;
    }

    /** The view, or empty when there is no such shop. */
    public Optional<ShopView> execute(DescribeShopParams params) {
        return shops.find(params.shopId()).map(shop -> describe(params, shop));
    }

    /** One shop as this player sees it, locks included. */
    private static ShopView describe(DescribeShopParams params, Shop shop) {
        FactSource facts = params.facts().apply(shop);
        List<ShopRow> rows = new ArrayList<>();
        for (ShopEntry entry : shop.entries()) {
            if (!params.goods().exists(entry)) continue;
            int bought = params.records().bought(shop.id(), entry.id());
            boolean owned =
                    (entry.limit() > 0 && bought >= entry.limit())
                            || Requirements.isOwned(entry.requires(), facts);
            rows.add(
                    new ShopRow(
                            entry,
                            entry.price().of(facts),
                            Requirements.firstUnmet(entry.requires(), facts),
                            Requirements.firstUnmetBrief(entry.requires(), facts),
                            bought,
                            owned));
        }
        return new ShopView(shop, List.copyOf(rows));
    }
}

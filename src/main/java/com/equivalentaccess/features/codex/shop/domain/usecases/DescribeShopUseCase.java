package com.equivalentaccess.features.codex.shop.domain.usecases;

import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntity;
import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntryEntity;
import com.equivalentaccess.features.codex.shop.domain.repositories.ShopRepository;
import com.equivalentaccess.features.economy.condition.domain.calculators.RequirementsCalculator;
import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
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
    public Optional<ShopViewResult> execute(DescribeShopParams params) {
        return shops.find(params.shopId()).map(shop -> describe(params, shop));
    }

    /** One shop as this player sees it, locks included. */
    private static ShopViewResult describe(DescribeShopParams params, ShopEntity shop) {
        FactGateway facts = params.facts().apply(shop);
        List<ShopRowResult> rows = new ArrayList<>();
        for (ShopEntryEntity entry : shop.entries()) {
            if (!params.goods().exists(entry)) continue;
            int bought = params.records().bought(shop.id(), entry.id());
            boolean owned =
                    (entry.limit() > 0 && bought >= entry.limit())
                            || RequirementsCalculator.isOwned(entry.requires(), facts);
            rows.add(
                    new ShopRowResult(
                            entry,
                            entry.price().of(facts),
                            RequirementsCalculator.firstUnmet(entry.requires(), facts),
                            RequirementsCalculator.firstUnmetBrief(entry.requires(), facts),
                            bought,
                            owned));
        }
        return new ShopViewResult(shop, List.copyOf(rows));
    }
}

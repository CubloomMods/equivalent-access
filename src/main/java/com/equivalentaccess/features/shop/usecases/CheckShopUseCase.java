package com.equivalentaccess.features.shop.usecases;

import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.shop.domain.Shop;
import com.equivalentaccess.features.shop.domain.ShopEntry;
import com.equivalentaccess.features.shop.domain.ShopInspector;
import com.equivalentaccess.features.shop.domain.ShopRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Tells a pack maker what in a shop file does not work in this game. */
public final class CheckShopUseCase {
    /** The pack's shops. */
    private final ShopRepository shops;

    /** Checks the shops of {@code shops}. */
    public CheckShopUseCase(ShopRepository shops) {
        this.shops = shops;
    }

    /** The report, or empty when there is no such shop. */
    public Optional<CheckShopReport> execute(CheckShopParams params) {
        return shops.find(params.shopId()).map(shop -> check(shop, params.inspector()));
    }

    /** Lists what is wrong with each entry. */
    private static CheckShopReport check(Shop shop, ShopInspector inspector) {
        List<String> problems = new ArrayList<>();
        for (ShopEntry entry : shop.entries()) {
            if (!inspector.stackResolves(entry.stackJson())) problems.add(entry.id());
        }
        for (ShopEntry entry : shop.entries()) {
            for (String command : entry.commands()) {
                if (inspector.commandParses(command)) continue;
                ModConstants.LOG.warn(
                        "Shop '{}' entry '{}': command does not parse: {}",
                        shop.id(),
                        entry.id(),
                        command);
                problems.add("cmd:" + entry.id());
            }
        }
        inspector.invalidFacts(shop.facts()).forEach(f -> problems.add("fact:" + f));
        if (!problems.isEmpty()) {
            ModConstants.LOG.warn(
                    "Shop '{}': {} entr(ies) do not resolve", shop.id(), problems.size());
        }
        return new CheckShopReport(shop.entries().size(), List.copyOf(problems));
    }
}

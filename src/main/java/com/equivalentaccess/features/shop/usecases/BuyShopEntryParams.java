package com.equivalentaccess.features.shop.usecases;

import com.equivalentaccess.features.condition.domain.FactSource;
import com.equivalentaccess.features.shop.domain.CommandRunner;
import com.equivalentaccess.features.shop.domain.Goods;
import com.equivalentaccess.features.shop.domain.PurchaseRecords;
import com.equivalentaccess.features.shop.domain.Shop;
import com.equivalentaccess.shared.economy.Wallet;
import java.util.function.Function;

/**
 * One purchase. {@code facts} may be read once; {@code freshFacts} reads the player's data again,
 * to see what commands changed.
 */
public record BuyShopEntryParams(
        String shopId,
        String entryId,
        Function<Shop, FactSource> facts,
        Function<Shop, FactSource> freshFacts,
        Wallet wallet,
        PurchaseRecords records,
        Goods goods,
        CommandRunner commands) {}

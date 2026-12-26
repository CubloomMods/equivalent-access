package com.equivalentaccess.features.codex.shop.usecases;

import com.equivalentaccess.features.codex.shop.domain.CommandRunner;
import com.equivalentaccess.features.codex.shop.domain.Goods;
import com.equivalentaccess.features.codex.shop.domain.PurchaseRecords;
import com.equivalentaccess.features.codex.shop.domain.Shop;
import com.equivalentaccess.features.economy.account.domain.Wallet;
import com.equivalentaccess.features.economy.condition.domain.FactSource;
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

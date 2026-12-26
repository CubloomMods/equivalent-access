package com.equivalentaccess.features.codex.shop.domain.usecases;

import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntity;
import com.equivalentaccess.features.codex.shop.domain.gateways.CommandGateway;
import com.equivalentaccess.features.codex.shop.domain.gateways.GoodsGateway;
import com.equivalentaccess.features.codex.shop.domain.repositories.PurchaseRecordsRepository;
import com.equivalentaccess.features.economy.account.domain.gateways.WalletGateway;
import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import java.util.function.Function;

/**
 * One purchase. {@code facts} may be read once; {@code freshFacts} reads the player's data again,
 * to see what commands changed.
 */
public record BuyShopEntryParams(
        String shopId,
        String entryId,
        Function<ShopEntity, FactGateway> facts,
        Function<ShopEntity, FactGateway> freshFacts,
        WalletGateway wallet,
        PurchaseRecordsRepository records,
        GoodsGateway goods,
        CommandGateway commands) {}

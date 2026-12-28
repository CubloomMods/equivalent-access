package com.equivalentaccess.features.codex.domain.usecases;

import com.equivalentaccess.features.codex.domain.entities.ShopEntity;
import com.equivalentaccess.features.codex.domain.gateways.GoodsGateway;
import com.equivalentaccess.features.codex.domain.repositories.PurchaseRecordsRepository;
import com.equivalentaccess.features.economy.domain.gateways.CommandGateway;
import com.equivalentaccess.features.economy.domain.gateways.FactGateway;
import com.equivalentaccess.features.economy.domain.gateways.WalletGateway;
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

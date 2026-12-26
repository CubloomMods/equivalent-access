package com.equivalentaccess.features.codex.shop.domain.usecases;

import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntity;
import com.equivalentaccess.features.codex.shop.domain.gateways.GoodsGateway;
import com.equivalentaccess.features.codex.shop.domain.repositories.PurchaseRecordsRepository;
import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import java.util.function.Function;

/** What one player is shown of a shop. */
public record DescribeShopParams(
        String shopId,
        Function<ShopEntity, FactGateway> facts,
        PurchaseRecordsRepository records,
        GoodsGateway goods) {}

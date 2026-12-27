package com.equivalentaccess.features.codex.domain.usecases;

import com.equivalentaccess.features.codex.domain.entities.ShopEntity;
import com.equivalentaccess.features.codex.domain.gateways.GoodsGateway;
import com.equivalentaccess.features.codex.domain.repositories.PurchaseRecordsRepository;
import com.equivalentaccess.features.economy.domain.gateways.FactGateway;
import java.util.function.Function;

/** What one player is shown of a shop. */
public record DescribeShopParams(
        String shopId,
        Function<ShopEntity, FactGateway> facts,
        PurchaseRecordsRepository records,
        GoodsGateway goods) {}

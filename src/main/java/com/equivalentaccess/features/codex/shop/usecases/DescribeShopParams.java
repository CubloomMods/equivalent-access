package com.equivalentaccess.features.codex.shop.usecases;

import com.equivalentaccess.features.codex.shop.domain.Goods;
import com.equivalentaccess.features.codex.shop.domain.PurchaseRecords;
import com.equivalentaccess.features.codex.shop.domain.Shop;
import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import java.util.function.Function;

/** What one player is shown of a shop. */
public record DescribeShopParams(
        String shopId, Function<Shop, FactGateway> facts, PurchaseRecords records, Goods goods) {}

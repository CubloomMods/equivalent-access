package com.equivalentaccess.features.shop.usecases;

import com.equivalentaccess.features.condition.domain.FactSource;
import com.equivalentaccess.features.shop.domain.Goods;
import com.equivalentaccess.features.shop.domain.PurchaseRecords;
import com.equivalentaccess.features.shop.domain.Shop;
import java.util.function.Function;

/** What one player is shown of a shop. */
public record DescribeShopParams(
        String shopId, Function<Shop, FactSource> facts, PurchaseRecords records, Goods goods) {}

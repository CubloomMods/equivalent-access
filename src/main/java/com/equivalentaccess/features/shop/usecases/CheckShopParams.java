package com.equivalentaccess.features.shop.usecases;

import com.equivalentaccess.features.shop.domain.ShopInspector;

/** A shop to check against the running game. */
public record CheckShopParams(String shopId, ShopInspector inspector) {}

package com.equivalentaccess.features.codex.shop.usecases;

import com.equivalentaccess.features.codex.shop.domain.ShopInspector;

/** A shop to check against the running game. */
public record CheckShopParams(String shopId, ShopInspector inspector) {}

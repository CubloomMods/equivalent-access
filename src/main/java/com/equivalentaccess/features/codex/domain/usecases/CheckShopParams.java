package com.equivalentaccess.features.codex.domain.usecases;

import com.equivalentaccess.features.codex.domain.gateways.ShopInspectorGateway;

/** A shop to check against the running game. */
public record CheckShopParams(String shopId, ShopInspectorGateway inspector) {}

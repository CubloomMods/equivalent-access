package com.equivalentaccess.features.economy.domain.usecases;

import com.equivalentaccess.features.economy.domain.gateways.DeliveryGateway;
import com.equivalentaccess.features.economy.domain.gateways.WalletGateway;

/** A price to take for a delivery; {@code what} names the purchase in the log. */
public record ChargeForDeliveryParams(
        String what, long price, WalletGateway wallet, DeliveryGateway delivery) {}

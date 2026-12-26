package com.equivalentaccess.features.estate.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.economy.account.domain.gateways.WalletGateway;
import com.equivalentaccess.features.estate.domain.Estate;

/** One purchase of a holding. */
public record BuyHoldingParams(
        String holdingId,
        Enums.BuyAmount amount,
        Estate estate,
        WalletGateway wallet,
        long balance,
        long now) {}

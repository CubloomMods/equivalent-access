package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.income.domain.Estate;
import com.equivalentaccess.shared.economy.Wallet;

/** One purchase of a generator. */
public record BuyGeneratorParams(
        String generatorId,
        Enums.BuyAmount amount,
        Estate estate,
        Wallet wallet,
        long balance,
        long now) {}

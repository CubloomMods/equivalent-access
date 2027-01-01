package com.equivalentaccess.features.chronicle.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.chronicle.domain.repositories.ChronicleRepository;
import com.equivalentaccess.features.economy.domain.gateways.WalletGateway;

/** One purchase of a story. */
public record BuyStoryParams(
        String storyId,
        Enums.BuyAmount amount,
        ChronicleRepository chronicle,
        WalletGateway wallet,
        long balance,
        long now) {}

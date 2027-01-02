package com.equivalentaccess.features.chronicle.domain.usecases;

import com.equivalentaccess.features.chronicle.domain.repositories.ChronicleRepository;
import com.equivalentaccess.features.economy.domain.gateways.WalletGateway;

/** One player at one server tick and game time. */
public record PayIncomeParams(
        int serverTick, ChronicleRepository chronicle, WalletGateway wallet, long now) {}

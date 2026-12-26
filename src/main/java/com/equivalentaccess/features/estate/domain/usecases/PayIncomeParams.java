package com.equivalentaccess.features.estate.domain.usecases;

import com.equivalentaccess.features.economy.account.domain.gateways.WalletGateway;
import com.equivalentaccess.features.estate.domain.repositories.EstateRepository;

/** One player at one server tick and game time. */
public record PayIncomeParams(
        int serverTick, EstateRepository estate, WalletGateway wallet, long now) {}

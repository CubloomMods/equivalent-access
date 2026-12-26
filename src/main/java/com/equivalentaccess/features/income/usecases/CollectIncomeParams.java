package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.features.income.domain.Estate;
import com.equivalentaccess.shared.economy.Wallet;
import java.util.Optional;

/** Collects one generator's store, or with no id all of them, at a game time. */
public record CollectIncomeParams(
        Optional<String> generatorId, Estate estate, Wallet wallet, long now) {}

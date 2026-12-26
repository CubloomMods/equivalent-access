package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.features.income.domain.Estate;
import com.equivalentaccess.shared.economy.Wallet;
import java.util.Optional;

/** Collects one holding's store, or with no id all of them, at a game time. */
public record CollectIncomeParams(
        Optional<String> holdingId, Estate estate, Wallet wallet, long now) {}

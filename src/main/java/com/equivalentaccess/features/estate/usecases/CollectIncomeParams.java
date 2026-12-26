package com.equivalentaccess.features.estate.usecases;

import com.equivalentaccess.features.economy.account.domain.Wallet;
import com.equivalentaccess.features.estate.domain.Estate;
import java.util.Optional;

/** Collects one holding's store, or with no id all of them, at a game time. */
public record CollectIncomeParams(
        Optional<String> holdingId, Estate estate, Wallet wallet, long now) {}

package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.features.income.domain.Estate;
import com.equivalentaccess.shared.economy.Wallet;

/** One player at one server tick and game time. */
public record PayIncomeParams(int serverTick, Estate estate, Wallet wallet, long now) {}

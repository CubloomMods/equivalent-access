package com.equivalentaccess.features.estate.usecases;

import com.equivalentaccess.features.economy.account.domain.Wallet;
import com.equivalentaccess.features.estate.domain.Estate;

/** One player at one server tick and game time. */
public record PayIncomeParams(int serverTick, Estate estate, Wallet wallet, long now) {}

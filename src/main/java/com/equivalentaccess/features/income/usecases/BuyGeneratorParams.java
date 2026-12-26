package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.features.income.domain.Estate;
import com.equivalentaccess.shared.economy.Wallet;

/** One purchase of a generator. */
public record BuyGeneratorParams(String generatorId, Estate estate, Wallet wallet, long now) {}

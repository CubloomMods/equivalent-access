package com.equivalentaccess.features.economy.domain.entities;

import com.equivalentaccess.core.constants.Enums;

/** So many of one coin, with the number already written out. */
public record CoinAmountEntity(Enums.Coin coin, String number) {}

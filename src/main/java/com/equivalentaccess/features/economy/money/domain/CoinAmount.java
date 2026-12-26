package com.equivalentaccess.features.economy.money.domain;

import com.equivalentaccess.core.constants.Enums;

/** So many of one coin, with the number already written out. */
public record CoinAmount(Enums.Coin coin, String number) {}

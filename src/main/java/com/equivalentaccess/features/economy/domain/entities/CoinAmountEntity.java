package com.equivalentaccess.features.economy.domain.entities;

/** So many of one coin, with the number already written out. */
public record CoinAmountEntity(CoinEntity coin, String number) {}

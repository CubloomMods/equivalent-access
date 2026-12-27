package com.equivalentaccess.features.codex.domain.usecases;

import com.equivalentaccess.features.economy.domain.entities.AccountEntity;

/**
 * One purchase.
 *
 * @param itemId what to buy
 * @param wanted how many the player asked for
 * @param room how many there is space for
 * @param account who pays
 */
public record BuyParams(String itemId, int wanted, int room, AccountEntity account) {}

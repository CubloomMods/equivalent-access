package com.equivalentaccess.features.economy.domain.usecases;

import com.equivalentaccess.features.economy.domain.entities.AccountEntity;

/**
 * One player sending coins to another.
 *
 * @param from the sender's account
 * @param to the receiver's account
 * @param self whether both are the same player
 * @param amount the coins to send
 */
public record PayParams(AccountEntity from, AccountEntity to, boolean self, long amount) {}

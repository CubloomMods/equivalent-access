package com.equivalentaccess.features.codex.domain.usecases;

import com.equivalentaccess.features.codex.domain.entities.TradeStackEntity;
import com.equivalentaccess.features.economy.domain.entities.AccountEntity;

/** One sale: what is offered, whether the player agreed to lose what is lost, and who is paid. */
public record SellParams(TradeStackEntity stack, boolean confirmed, AccountEntity account) {}

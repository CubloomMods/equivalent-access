package com.equivalentaccess.features.codex.trade.domain.usecases;

import com.equivalentaccess.features.codex.trade.domain.entities.TradeStackEntity;
import com.equivalentaccess.features.economy.account.domain.entities.AccountEntity;

/** One sale: what is offered, whether the player agreed to lose what is lost, and who is paid. */
public record SellParams(TradeStackEntity stack, boolean confirmed, AccountEntity account) {}

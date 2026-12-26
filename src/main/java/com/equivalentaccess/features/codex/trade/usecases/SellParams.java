package com.equivalentaccess.features.codex.trade.usecases;

import com.equivalentaccess.features.codex.trade.domain.TradeStack;
import com.equivalentaccess.features.economy.account.Account;

/** One sale: what is offered, whether the player agreed to lose what is lost, and who is paid. */
public record SellParams(TradeStack stack, boolean confirmed, Account account) {}

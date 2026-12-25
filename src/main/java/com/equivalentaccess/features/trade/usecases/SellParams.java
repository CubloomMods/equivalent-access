package com.equivalentaccess.features.trade.usecases;

import com.equivalentaccess.features.account.Account;
import com.equivalentaccess.features.trade.domain.TradeStack;

/** One sale: what is offered, whether the player agreed to lose what is lost, and who is paid. */
public record SellParams(TradeStack stack, boolean confirmed, Account account) {}

package com.equivalentaccess.features.codex.trade.usecases;

import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.codex.trade.domain.SaleQuote;
import java.util.Optional;

/** The quote of a sale, and why it did not happen if it did not. */
public record SellResult(SaleQuote quote, Optional<Failure> failure) {}

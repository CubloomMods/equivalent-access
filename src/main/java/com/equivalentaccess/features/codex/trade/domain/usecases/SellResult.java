package com.equivalentaccess.features.codex.trade.domain.usecases;

import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.codex.trade.domain.entities.SaleQuoteEntity;
import java.util.Optional;

/** The quote of a sale, and why it did not happen if it did not. */
public record SellResult(SaleQuoteEntity quote, Optional<Failure> failure) {}

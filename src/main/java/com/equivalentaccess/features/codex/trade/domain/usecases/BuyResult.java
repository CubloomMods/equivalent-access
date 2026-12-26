package com.equivalentaccess.features.codex.trade.domain.usecases;

import com.equivalentaccess.core.errors.Failure;
import java.util.Optional;

/** How many were paid for, and why none were if none were. */
public record BuyResult(int count, Optional<Failure> failure) {}

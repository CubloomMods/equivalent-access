package com.equivalentaccess.features.locator.usecases;

import com.equivalentaccess.features.locator.domain.StructureSearch;
import com.equivalentaccess.shared.economy.Wallet;

/** One search with a compass. */
public record LocateStructureParams(String target, StructureSearch search, Wallet wallet) {}

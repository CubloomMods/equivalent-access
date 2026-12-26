package com.equivalentaccess.features.surveyor.usecases;

import com.equivalentaccess.features.economy.account.domain.gateways.WalletGateway;
import com.equivalentaccess.features.surveyor.domain.StructureSearch;

/** One search with a compass. */
public record LocateStructureParams(String target, StructureSearch search, WalletGateway wallet) {}

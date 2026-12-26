package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.features.economy.account.domain.gateways.WalletGateway;
import com.equivalentaccess.features.surveyor.domain.gateways.StructureSearchGateway;

/** One search with a compass. */
public record LocateStructureParams(
        String target, StructureSearchGateway search, WalletGateway wallet) {}

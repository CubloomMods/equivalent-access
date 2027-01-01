package com.equivalentaccess.features.chronicle.domain.usecases;

import com.equivalentaccess.features.chronicle.domain.repositories.ChronicleRepository;
import com.equivalentaccess.features.economy.domain.gateways.WalletGateway;
import java.util.Optional;

/** Collects one story's store, or with no id all of them, at a game time. */
public record CollectIncomeParams(
        Optional<String> storyId, ChronicleRepository chronicle, WalletGateway wallet, long now) {}

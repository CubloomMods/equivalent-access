package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.features.economy.domain.gateways.WalletGateway;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.repositories.OwnedCompassRepository;
import java.util.Optional;

/** Which compass is bought, by whom and from which money. */
public record BuyCompassParams(
        Optional<PlaceEntity> place, OwnedCompassRepository owned, WalletGateway wallet) {}

package com.equivalentaccess.features.economy.domain.gateways;

import com.equivalentaccess.core.errors.Failure;
import java.util.Optional;

/** Hands over what a player has just paid for. */
public interface DeliveryGateway {
    /** Delivers, or says why nothing was delivered. */
    Optional<Failure> deliver();
}

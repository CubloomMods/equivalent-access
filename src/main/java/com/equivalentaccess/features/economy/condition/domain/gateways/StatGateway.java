package com.equivalentaccess.features.economy.condition.domain.gateways;

import java.math.BigInteger;

/**
 * One statistic a feature offers to requirements.
 *
 * @param <P> what a player is to the source
 */
public interface StatGateway<P> {
    /** The statistic's value for this player. */
    BigInteger of(P player);
}

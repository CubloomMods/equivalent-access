package com.equivalentaccess.features.bestiary.usecases;

import com.equivalentaccess.features.bestiary.domain.CreatureSettings;
import com.equivalentaccess.features.bestiary.domain.Progress;
import com.equivalentaccess.features.economy.account.domain.gateways.WalletGateway;
import java.util.function.IntConsumer;

/**
 * One purchase of sigils.
 *
 * @param price copper for one, as the server works it out; 0 when none is sold
 * @param hand gives the player that many sigils
 */
public record BuySigilParams(
        CreatureSettings settings,
        Progress progress,
        long price,
        int count,
        WalletGateway wallet,
        IntConsumer hand) {}

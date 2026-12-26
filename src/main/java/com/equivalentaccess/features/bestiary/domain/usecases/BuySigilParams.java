package com.equivalentaccess.features.bestiary.domain.usecases;

import com.equivalentaccess.features.bestiary.domain.entities.CreatureSettingsEntity;
import com.equivalentaccess.features.bestiary.domain.entities.ProgressEntity;
import com.equivalentaccess.features.economy.account.domain.gateways.WalletGateway;
import java.util.function.IntConsumer;

/**
 * One purchase of sigils.
 *
 * @param price copper for one, as the server works it out; 0 when none is sold
 * @param hand gives the player that many sigils
 */
public record BuySigilParams(
        CreatureSettingsEntity settings,
        ProgressEntity progress,
        long price,
        int count,
        WalletGateway wallet,
        IntConsumer hand) {}

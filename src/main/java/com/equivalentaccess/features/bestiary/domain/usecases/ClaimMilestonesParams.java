package com.equivalentaccess.features.bestiary.domain.usecases;

import com.equivalentaccess.features.bestiary.domain.entities.CreatureSettingsEntity;
import com.equivalentaccess.features.bestiary.domain.entities.ProgressEntity;
import com.equivalentaccess.features.bestiary.domain.repositories.ClaimedMilestonesRepository;
import com.equivalentaccess.features.economy.account.domain.gateways.WalletGateway;
import java.util.function.Consumer;

/**
 * One counted kill, to be rewarded.
 *
 * @param progress the player's kills, this one included
 * @param command runs one command as the server
 */
public record ClaimMilestonesParams(
        String entityId,
        String playerName,
        CreatureSettingsEntity settings,
        ProgressEntity progress,
        boolean summoned,
        ClaimedMilestonesRepository claimed,
        WalletGateway wallet,
        Consumer<String> command) {}

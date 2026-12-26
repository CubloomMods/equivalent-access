package com.equivalentaccess.features.bestiary.usecases;

import com.equivalentaccess.features.bestiary.domain.ClaimedMilestones;
import com.equivalentaccess.features.bestiary.domain.CreatureSettings;
import com.equivalentaccess.features.bestiary.domain.Progress;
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
        CreatureSettings settings,
        Progress progress,
        boolean summoned,
        ClaimedMilestones claimed,
        WalletGateway wallet,
        Consumer<String> command) {}

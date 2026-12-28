package com.equivalentaccess.features.rewards.domain.usecases;

import com.equivalentaccess.features.economy.domain.gateways.FactGateway;
import com.equivalentaccess.features.rewards.domain.gateways.RewardDeliveryGateway;
import com.equivalentaccess.features.rewards.domain.repositories.ReachedRewardsRepository;
import java.util.Map;
import java.util.function.Function;

/**
 * One pass over one player.
 *
 * @param facts builds the player's facts from the names the file declares
 * @param statistics check the rewards that only need statistics
 * @param savedData check the rewards that read saved data
 */
public record AwardRewardsParams(
        Function<Map<String, String>, FactGateway> facts,
        ReachedRewardsRepository reached,
        RewardDeliveryGateway delivery,
        boolean statistics,
        boolean savedData) {}

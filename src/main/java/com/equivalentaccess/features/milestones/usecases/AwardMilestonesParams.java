package com.equivalentaccess.features.milestones.usecases;

import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import com.equivalentaccess.features.milestones.domain.MilestoneRewards;
import com.equivalentaccess.features.milestones.domain.ReachedMilestones;
import java.util.Map;
import java.util.function.Function;

/**
 * One pass over one player.
 *
 * @param facts builds the player's facts from the names the file declares
 * @param statistics check the milestones that only need statistics
 * @param savedData check the milestones that read saved data
 */
public record AwardMilestonesParams(
        Function<Map<String, String>, FactGateway> facts,
        ReachedMilestones reached,
        MilestoneRewards rewards,
        boolean statistics,
        boolean savedData) {}

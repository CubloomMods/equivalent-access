package com.equivalentaccess.features.milestone.usecases;

import com.equivalentaccess.features.condition.domain.FactSource;
import com.equivalentaccess.features.milestone.domain.MilestoneRewards;
import com.equivalentaccess.features.milestone.domain.ReachedMilestones;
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
        Function<Map<String, String>, FactSource> facts,
        ReachedMilestones reached,
        MilestoneRewards rewards,
        boolean statistics,
        boolean savedData,
        String playerName) {}

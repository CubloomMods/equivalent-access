package com.equivalentaccess.features.milestone.integration;

import com.equivalentaccess.core.constants.MilestoneConstants;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.condition.integration.PlayerFacts;
import com.equivalentaccess.features.condition.integration.PlayerStats;
import com.equivalentaccess.features.knowledge.integration.KnowledgeTeacher;
import com.equivalentaccess.features.milestone.domain.MilestoneRepository;
import com.equivalentaccess.features.milestone.usecases.AwardMilestonesParams;
import com.equivalentaccess.features.milestone.usecases.AwardMilestonesUseCase;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Checks each online player on a schedule: statistics often, because they are cheap, and saved data
 * less often, with one lazy snapshot per player per pass.
 */
final class MilestoneService {
    /** The pack's milestones. */
    private final MilestoneRepository milestones;

    /** Awards those that are due. */
    private final AwardMilestonesUseCase award;

    /** The players' statistics. */
    private final PlayerStats stats;

    /** Teaches the sets milestones grant. */
    private final KnowledgeTeacher knowledge;

    /** Awards through {@code award} on the server tick. */
    MilestoneService(
            MilestoneRepository milestones,
            AwardMilestonesUseCase award,
            PlayerStats stats,
            KnowledgeTeacher knowledge) {
        this.milestones = milestones;
        this.award = award;
        this.stats = stats;
        this.knowledge = knowledge;
    }

    /** Runs a pass when the tick is due; every online player is checked. */
    void onServerTick(MinecraftServer server) {
        int tick = server.getTickCount();
        if (tick % MilestoneConstants.PASS_TICKS != 0) return;
        boolean statistics = tick % MilestoneConstants.STATISTICS_TICKS == 0;
        boolean savedData = tick % MilestoneConstants.SAVED_DATA_TICKS == 0;
        if (!statistics && !savedData) return;
        if (milestones.current().milestones().isEmpty()) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            try {
                award.execute(
                        new AwardMilestonesParams(
                                facts -> new PlayerFacts(player, facts, stats),
                                new PlayerReached(player),
                                new PlayerRewards(player, knowledge),
                                statistics,
                                savedData));
            } catch (RuntimeException ex) {
                // Saved data and rewards come from other mods: skip this player for this pass.
                ModConstants.LOG.error("Milestones failed for a player", ex);
            }
        }
    }
}

package com.equivalentaccess.features.milestones.integration;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.condition.game.gateways.PlayerFactGateway;
import com.equivalentaccess.features.economy.condition.game.services.PlayerStatsService;
import com.equivalentaccess.features.economy.knowledge.game.services.KnowledgeTeacherService;
import com.equivalentaccess.features.milestones.domain.MilestoneRepository;
import com.equivalentaccess.features.milestones.usecases.AwardMilestonesParams;
import com.equivalentaccess.features.milestones.usecases.AwardMilestonesUseCase;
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
    private final PlayerStatsService stats;

    /** Teaches the sets milestones grant. */
    private final KnowledgeTeacherService knowledge;

    /** Awards through {@code award} on the server tick. */
    MilestoneService(
            MilestoneRepository milestones,
            AwardMilestonesUseCase award,
            PlayerStatsService stats,
            KnowledgeTeacherService knowledge) {
        this.milestones = milestones;
        this.award = award;
        this.stats = stats;
        this.knowledge = knowledge;
    }

    /** Runs a pass when the tick is due; every online player is checked. */
    void onServerTick(MinecraftServer server) {
        int tick = server.getTickCount();
        if (tick % Constants.Milestone.PASS_TICKS != 0) return;
        boolean statistics = tick % Constants.Milestone.STATISTICS_TICKS == 0;
        boolean savedData = tick % Constants.Milestone.SAVED_DATA_TICKS == 0;
        if (!statistics && !savedData) return;
        if (milestones.current().milestones().isEmpty()) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            try {
                award.execute(
                        new AwardMilestonesParams(
                                facts -> new PlayerFactGateway(player, facts, stats),
                                new PlayerReached(player),
                                new PlayerRewards(player, knowledge),
                                statistics,
                                savedData));
            } catch (RuntimeException ex) {
                // Saved data and rewards come from other mods: skip this player for this pass.
                Constants.Mod.LOG.error("Milestones failed for a player", ex);
            }
        }
    }
}

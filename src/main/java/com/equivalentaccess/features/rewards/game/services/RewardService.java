package com.equivalentaccess.features.rewards.game.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.game.gateways.PlayerFactGateway;
import com.equivalentaccess.features.economy.game.services.KnowledgeTeacherService;
import com.equivalentaccess.features.economy.game.services.PlayerStatsService;
import com.equivalentaccess.features.rewards.domain.repositories.RewardRepository;
import com.equivalentaccess.features.rewards.domain.usecases.AwardRewardsParams;
import com.equivalentaccess.features.rewards.domain.usecases.AwardRewardsUseCase;
import com.equivalentaccess.features.rewards.game.gateways.PlayerRewardDeliveryGateway;
import com.equivalentaccess.features.rewards.game.repositories.PlayerReachedRewardsRepository;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Checks each online player on a schedule: statistics often, because they are cheap, and saved data
 * less often, with one lazy snapshot per player per pass.
 */
public final class RewardService {
    /** The pack's rewards. */
    private final RewardRepository rewards;

    /** Awards those that are due. */
    private final AwardRewardsUseCase award;

    /** The players' statistics. */
    private final PlayerStatsService stats;

    /** Teaches the sets rewards grant. */
    private final KnowledgeTeacherService knowledge;

    /** Awards through {@code award} on the server tick. */
    public RewardService(
            RewardRepository rewards,
            AwardRewardsUseCase award,
            PlayerStatsService stats,
            KnowledgeTeacherService knowledge) {
        this.rewards = rewards;
        this.award = award;
        this.stats = stats;
        this.knowledge = knowledge;
    }

    /** Runs a pass when the tick is due; every online player is checked. */
    public void onServerTick(MinecraftServer server) {
        int tick = server.getTickCount();
        if (tick % Constants.Reward.PASS_TICKS != 0) return;
        boolean statistics = tick % Constants.Reward.STATISTICS_TICKS == 0;
        boolean savedData = tick % Constants.Reward.SAVED_DATA_TICKS == 0;
        if (!statistics && !savedData) return;
        if (rewards.current().rewards().isEmpty()) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            try {
                award.execute(
                        new AwardRewardsParams(
                                facts -> new PlayerFactGateway(player, facts, stats),
                                new PlayerReachedRewardsRepository(player),
                                new PlayerRewardDeliveryGateway(player, knowledge),
                                statistics,
                                savedData));
            } catch (RuntimeException ex) {
                // Saved data and rewards come from other mods: skip this player for this pass.
                Constants.Mod.LOG.error("Rewards failed for a player", ex);
            }
        }
    }
}

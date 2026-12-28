package com.equivalentaccess.features.rewards;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.game.services.KnowledgeTeacherService;
import com.equivalentaccess.features.economy.game.services.PlayerStatsService;
import com.equivalentaccess.features.rewards.data.models.RewardSetModel;
import com.equivalentaccess.features.rewards.data.repositories.JsonRewardRepository;
import com.equivalentaccess.features.rewards.domain.repositories.RewardRepository;
import com.equivalentaccess.features.rewards.domain.usecases.AwardRewardsUseCase;
import com.equivalentaccess.features.rewards.domain.usecases.QuestProgressUseCase;
import com.equivalentaccess.features.rewards.game.gateways.QuestProgressGateway;
import com.equivalentaccess.features.rewards.game.services.RewardService;
import com.equivalentaccess.shared.config.datasources.JsonFileDataSource;
import com.equivalentaccess.shared.platform.calculators.ModPathCalculator;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Rewards from {@code config/equivalent_access/rewards.json}: knowledge, commands and a message,
 * once per player.
 */
public final class RewardSlice implements FeatureSlice {
    /** Where the saved list of reached rewards is registered. */
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Constants.Mod.MOD_ID);

    /** The ids of the rewards a player has reached. */
    public static final Supplier<AttachmentType<Set<String>>> REACHED =
            ATTACHMENTS.register(
                    "rewards_reached",
                    () ->
                            AttachmentType.<Set<String>>builder(
                                            () -> (Set<String>) new HashSet<String>())
                                    .serialize(
                                            Codec.STRING
                                                    .listOf()
                                                    .xmap(
                                                            l -> (Set<String>) new HashSet<>(l),
                                                            ArrayList::new))
                                    .copyOnDeath()
                                    .build());

    /** The pack's rewards. */
    private final RewardRepository rewards =
            new JsonRewardRepository(
                    new JsonFileDataSource<>(
                            ModPathCalculator.config(Constants.Reward.FILE),
                            RewardSetModel::fromJson),
                    () -> System.nanoTime() / 1_000_000);

    /** Checks players for new rewards. */
    private final RewardService service;

    /** The FTB Quests progress bars. */
    private final QuestProgressGateway quests;

    /** Rewards that read {@code stats} and teach through {@code knowledge}. */
    public RewardSlice(PlayerStatsService stats, KnowledgeTeacherService knowledge) {
        this.service =
                new RewardService(rewards, new AwardRewardsUseCase(rewards), stats, knowledge);
        this.quests = new QuestProgressGateway(rewards, new QuestProgressUseCase(rewards), stats);
    }

    /** Returns "reward". */
    @Override
    public String name() {
        return "reward";
    }

    /** Adds the registrations, listeners and messages both sides need. */
    @Override
    public void registerCommon(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        NeoForge.EVENT_BUS.addListener(
                ServerTickEvent.Post.class, e -> service.onServerTick(e.getServer()));
        quests.register();
    }
}

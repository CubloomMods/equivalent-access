package com.equivalentaccess.features.milestones;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.condition.game.services.PlayerStatsService;
import com.equivalentaccess.features.economy.knowledge.game.services.KnowledgeTeacherService;
import com.equivalentaccess.features.milestones.data.models.MilestoneSetModel;
import com.equivalentaccess.features.milestones.data.repositories.JsonMilestoneRepository;
import com.equivalentaccess.features.milestones.domain.repositories.MilestoneRepository;
import com.equivalentaccess.features.milestones.domain.usecases.AwardMilestonesUseCase;
import com.equivalentaccess.features.milestones.domain.usecases.QuestProgressUseCase;
import com.equivalentaccess.features.milestones.game.gateways.QuestProgressGateway;
import com.equivalentaccess.features.milestones.game.services.MilestoneService;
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
 * Milestones from {@code config/equivalent_access/milestones.json}: knowledge, commands and a
 * message, once per player.
 */
public final class MilestoneSlice implements FeatureSlice {
    /** Where the saved list of reached milestones is registered. */
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Constants.Mod.MOD_ID);

    /** The ids of the milestones a player has reached. */
    public static final Supplier<AttachmentType<Set<String>>> REACHED =
            ATTACHMENTS.register(
                    "milestones_reached",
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

    /** The pack's milestones. */
    private final MilestoneRepository milestones =
            new JsonMilestoneRepository(
                    new JsonFileDataSource<>(
                            ModPathCalculator.config("milestones.json"),
                            Constants.Milestone.SAMPLE,
                            MilestoneSetModel::fromJson),
                    () -> System.nanoTime() / 1_000_000);

    /** Checks players for new milestones. */
    private final MilestoneService service;

    /** The FTB Quests progress bars. */
    private final QuestProgressGateway quests;

    /** Milestones that read {@code stats} and teach through {@code knowledge}. */
    public MilestoneSlice(PlayerStatsService stats, KnowledgeTeacherService knowledge) {
        this.service =
                new MilestoneService(
                        milestones, new AwardMilestonesUseCase(milestones), stats, knowledge);
        this.quests =
                new QuestProgressGateway(milestones, new QuestProgressUseCase(milestones), stats);
    }

    /** Returns "milestone". */
    @Override
    public String name() {
        return "milestone";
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

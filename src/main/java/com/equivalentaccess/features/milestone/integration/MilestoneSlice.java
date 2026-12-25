package com.equivalentaccess.features.milestone.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.MilestoneConstants;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.condition.integration.PlayerStats;
import com.equivalentaccess.features.knowledge.integration.KnowledgeSlice;
import com.equivalentaccess.features.milestone.data.JsonMilestoneRepository;
import com.equivalentaccess.features.milestone.data.MilestoneSetModel;
import com.equivalentaccess.features.milestone.domain.MilestoneRepository;
import com.equivalentaccess.features.milestone.usecases.AwardMilestonesUseCase;
import com.equivalentaccess.features.milestone.usecases.QuestProgressUseCase;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.equivalentaccess.shared.platform.ModPaths;
import com.equivalentaccess.shared.platform.ProjectE;
import com.google.gson.JsonObject;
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
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ModConstants.MOD_ID);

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

    private final MilestoneRepository milestones =
            new JsonMilestoneRepository(
                    new ReloadingConfig<>(
                            new JsonFileSource<>(
                                    ModPaths.config("milestones.json"),
                                    MilestoneConstants.SAMPLE,
                                    MilestoneSetModel::fromJson),
                            MilestoneSetModel::toEntity,
                            MilestoneSetModel.fromJson(new JsonObject()).toEntity(),
                            System::currentTimeMillis));
    private final MilestoneService service;
    private final QuestProgressBridge quests;

    /** Milestones that read {@code stats} and teach through {@code knowledge}. */
    public MilestoneSlice(PlayerStats stats, ProjectE projectE, KnowledgeSlice knowledge) {
        this.service =
                new MilestoneService(
                        milestones,
                        new AwardMilestonesUseCase(milestones),
                        stats,
                        projectE,
                        knowledge);
        this.quests =
                new QuestProgressBridge(milestones, new QuestProgressUseCase(milestones), stats);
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

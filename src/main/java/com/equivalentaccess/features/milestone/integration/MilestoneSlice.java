package com.equivalentaccess.features.milestone.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.ModConstants;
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
 * Slice: EMC milestones from config/equivalent_access/milestones.json (knowledge + commands +
 * message, once per player).
 */
public final class MilestoneSlice implements FeatureSlice {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ModConstants.MOD_ID);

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

    @Override
    public String name() {
        return "milestone";
    }

    @Override
    public void registerCommon(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        NeoForge.EVENT_BUS.addListener(
                ServerTickEvent.Post.class, e -> MilestoneService.onServerTick(e.getServer()));
        QuestProgressBridge.register();
    }
}

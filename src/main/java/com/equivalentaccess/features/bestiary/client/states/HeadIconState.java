package com.equivalentaccess.features.bestiary.client.states;

import com.equivalentaccess.features.bestiary.domain.entities.PortraitFitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.MultiBufferSource;

/** How one creature's head is drawn; empty when it cannot be. */
public record HeadIconState(
        Optional<BiConsumer<PoseStack, MultiBufferSource>> drawing,
        Optional<PortraitFitEntity> fit) {
    /** No head: nothing is drawn. */
    public static final HeadIconState NONE = new HeadIconState(Optional.empty(), Optional.empty());
}

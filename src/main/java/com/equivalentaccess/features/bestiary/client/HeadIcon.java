package com.equivalentaccess.features.bestiary.client;

import com.equivalentaccess.features.bestiary.domain.PortraitFit;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.MultiBufferSource;

/** How one creature's head is drawn; empty when it cannot be. */
record HeadIcon(
        Optional<BiConsumer<PoseStack, MultiBufferSource>> drawing, Optional<PortraitFit> fit) {
    /** No head: nothing is drawn. */
    static final HeadIcon NONE = new HeadIcon(Optional.empty(), Optional.empty());
}

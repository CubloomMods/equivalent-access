package com.equivalentaccess.features.bestiary.client.renderers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.client.calculators.ModelExtentsCalculator;
import com.equivalentaccess.features.bestiary.client.formatters.CreatureNameFormatter;
import com.equivalentaccess.features.bestiary.domain.entities.PortraitFitEntity;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Draws a creature, or a piece of one, into a rectangle of the screen. What is drawn is first
 * measured, so that it fills the rectangle whatever its size.
 */
final class CreatureRenderer {
    /** Degrees that turn a model upright on screen. */
    private static final float FLIPPED = 180;

    /** Holds functions only: never made. */
    private CreatureRenderer() {}

    /** A creature of that kind for pictures only; empty when it cannot be made. */
    static Optional<LivingEntity> make(String entityId, float yaw) {
        try {
            Optional<LivingEntity> made =
                    CreatureNameFormatter.type(entityId)
                            .map(type -> (Entity) type.create(Minecraft.getInstance().level))
                            .filter(LivingEntity.class::isInstance)
                            .map(LivingEntity.class::cast);
            made.ifPresent(entity -> {
                entity.yBodyRot = yaw;
                entity.yBodyRotO = yaw;
                entity.setYRot(yaw);
                entity.yHeadRot = yaw;
                entity.yHeadRotO = yaw;
            });
            return made;
        } catch (RuntimeException ex) {
            // Another mod's creature: its error costs the picture, not the game.
            Constants.Mod.LOG.error("Could not make a picture of {}", entityId, ex);
            return Optional.empty();
        }
    }

    /**
     * Draws the whole creature about the origin, upright on the screen.
     *
     * @param tilt degrees it leans towards the viewer, to show what is flat from the front
     */
    static void whole(LivingEntity entity, float tilt, PoseStack pose, MultiBufferSource buffers) {
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        pose.pushPose();
        pose.scale(1, 1, -1);
        pose.mulPose(Axis.ZP.rotationDegrees(FLIPPED));
        pose.mulPose(Axis.XP.rotationDegrees(-tilt));
        dispatcher.setRenderShadow(false);
        try {
            dispatcher.render(entity, 0, 0, 0, 0, 1, pose, buffers, LightTexture.FULL_BRIGHT);
        } finally {
            dispatcher.setRenderShadow(true);
            pose.popPose();
        }
    }

    /** How to fit what {@code drawing} draws; empty when it draws nothing. */
    static Optional<ModelExtentsCalculator> measure(
            BiConsumer<PoseStack, MultiBufferSource> drawing) {
        ModelExtentsCalculator found =
                ModelExtentsCalculator.measure(buffers -> drawing.accept(new PoseStack(), buffers));
        return Optional.of(found).filter(extents -> !extents.isEmpty());
    }

    /** Draws fitted and clipped to the rectangle. */
    static void draw(
            GuiGraphics g,
            BiConsumer<PoseStack, MultiBufferSource> drawing,
            PortraitFitEntity fit,
            int left,
            int top,
            int width,
            int height) {
        g.enableScissor(left, top, left + width, top + height);
        PoseStack pose = g.pose();
        pose.pushPose();
        try {
            pose.translate(left + width / 2f, top + height / 2f, 150);
            pose.scale(fit.scale(), fit.scale(), fit.scale());
            pose.translate(-fit.centreX(), -fit.centreY(), 0);
            Lighting.setupForEntityInInventory();
            drawing.accept(pose, g.bufferSource());
            g.flush();
        } finally {
            pose.popPose();
            Lighting.setupFor3DItems();
            g.disableScissor();
        }
    }
}

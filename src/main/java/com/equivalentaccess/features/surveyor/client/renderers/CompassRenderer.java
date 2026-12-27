package com.equivalentaccess.features.surveyor.client.renderers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.client.calculators.NeedleAngleCalculator;
import com.equivalentaccess.features.surveyor.client.repositories.CompassArtRepository;
import com.equivalentaccess.features.surveyor.client.states.NeedleState;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.game.registries.CompassItemsRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Draws a compass from three pictures: the case, stacked to give it a side, the dial and the needle
 * turned over it. The needle of another player's compass shows your own direction to its spot.
 */
public final class CompassRenderer extends BlockEntityWithoutLevelRenderer {
    /** The pictures of each look. */
    private final CompassArtRepository art;

    /** The swing of each place's needle. */
    private final Map<String, NeedleState> needles = new HashMap<>();

    /** Draws with the pictures of {@code art}. */
    public CompassRenderer(CompassArtRepository art) {
        super(
                Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
        this.art = art;
    }

    /** The layers, from the back of the case to the needle. */
    @Override
    public void renderByItem(
            ItemStack stack,
            ItemDisplayContext context,
            PoseStack pose,
            MultiBufferSource buffers,
            int light,
            int overlay) {
        String look =
                stack.getOrDefault(CompassItemsRegistry.LOOK.get(), Constants.Compass.DEFAULT_LOOK);
        ResourceLocation casing = art.layer(look, "case");
        for (int slice = 0; slice < 4; slice++) {
            quad(pose, buffers, casing, 0.468f + slice * 0.016f, 120, light, overlay);
        }
        quad(pose, buffers, casing, 0.533f, 255, light, overlay);
        quad(pose, buffers, art.layer(look, "dial"), 0.533f, 255, light, overlay);
        pose.pushPose();
        pose.translate(0.5f, 0.5f, 0f);
        pose.mulPose(Axis.ZN.rotationDegrees(needle(stack)));
        pose.translate(-0.5f, -0.5f, 0f);
        quad(pose, buffers, art.layer(look, "needle"), 0.536f, 255, light, overlay);
        pose.popPose();
    }

    /** Where the needle is now, clockwise from up. */
    private float needle(ItemStack stack) {
        Entity holder = stack.getEntityRepresentation();
        if (holder == null) holder = Minecraft.getInstance().player;
        if (holder == null) return Constants.Compass.REST_DEGREES;
        long tick = holder.level().getGameTime();
        NeedleState state =
                needles.computeIfAbsent(
                        stack.getOrDefault(CompassItemsRegistry.PLACE.get(), ""),
                        key -> new NeedleState(Constants.Compass.REST_DEGREES));
        if (stack.has(CompassItemsRegistry.SEARCHING.get())) return state.spin(tick);
        FoundSpotEntity spot = stack.get(CompassItemsRegistry.SPOT.get());
        if (spot == null) {
            float sway = Constants.Compass.REST_SWAY * (float) Math.sin(tick / 9.0);
            return state.toward(Constants.Compass.REST_DEGREES + sway, tick);
        }
        if (!spot.dimension().equals(holder.level().dimension().location().toString())) {
            float drift = (float) (tick * 4.0 + 120.0 * Math.sin(tick / 17.0));
            return state.toward(NeedleAngleCalculator.wrap(drift), tick);
        }
        return state.toward(
                NeedleAngleCalculator.toward(
                        holder.getX(), holder.getZ(), holder.getYRot(), spot.x(), spot.z()),
                tick);
    }

    /** One picture over the whole item square at a depth. */
    private static void quad(
            PoseStack pose,
            MultiBufferSource buffers,
            ResourceLocation texture,
            float depth,
            int shade,
            int light,
            int overlay) {
        VertexConsumer vertices = buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
        PoseStack.Pose last = pose.last();
        corner(vertices, last, 0, 0, depth, 0, 1, shade, light, overlay);
        corner(vertices, last, 1, 0, depth, 1, 1, shade, light, overlay);
        corner(vertices, last, 1, 1, depth, 1, 0, shade, light, overlay);
        corner(vertices, last, 0, 1, depth, 0, 0, shade, light, overlay);
    }

    /** One corner of a picture. */
    private static void corner(
            VertexConsumer vertices,
            PoseStack.Pose pose,
            float x,
            float y,
            float z,
            float u,
            float v,
            int shade,
            int light,
            int overlay) {
        vertices.addVertex(pose, x, y, z)
                .setColor(shade, shade, shade, 255)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(pose, 0f, 0f, 1f);
    }
}

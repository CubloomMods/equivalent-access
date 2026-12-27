package com.equivalentaccess.features.surveyor.client.renderers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.client.calculators.CompassArtCalculator;
import com.equivalentaccess.features.surveyor.client.repositories.CompassArtRepository;
import com.equivalentaccess.features.surveyor.client.services.NeedleService;
import com.equivalentaccess.features.surveyor.game.registries.CompassItemsRegistry;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Draws a compass from three pictures: the case, stacked to give it a side, the dial and the needle
 * turned over it. The needle of another player's compass shows your own direction to its spot.
 */
public final class CompassRenderer extends BlockEntityWithoutLevelRenderer {
    /** The pictures of each look. */
    private final CompassArtRepository art;

    /** Where each needle is. */
    private final NeedleService needles;

    /** Draws with the pictures of {@code art} and the needles of {@code needles}. */
    public CompassRenderer(CompassArtRepository art, NeedleService needles) {
        super(
                Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
        this.art = art;
        this.needles = needles;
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
        Optional<BakedModel> replaced = whole(look);
        if (replaced.isPresent()) {
            model(replaced.get(), stack, pose, buffers, light, overlay);
            return;
        }
        ResourceLocation casing = art.layer(look, "case");
        for (int slice = 0; slice < 4; slice++) {
            quad(pose, buffers, casing, 0.468f + slice * 0.016f, 120, light, overlay);
        }
        quad(pose, buffers, casing, 0.533f, 255, light, overlay);
        quad(pose, buffers, art.layer(look, "dial"), 0.533f, 255, light, overlay);
        pose.pushPose();
        pose.translate(0.5f, 0.5f, 0f);
        pose.mulPose(Axis.ZN.rotationDegrees(needles.degrees(stack)));
        pose.translate(-0.5f, -0.5f, 0f);
        quad(pose, buffers, art.layer(look, "needle"), 0.536f, 255, light, overlay);
        pose.popPose();
    }

    /** A pack's own model for this look, when it gave one. */
    private Optional<BakedModel> whole(String look) {
        return CompassArtCalculator.model(look)
                .map(path -> ModelResourceLocation.standalone(ModIdFormatter.id(path)))
                .map(id -> Minecraft.getInstance().getModelManager().getModel(id))
                .filter(model ->
                        model != Minecraft.getInstance().getModelManager().getMissingModel());
    }

    /** Draws a pack's model, at the frame its overrides choose for the needle. */
    private static void model(
            BakedModel base,
            ItemStack stack,
            PoseStack pose,
            MultiBufferSource buffers,
            int light,
            int overlay) {
        Minecraft game = Minecraft.getInstance();
        BakedModel chosen =
                Optional.ofNullable(
                                base.getOverrides()
                                        .resolve(base, stack, game.level, game.player, 0))
                        .orElse(base);
        for (RenderType type : chosen.getRenderTypes(stack, true)) {
            game.getItemRenderer()
                    .renderModelLists(chosen, stack, light, overlay, pose, buffers.getBuffer(type));
        }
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

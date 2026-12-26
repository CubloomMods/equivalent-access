package com.equivalentaccess.features.bestiary.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.LivingEntity;

/**
 * How far a model really reaches, found by drawing it once into a buffer that only notes where each
 * point lands. A creature's collision box says little about wings, tails or a mod's large models.
 */
final class ModelExtents implements VertexConsumer {
    private float minX = Float.MAX_VALUE;
    private float maxX = -Float.MAX_VALUE;
    private float minY = Float.MAX_VALUE;
    private float maxY = -Float.MAX_VALUE;

    /** The extents of the creature as it stands; its collision box when nothing was drawn. */
    static ModelExtents of(LivingEntity entity) {
        ModelExtents found = new ModelExtents();
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        dispatcher.setRenderShadow(false);
        try {
            dispatcher.render(
                    entity,
                    0,
                    0,
                    0,
                    0,
                    1,
                    new PoseStack(),
                    type -> found,
                    LightTexture.FULL_BRIGHT);
        } finally {
            dispatcher.setRenderShadow(true);
        }
        if (found.minX > found.maxX) {
            float half = entity.getBbWidth() / 2;
            found.minX = -half;
            found.maxX = half;
            found.minY = 0;
            found.maxY = entity.getBbHeight();
        }
        return found;
    }

    float minX() {
        return minX;
    }

    float maxX() {
        return maxX;
    }

    float minY() {
        return minY;
    }

    float maxY() {
        return maxY;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        minX = Math.min(minX, x);
        maxX = Math.max(maxX, x);
        minY = Math.min(minY, y);
        maxY = Math.max(maxY, y);
        return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        return this;
    }
}

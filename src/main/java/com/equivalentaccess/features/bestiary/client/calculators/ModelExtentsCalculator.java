package com.equivalentaccess.features.bestiary.client.calculators;

import com.equivalentaccess.features.bestiary.domain.entities.PortraitFitEntity;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.Consumer;
import net.minecraft.client.renderer.MultiBufferSource;

/**
 * How far a model really reaches, found by drawing it once into a buffer that only notes where each
 * point lands. A creature's collision box says little about wings, tails or a mod's large models.
 */
public final class ModelExtentsCalculator implements VertexConsumer {
    /** A side this much shorter than the other makes a drawing a sliver. */
    private static final float SLIVER = 0.4f;

    /** The leftmost point drawn. */
    private float minX = Float.MAX_VALUE;

    /** The rightmost point drawn. */
    private float maxX = -Float.MAX_VALUE;

    /** The lowest y drawn. */
    private float minY = Float.MAX_VALUE;

    /** The highest y drawn. */
    private float maxY = -Float.MAX_VALUE;

    /** The extents of whatever {@code drawing} draws; empty extents when it draws nothing. */
    public static ModelExtentsCalculator measure(Consumer<MultiBufferSource> drawing) {
        ModelExtentsCalculator found = new ModelExtentsCalculator();
        drawing.accept(type -> found);
        return found;
    }

    /** Whether nothing was drawn at all. */
    public boolean isEmpty() {
        return minX > maxX;
    }

    /** How to fill a frame with what was measured. */
    public PortraitFitEntity fit(int width, int height, double factor) {
        return PortraitFitEntity.of(minX, maxX, minY, maxY, width, height, factor);
    }

    /** Whether it is far longer one way than the other, as a pair of eye stalks is. */
    public boolean isSliver() {
        float across = maxX - minX;
        float up = maxY - minY;
        return Math.min(across, up) < Math.max(across, up) * SLIVER;
    }

    /** Widens the bounds to hold the point. */
    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        minX = Math.min(minX, x);
        maxX = Math.max(maxX, x);
        minY = Math.min(minY, y);
        maxY = Math.max(maxY, y);
        return this;
    }

    /** Ignored: only positions are measured. */
    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
        return this;
    }

    /** Ignored: only positions are measured. */
    @Override
    public VertexConsumer setUv(float u, float v) {
        return this;
    }

    /** Ignored: only positions are measured. */
    @Override
    public VertexConsumer setUv1(int u, int v) {
        return this;
    }

    /** Ignored: only positions are measured. */
    @Override
    public VertexConsumer setUv2(int u, int v) {
        return this;
    }

    /** Ignored: only positions are measured. */
    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        return this;
    }
}

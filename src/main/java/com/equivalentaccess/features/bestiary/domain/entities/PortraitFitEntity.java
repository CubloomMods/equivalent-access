package com.equivalentaccess.features.bestiary.domain.entities;

/**
 * How to draw a model so that it fills its frame, however small or large it is.
 *
 * @param scale pixels for one block of the model
 * @param centreX the middle of the model across, in blocks
 * @param centreY the middle of the model up, in blocks
 */
public record PortraitFitEntity(float scale, float centreX, float centreY) {
    /** The least a model counts as measuring, so that the scale stays finite. */
    private static final float SMALLEST_SIZE = 0.05f;

    /**
     * Fits what a model reaches into a frame of {@code width} by {@code height} pixels, then
     * applies the pack's own factor. A model with no size is treated as very small, not as
     * infinite.
     */
    public static PortraitFitEntity of(
            float minX, float maxX, float minY, float maxY, int width, int height, double factor) {
        float across = Math.max(SMALLEST_SIZE, maxX - minX);
        float up = Math.max(SMALLEST_SIZE, maxY - minY);
        float scale = (float) (Math.min(width / across, height / up) * factor);
        return new PortraitFitEntity(scale, (minX + maxX) / 2, (minY + maxY) / 2);
    }
}

package com.equivalentaccess.features.bestiary.domain.entities;

/**
 * A round target that is easier to hit than the picture inside it.
 *
 * @param top nothing above this counts, so that the target does not reach into what is over it
 */
public record RoundAreaEntity(double centreX, double centreY, double radius, double top) {
    /** Whether the point is on the target. */
    public boolean contains(double x, double y) {
        double across = x - centreX;
        double down = y - centreY;
        return y >= top && across * across + down * down <= radius * radius;
    }
}

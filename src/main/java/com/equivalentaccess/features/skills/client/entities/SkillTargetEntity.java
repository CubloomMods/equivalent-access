package com.equivalentaccess.features.skills.client.entities;

import com.equivalentaccess.core.constants.Enums;

/**
 * A place of the page that can be pointed at, from the window's corner.
 *
 * @param key the school, skill or seal it stands for, or the rank's number; empty when it needs
 *     none
 */
public record SkillTargetEntity(
        Enums.SkillTarget kind, String key, int x, int y, int width, int height) {
    /** Whether the point lies on it. */
    public boolean holds(double px, double py) {
        return px >= x && px < x + width && py >= y && py < y + height;
    }

    /** The middle, across. */
    public int centreX() {
        return x + width / 2;
    }

    /** The middle, down. */
    public int centreY() {
        return y + height / 2;
    }
}

package com.equivalentaccess.features.bestiary.sigil.domain.entities;

/**
 * Where a sigil puts a creature, like a spawn egg.
 *
 * @param besideClicked next to the clicked block, not inside it
 * @param onTop standing on that block
 */
public record SummonPlacementEntity(boolean besideClicked, boolean onTop) {
    /**
     * A solid block is summoned beside or on top of; one that can be walked through is replaced.
     */
    public static SummonPlacementEntity of(boolean solid, boolean clickedFromAbove) {
        return new SummonPlacementEntity(solid, solid && clickedFromAbove);
    }
}

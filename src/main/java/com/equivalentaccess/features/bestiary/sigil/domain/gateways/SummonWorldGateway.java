package com.equivalentaccess.features.bestiary.sigil.domain.gateways;

/** The game's side of one summon: a place in a level. */
public interface SummonWorldGateway {
    /** True when the game has this creature. */
    boolean knows(String entityId);

    /** True when the world's difficulty would remove this creature. */
    boolean tooPeacefulFor(String entityId);

    /** Puts the creature in the world, marked as summoned; false when the game refused. */
    boolean spawn(String entityId);

    /** Whether the creature fits at the spot without ending up inside blocks. */
    boolean hasRoom(String entityId);
}

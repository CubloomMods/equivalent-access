package com.equivalentaccess.features.bestiary.domain;

/** The pack's say on the Bestiary. */
public interface BestiaryRepository {
    /** The shared rules of the last good read. */
    BestiaryRules rules();

    /** What the creature's own file says; nothing when it has none. */
    CreatureOverride override(String entityId);
}

package com.equivalentaccess.core;

import net.neoforged.bus.api.IEventBus;

/**
 * A vertical slice: one self-contained feature that owns its own registrations, logic and
 * (optionally) client code. The mod entry point only knows this interface.
 */
public interface FeatureSlice {
    /** Short stable name, used for logging. */
    String name();

    /** Register everything needed on both logical sides (items, payloads, commands...). */
    void registerCommon(IEventBus modBus);

    /**
     * Register client-only parts (key mappings, screens...). Called only on the physical client.
     */
    default void registerClient(IEventBus modBus) {}
}

package com.equivalentaccess.app;

import com.equivalentaccess.features.codex.client.registries.HubTabsRegistry;
import net.neoforged.bus.api.IEventBus;

/** A feature that also puts tabs in the Codex. */
public interface TabSlice extends FeatureSlice {
    /** Adds the tabs. Called only on the physical client, after registerClient. */
    void registerTabs(IEventBus modBus, HubTabsRegistry tabs);
}

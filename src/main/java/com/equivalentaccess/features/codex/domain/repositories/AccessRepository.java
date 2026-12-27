package com.equivalentaccess.features.codex.domain.repositories;

import com.equivalentaccess.features.codex.domain.entities.AccessSettingsEntity;

/** Where the pack says which ways into the Codex are on. */
public interface AccessRepository {
    /** The current settings. */
    public AccessSettingsEntity get();
}

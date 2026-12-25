package com.equivalentaccess.features.codex.domain;

/** Where the pack says which ways into the Codex are on. */
public interface AccessRepository {
    /** The current settings. */
    AccessSettings get();
}

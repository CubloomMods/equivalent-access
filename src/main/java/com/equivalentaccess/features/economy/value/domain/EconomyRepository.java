package com.equivalentaccess.features.economy.value.domain;

/** Where the economy settings come from. */
public interface EconomyRepository {
    /** The settings of the last good read. */
    EconomySettings get();
}

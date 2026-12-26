package com.equivalentaccess.features.economy.value.domain.repositories;

import com.equivalentaccess.features.economy.value.domain.entities.EconomySettingsEntity;

/** Where the economy settings come from. */
public interface EconomyRepository {
    /** The settings of the last good read. */
    public EconomySettingsEntity get();
}

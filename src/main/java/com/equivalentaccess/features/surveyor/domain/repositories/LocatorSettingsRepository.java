package com.equivalentaccess.features.surveyor.domain.repositories;

import com.equivalentaccess.features.surveyor.domain.entities.LocatorSettingsEntity;

/** The pack's locator settings. */
public interface LocatorSettingsRepository {
    /** The settings as they are now. */
    public LocatorSettingsEntity get();
}

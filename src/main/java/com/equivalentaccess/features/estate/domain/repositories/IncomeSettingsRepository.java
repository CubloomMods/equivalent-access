package com.equivalentaccess.features.estate.domain.repositories;

import com.equivalentaccess.features.estate.domain.entities.IncomeSettingsEntity;

/** The pack's income settings. */
public interface IncomeSettingsRepository {
    /** The settings as they are now. */
    public IncomeSettingsEntity get();
}

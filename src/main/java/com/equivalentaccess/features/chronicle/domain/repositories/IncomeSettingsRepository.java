package com.equivalentaccess.features.chronicle.domain.repositories;

import com.equivalentaccess.features.chronicle.domain.entities.IncomeSettingsEntity;

/** The pack's income settings. */
public interface IncomeSettingsRepository {
    /** The settings as they are now. */
    public IncomeSettingsEntity get();
}

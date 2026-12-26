package com.equivalentaccess.features.economy.value.domain.repositories;

import com.equivalentaccess.features.economy.value.domain.entities.ValueOverridesEntity;

/** Where a pack's value changes come from. */
public interface OverrideRepository {
    /** The changes of the last good read. */
    public ValueOverridesEntity get();
}

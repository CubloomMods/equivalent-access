package com.equivalentaccess.features.economy.value.domain;

/** Where a pack's value changes come from. */
public interface OverrideRepository {
    /** The changes of the last good read. */
    ValueOverrides get();
}

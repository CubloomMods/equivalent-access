package com.equivalentaccess.features.economy.domain.repositories;

import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import java.util.Optional;

/** A pack's value changes: read, and changed by command. */
public interface OverrideRepository {
    /** The changes of the last good read. */
    public ValueOverridesEntity get();

    /**
     * Keeps {@code value} for the item, 0 meaning it cannot be traded, or forgets the item's entry
     * when empty. Fails, changing nothing, when what is kept cannot be read or written.
     */
    Optional<Failure> change(String itemId, Optional<Long> value);
}

package com.equivalentaccess.features.economy.value.domain.repositories;

import com.equivalentaccess.core.errors.Failure;
import java.util.Optional;

/** Changes a pack's value changes. */
public interface OverrideEditorRepository {
    /**
     * Keeps {@code value} for the item, 0 meaning it cannot be traded, or forgets the item's entry
     * when empty. Fails, changing nothing, when what is kept cannot be read or written.
     */
    Optional<Failure> change(String itemId, Optional<Long> value);
}

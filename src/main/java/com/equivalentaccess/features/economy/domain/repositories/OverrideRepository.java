package com.equivalentaccess.features.economy.domain.repositories;

import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.domain.entities.TableLineEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import java.util.Optional;

/** A pack's value changes: read, and changed by command. */
public interface OverrideRepository {
    /** The changes of the last good read. */
    public ValueOverridesEntity get();

    /**
     * Writes one line of a table, keeping the rest of it. Fails as {@link #change} does, and with
     * {@code NOT_ALLOWED} when the entry has no place for the line's rule.
     */
    Optional<Failure> price(TableLineEntity line);

    /**
     * The config folder's file that has this entry, such as {@code economy/values.json}; empty when
     * only a datapack or nothing has it.
     */
    Optional<String> fileOf(String key);

    /**
     * Keeps {@code value} for the item, 0 meaning it cannot be traded, or forgets the item's whole
     * entry when empty. Fails, changing nothing, when what is kept cannot be read or written.
     */
    Optional<Failure> change(String itemId, Optional<Long> value);

    /**
     * Keeps what selling the item teaches, empty for nothing, beside its value. Fails as {@link
     * #change} does.
     */
    Optional<Failure> teach(String itemId, Optional<String> target);
}

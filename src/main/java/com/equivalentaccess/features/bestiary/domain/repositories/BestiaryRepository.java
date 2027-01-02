package com.equivalentaccess.features.bestiary.domain.repositories;

import com.equivalentaccess.features.bestiary.domain.entities.BestiaryRulesEntity;
import com.equivalentaccess.features.bestiary.domain.entities.ConfigReportEntity;
import com.equivalentaccess.features.bestiary.domain.entities.CreatureOverrideEntity;
import java.util.List;
import java.util.Optional;

/** The pack's say on the Bestiary. */
public interface BestiaryRepository {
    /** The shared rules of the last good read. */
    BestiaryRulesEntity rules();

    /** What the creature's own file says; nothing when it has none. */
    CreatureOverrideEntity override(String entityId);

    /** Reads every config file of the Bestiary anew and says what is wrong in each. */
    List<ConfigReportEntity> reports();

    /**
     * Makes the creature's file if there is none, holding nothing, and says where it is.
     *
     * @throws java.io.IOException when the file cannot be written, or the id cannot have one
     */
    String create(String entityId) throws java.io.IOException;

    /**
     * Writes into the creature's file how its sigil is priced. One of the two cancels the other,
     * wherever that was said; with neither, the file says nothing of the price.
     *
     * @throws java.io.IOException when the file cannot be read or written, or the id cannot have
     *     one
     */
    void price(String entityId, Optional<Long> price, Optional<Integer> percent)
            throws java.io.IOException;
}

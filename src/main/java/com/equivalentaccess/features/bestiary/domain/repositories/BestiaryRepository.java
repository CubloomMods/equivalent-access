package com.equivalentaccess.features.bestiary.domain.repositories;

import com.equivalentaccess.features.bestiary.domain.entities.BestiaryRulesEntity;
import com.equivalentaccess.features.bestiary.domain.entities.ConfigReportEntity;
import com.equivalentaccess.features.bestiary.domain.entities.CreatureOverrideEntity;
import java.util.List;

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
}

package com.equivalentaccess.features.surveyor.domain.repositories;

import com.equivalentaccess.features.surveyor.domain.entities.CompassCatalogEntity;

/** The pack's compass settings. */
public interface CompassRepository {
    /** The places and the reach as they are now. */
    public CompassCatalogEntity get();
}

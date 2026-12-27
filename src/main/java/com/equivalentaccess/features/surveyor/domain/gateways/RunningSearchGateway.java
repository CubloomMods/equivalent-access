package com.equivalentaccess.features.surveyor.domain.gateways;

import com.equivalentaccess.features.surveyor.domain.entities.SearchProgressEntity;

/** A search that does a little each time it is asked. */
public interface RunningSearchGateway {
    /** Works a little, and says how far it got. */
    public SearchProgressEntity step();
}

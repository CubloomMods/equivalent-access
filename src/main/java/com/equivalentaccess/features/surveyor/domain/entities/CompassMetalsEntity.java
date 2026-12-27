package com.equivalentaccess.features.surveyor.domain.entities;

import com.equivalentaccess.core.constants.Constants;

/** The shares of a group, in percent, that earn copper and silver. Gold always means all of it. */
public record CompassMetalsEntity(int copper, int silver) {
    /** The shares a file that says nothing gets. */
    public static final CompassMetalsEntity DEFAULT =
            new CompassMetalsEntity(
                    Constants.Compass.DEFAULT_COPPER, Constants.Compass.DEFAULT_SILVER);
}

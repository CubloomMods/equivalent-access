package com.equivalentaccess.features.surveyor.domain.repositories;

import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import java.util.Optional;

/** The compasses one player bought, and what each last found. */
public interface OwnedCompassRepository {
    /** Whether the player bought the compass of this place. */
    public boolean owns(String place);

    /** Records that the player bought it. */
    public void add(String place);

    /** What it found last, empty before its first search. */
    public Optional<FoundSpotEntity> lastFound(String place);

    /** Records what it found. */
    public void remember(String place, FoundSpotEntity spot);
}

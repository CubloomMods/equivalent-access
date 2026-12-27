package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.repositories.FavouritePlacesRepository;
import java.util.Optional;

/** Which place is marked or unmarked, and by whom. */
public record ToggleFavouriteParams(
        Optional<PlaceEntity> place, FavouritePlacesRepository favourites) {}

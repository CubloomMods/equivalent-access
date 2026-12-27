package com.equivalentaccess.features.surveyor.domain.repositories;

/** The places one player marked as favourites. */
public interface FavouritePlacesRepository {
    /** Whether the player marked it. */
    public boolean isFavourite(String place);

    /** Marks it, or unmarks it when it was marked. */
    public void toggle(String place);
}

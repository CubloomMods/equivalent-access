package com.equivalentaccess.features.surveyor.domain.calculators;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import com.equivalentaccess.features.surveyor.domain.entities.ListedPlaceEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.CompassInventoryGateway;
import com.equivalentaccess.features.surveyor.domain.repositories.FavouritePlacesRepository;
import com.equivalentaccess.features.surveyor.domain.repositories.OwnedCompassRepository;
import java.util.List;
import java.util.function.Predicate;

/** Works out what one player is shown of the listed places. */
public final class CompassRowsCalculator {
    /** No instances: only static members. */
    private CompassRowsCalculator() {}

    /** A row for each place, saying whether it is for sale, stored or carried. */
    public static List<CompassRowEntity> rows(
            List<ListedPlaceEntity> places,
            OwnedCompassRepository owned,
            CompassInventoryGateway inventory,
            FavouritePlacesRepository favourites,
            Predicate<String> unlearned,
            Predicate<String> creature,
            Predicate<String> item) {
        return places.stream()
                .map(listed ->
                        new CompassRowEntity(
                                listed.place().id(),
                                listed.place().name(),
                                listed.place().price(),
                                listed.category(),
                                listed.mod(),
                                listed.dimensions(),
                                standing(listed.place().id(), owned, inventory),
                                favourites.isFavourite(listed.place().id()),
                                listed.place().look(),
                                listed.place().facts().keeping(creature, item),
                                listed.place().facts().loot().stream()
                                        .filter(item.and(unlearned))
                                        .toList()))
                .toList();
    }

    /** Where the player stands with one place. */
    private static Enums.CompassStanding standing(
            String id, OwnedCompassRepository owned, CompassInventoryGateway inventory) {
        if (!owned.owns(id)) return Enums.CompassStanding.FOR_SALE;
        return inventory.carries(id) ? Enums.CompassStanding.CARRIED : Enums.CompassStanding.STORED;
    }
}

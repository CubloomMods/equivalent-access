package com.equivalentaccess.features.surveyor.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.domain.entities.ListedPlaceEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceFactsEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.CompassInventoryGateway;
import com.equivalentaccess.features.surveyor.domain.repositories.FavouritePlacesRepository;
import com.equivalentaccess.features.surveyor.domain.repositories.OwnedCompassRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CompassRowsCalculator}. */
class CompassRowsCalculatorTest {
    /** Owns every place but "new". */
    private final OwnedCompassRepository owned =
            new OwnedCompassRepository() {
                /** All but one. */
                @Override
                public boolean owns(String place) {
                    return !place.equals("new");
                }

                /** Nothing to add. */
                @Override
                public void add(String place) {}

                /** Nothing found. */
                @Override
                public Optional<FoundSpotEntity> lastFound(String place) {
                    return Optional.empty();
                }

                /** Nothing kept. */
                @Override
                public void remember(String place, FoundSpotEntity spot) {}
            };

    /** Carries only "held". */
    private final CompassInventoryGateway inventory =
            new CompassInventoryGateway() {
                /** Only one. */
                @Override
                public boolean carries(String place) {
                    return place.equals("held");
                }

                /** Not used. */
                @Override
                public boolean give(String place) {
                    return false;
                }

                /** Not used. */
                @Override
                public void take(String place) {}
            };

    /** Only "kept" is a favourite. */
    private final FavouritePlacesRepository favourites =
            new FavouritePlacesRepository() {
                /** Only one. */
                @Override
                public boolean isFavourite(String place) {
                    return place.equals("kept");
                }

                /** Not used. */
                @Override
                public void toggle(String place) {}
            };

    /** A listed place of this id. */
    private static ListedPlaceEntity listed(String id) {
        PlaceEntity place =
                new PlaceEntity(
                        id,
                        List.of("m:a"),
                        Optional.empty(),
                        7,
                        Optional.empty(),
                        id,
                        new PlaceFactsEntity(
                                Optional.empty(),
                                List.of(),
                                List.of("m:old", "m:new", "m:gone"),
                                List.of(),
                                Optional.empty()));
        return new ListedPlaceEntity(place, "m", List.of("x:over"), "ruins");
    }

    /** Cases for {@code rows()}. */
    @Nested
    @DisplayName("Method rows() behaves correctly")
    class Rows {
        /** Each place says whether it is for sale, stored or carried. */
        @Test
        void rowsSaysWhereThePlayerStandsWithEachPlace() {
            List<CompassRowEntity> rows =
                    CompassRowsCalculator.rows(
                            List.of(listed("new"), listed("kept"), listed("held")),
                            owned,
                            inventory,
                            favourites,
                            item -> item.equals("m:new"),
                            creature -> true,
                            item -> !item.equals("m:gone"));

            assertEquals(
                    List.of(
                            Enums.CompassStanding.FOR_SALE,
                            Enums.CompassStanding.STORED,
                            Enums.CompassStanding.CARRIED),
                    rows.stream().map(CompassRowEntity::standing).toList());
            assertEquals(7, rows.get(0).price());
            assertEquals(List.of("m:new"), rows.get(0).toLearn());
            assertEquals(List.of("m:old", "m:new"), rows.get(0).facts().loot());
            assertEquals(
                    List.of(false, true, false),
                    rows.stream().map(CompassRowEntity::favourite).toList());
        }
    }
}

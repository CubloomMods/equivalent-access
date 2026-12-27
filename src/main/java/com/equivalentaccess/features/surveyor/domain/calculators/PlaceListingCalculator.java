package com.equivalentaccess.features.surveyor.domain.calculators;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.domain.entities.CommandFinderEntity;
import com.equivalentaccess.features.surveyor.domain.entities.CompassCatalogEntity;
import com.equivalentaccess.features.surveyor.domain.entities.ListedPlaceEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.StructureInfoGateway;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Works out where each place of the catalog is listed. */
public final class PlaceListingCalculator {
    /** No instances: only static members. */
    private PlaceListingCalculator() {}

    /** The places the game has a structure for, in the pack's order. */
    public static List<ListedPlaceEntity> list(
            CompassCatalogEntity catalog, StructureInfoGateway game) {
        List<ListedPlaceEntity> out = new ArrayList<>();
        for (PlaceEntity place : catalog.places()) {
            if (place.finder().isPresent()) {
                commanded(place, place.finder().get(), game).ifPresent(out::add);
                continue;
            }
            List<String> present = place.structures().stream().filter(game::exists).toList();
            if (present.isEmpty()) continue;
            out.add(
                    new ListedPlaceEntity(
                            place,
                            modOf(present.get(0)),
                            dimensions(place, present, game),
                            category(place, present, game)));
        }
        return List.copyOf(out);
    }

    /** A place a command finds, while the game has that command. */
    private static Optional<ListedPlaceEntity> commanded(
            PlaceEntity place, CommandFinderEntity finder, StructureInfoGateway game) {
        if (!game.hasCommand(finder.command())) return Optional.empty();
        return Optional.of(
                new ListedPlaceEntity(
                        place,
                        modOf(place.id()),
                        place.dimensions(),
                        place.category().orElse(Constants.Compass.OTHER_CATEGORY)));
    }

    /** The namespace of an id. */
    private static String modOf(String id) {
        int colon = id.indexOf(':');
        return colon < 0 ? Constants.Compass.VANILLA : id.substring(0, colon);
    }

    /** The pack's dimensions, else every one any of the structures can spawn in. */
    private static List<String> dimensions(
            PlaceEntity place, List<String> structures, StructureInfoGateway game) {
        if (!place.dimensions().isEmpty()) return place.dimensions();
        Set<String> out = new LinkedHashSet<>();
        structures.forEach(each -> out.addAll(game.dimensionsOf(each)));
        return List.copyOf(out);
    }

    /** The pack's category, else a structure tag's, else "other". */
    private static String category(
            PlaceEntity place, List<String> structures, StructureInfoGateway game) {
        return place.category()
                .or(() ->
                        structures.stream()
                                .map(game::categoryOf)
                                .flatMap(Optional::stream)
                                .filter(Objects::nonNull)
                                .findFirst())
                .orElse(Constants.Compass.OTHER_CATEGORY);
    }
}

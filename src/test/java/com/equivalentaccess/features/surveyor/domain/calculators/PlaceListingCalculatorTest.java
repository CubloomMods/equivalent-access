package com.equivalentaccess.features.surveyor.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.surveyor.domain.entities.CommandFinderEntity;
import com.equivalentaccess.features.surveyor.domain.entities.CompassCatalogEntity;
import com.equivalentaccess.features.surveyor.domain.entities.ListedPlaceEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceFactsEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.StructureInfoGateway;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PlaceListingCalculator}. */
class PlaceListingCalculatorTest {
    /** The dimensions of each structure the game has. */
    private final Map<String, List<String>> dimensions =
            Map.of("m:a", List.of("x:over"), "m:b", List.of("x:over", "x:nether"));

    /** The category tag of each structure that has one. */
    private final Map<String, String> tags = Map.of("m:b", "ruins");

    /** A game holding the structures above. */
    private final StructureInfoGateway game =
            new StructureInfoGateway() {
                /** Only "here" is a command. */
                @Override
                public boolean hasCommand(String command) {
                    return command.startsWith("here");
                }

                /** Whether it has dimensions listed. */
                @Override
                public boolean exists(String structure) {
                    return dimensions.containsKey(structure);
                }

                /** The listed ones. */
                @Override
                public List<String> dimensionsOf(String structure) {
                    return dimensions.get(structure);
                }

                /** The listed tag. */
                @Override
                public Optional<String> categoryOf(String structure) {
                    return Optional.ofNullable(tags.get(structure));
                }
            };

    /** Lists one place of these structures with this category. */
    private List<ListedPlaceEntity> list(Optional<String> category, String... structures) {
        PlaceEntity place =
                new PlaceEntity("p", List.of(structures), Optional.empty(), 1, category, "p");
        return PlaceListingCalculator.list(new CompassCatalogEntity(List.of(place), 10, 60), game);
    }

    /** A place of one structure, named after it. */
    private static PlaceEntity sold(String structure) {
        return new PlaceEntity(
                structure, List.of(structure), Optional.empty(), 1, Optional.empty(), structure);
    }

    /** Lists a place this command finds, set to these dimensions. */
    private List<ListedPlaceEntity> commanded(String command, String... dimensions) {
        PlaceEntity place =
                new PlaceEntity(
                        "s:church",
                        List.of(),
                        Optional.empty(),
                        1,
                        Optional.empty(),
                        "church",
                        PlaceFactsEntity.NONE,
                        Optional.of(new CommandFinderEntity(command, "s:locate")),
                        List.of(dimensions));
        return PlaceListingCalculator.list(new CompassCatalogEntity(List.of(place), 10, 60), game);
    }

    /** Cases for {@code list()}. */
    @Nested
    @DisplayName("Method list() behaves correctly")
    class Listing {
        /** A command place shows only while its command exists. */
        @Test
        void listTakesACommandPlaceWhileItsCommandExists() {
            assertEquals(1, commanded("here now").size());
            assertEquals(List.of(), commanded("gone now"));
        }

        /** The game cannot say where a command finds, so nothing is guessed. */
        @Test
        void listPutsACommandPlaceUnderNoDimensionUnlessThePackNamesOne() {
            assertEquals(List.of(), commanded("here now").get(0).dimensions());
            assertEquals(
                    List.of("x:nether"), commanded("here now", "x:nether").get(0).dimensions());
        }

        /** The pack's word wins over the biomes. */
        @Test
        void listTakesThePacksDimensionsOverTheStructures() {
            PlaceEntity place =
                    new PlaceEntity(
                            "p",
                            List.of("m:a"),
                            Optional.empty(),
                            1,
                            Optional.empty(),
                            "p",
                            PlaceFactsEntity.NONE,
                            Optional.empty(),
                            List.of("x:moon"));

            ListedPlaceEntity listed =
                    PlaceListingCalculator.list(
                                    new CompassCatalogEntity(List.of(place), 10, 60), game)
                            .get(0);

            assertEquals(List.of("x:moon"), listed.dimensions());
        }

        /** A place of a mod that is not installed is not sold. */
        @Test
        void listLeavesOutAPlaceWithNoStructureInTheGame() {
            assertEquals(List.of(), list(Optional.empty(), "gone:a"));
        }

        /** Merged variants are listed wherever any of them spawns. */
        @Test
        void listJoinsTheDimensionsOfEveryStructure() {
            ListedPlaceEntity listed = list(Optional.empty(), "m:a", "m:b").get(0);

            assertEquals(List.of("x:over", "x:nether"), listed.dimensions());
            assertEquals("m", listed.mod());
        }

        /** The pack's word wins over a tag. */
        @Test
        void listPrefersThePacksCategory() {
            assertEquals("mine", list(Optional.of("mine"), "m:b").get(0).category());
        }

        /** A tag sorts what the pack did not. */
        @Test
        void listTakesTheCategoryOfAStructureTag() {
            assertEquals("ruins", list(Optional.empty(), "m:a", "m:b").get(0).category());
        }

        /** Nothing is left without a category. */
        @Test
        void listPutsAnUnsortedPlaceUnderOther() {
            assertEquals("other", list(Optional.empty(), "m:a").get(0).category());
        }

        /** A missing variant does not decide the mod a place is listed under. */
        @Test
        void listTakesTheModFromAStructureTheGameHas() {
            assertEquals("m", list(Optional.empty(), "gone:a", "m:a").get(0).mod());
        }

        /** The page keeps the order of the pack's file. */
        @Test
        void listKeepsTheOrderOfTheCatalog() {
            CompassCatalogEntity catalog =
                    new CompassCatalogEntity(
                            List.of(sold("m:b"), sold("gone:x"), sold("m:a")), 10, 60);

            assertEquals(
                    List.of("m:b", "m:a"),
                    PlaceListingCalculator.list(catalog, game).stream()
                            .map(listed -> listed.place().id())
                            .toList());
        }
    }
}

package com.equivalentaccess.features.surveyor.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.domain.entities.CommandFinderEntity;
import com.equivalentaccess.features.surveyor.domain.entities.CompassCatalogEntity;
import com.equivalentaccess.features.surveyor.domain.entities.CompassIconsEntity;
import com.equivalentaccess.features.surveyor.domain.entities.CompassMetalsEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceFactsEntity;
import com.equivalentaccess.shared.config.datasources.DefaultFilesDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CompassCatalogModel}. */
class CompassCatalogModelTest {
    /** The text of the file a new config folder gets under this name. */
    private static String shipped(String name) throws ConfigException {
        return DefaultFilesDataSource.shipped(
                        Constants.Config.SHIPPED_DEFAULTS_ROOT, java.util.List.of(name))
                .get(name);
    }

    /** The catalog this text defines. */
    private static CompassCatalogEntity read(String json) {
        return CompassCatalogModel.fromJson(JsonParser.parseString(json).getAsJsonObject())
                .toEntity();
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** A short entry needs only its structure. */
        @Test
        void fromJsonFillsInWhatAPlaceLeavesOut() {
            PlaceEntity place = read("{'places':[{'structure':'m:tower'}]}").places().get(0);

            assertEquals(
                    new PlaceEntity(
                            "m:tower",
                            List.of("m:tower"),
                            Optional.empty(),
                            0,
                            Optional.empty(),
                            "tower",
                            PlaceFactsEntity.NONE),
                    place);
        }

        /** One bad entry must not lose the others. */
        @Test
        void fromJsonSkipsBadAndRepeatedPlaces() {
            String json =
                    "{'places':[{},{'structures':['m:a','m:b']},{'structure':'m:a'},"
                            + "{'structure':'m:a','price':9}]}";

            assertEquals(1, read(json).places().size());
            assertEquals(0, read(json).places().get(0).price());
        }

        /** A price or reach below the least is raised to it. */
        @Test
        void fromJsonKeepsNumbersInRange() {
            CompassCatalogEntity catalog =
                    read("{'searchRings':0,'places':[{'structure':'m:a','price':-5}]}");

            assertEquals(1, catalog.searchRings());
            assertEquals(0, catalog.places().get(0).price());
        }

        /** A file without a reach or places still reads. */
        @Test
        void fromJsonUsesTheDefaultReachForAnEmptyFile() {
            CompassCatalogEntity catalog = read("{}");

            assertEquals(Constants.Compass.DEFAULT_RINGS, catalog.searchRings());
            assertEquals(List.of(), catalog.places());
        }

        /** A page shows what the pack says, within its room. */
        @Test
        void fromJsonReadsTheFactsOfAPlace() {
            String json =
                    "{'places':[{'structure':'m:a','danger':9,'description':'d',"
                            + "'residents':['m:r','Bad Id'],"
                            + "'loot':['m:1','m:2','m:3','m:4','m:5','m:6','m:7'],"
                            + "'only':['m:1']}]}";

            PlaceFactsEntity facts = read(json).places().get(0).facts();

            assertEquals(Optional.of(Constants.Compass.MOST_DANGER), facts.danger());
            assertEquals(List.of("m:r"), facts.residents());
            assertEquals(Constants.Compass.MOST_SHOWN, facts.loot().size());
            assertEquals(List.of("m:1"), facts.only());
            assertEquals(Optional.of("d"), facts.description());
        }

        /** A command place needs an id and where the command answers. */
        @Test
        void fromJsonReadsAPlaceACommandFinds() {
            String json =
                    "{'places':[{'command':'a','result':'m:r'},{'id':'m:x','command':'a'},"
                            + "{'id':'m:y','command':'find y','result':'m:r'}]}";

            List<PlaceEntity> places = read(json).places();

            assertEquals(1, places.size());
            assertEquals(
                    Optional.of(new CommandFinderEntity("find y", "m:r")), places.get(0).finder());
        }

        /** Every named dimension is kept, and a stray one costs only itself. */
        @Test
        void fromJsonReadsTheDimensionsOfAPlace() {
            String json =
                    "{'places':[{'structure':'m:a','dimensions':['m:1','m:2','m:3','m:4',"
                            + "'m:5','m:6','m:7','Bad Id',null]}]}";

            assertEquals(7, read(json).places().get(0).dimensions().size());
        }

        /** A place keeps its dimensions on the way to the game, and has none when it names none. */
        @Test
        void fromJsonCarriesDimensionsToThePlace() {
            String json =
                    "{'places':[{'structure':'m:a','dimensions':['m:d']},{'structure':'m:b'}]}";

            List<PlaceEntity> places = read(json).places();

            assertEquals(List.of("m:d"), places.get(0).dimensions());
            assertEquals(List.of(), places.get(1).dimensions());
        }

        /** Icons are item ids by source and dimension; anything else is left out. */
        @Test
        void fromJsonReadsTheIconsOfSourcesAndDimensions() {
            String json =
                    "{'icons':{'sources':{'steadings':'m:bell','other':'Bad Id','x':{}},"
                            + "'dimensions':{'m:moon':'m:stone','m:sun':null,'m:sky':4}}}";

            CompassIconsEntity icons = read(json).icons();

            assertEquals(Map.of("steadings", "m:bell"), icons.sources());
            assertEquals(Map.of("m:moon", "m:stone"), icons.dimensions());
        }

        /** A file without icons, or with a stray one, has none of its own. */
        @Test
        void fromJsonHasNoIconsWhenTheFileNamesNone() {
            assertEquals(CompassIconsEntity.NONE, read("{}").icons());
            assertEquals(CompassIconsEntity.NONE, read("{'icons':3}").icons());
        }

        /** Shares are percentages; a missing or stray one is the default. */
        @Test
        void fromJsonReadsTheSharesOfTheMetals() {
            assertEquals(CompassMetalsEntity.DEFAULT, read("{}").metals());
            assertEquals(CompassMetalsEntity.DEFAULT, read("{'metals':3}").metals());
            assertEquals(
                    new CompassMetalsEntity(1, 100),
                    read("{'metals':{'copper':-4,'silver':500}}").metals());
            assertEquals(
                    new CompassMetalsEntity(100, 1),
                    read("{'metals':{'copper':5000000000,'silver':0}}").metals());
            assertEquals(
                    new CompassMetalsEntity(40, 60),
                    read("{'metals':{'copper':40,'silver':'much'}}").metals());
        }

        /** A null or a stray value costs only itself, and a command may carry a slash. */
        @Test
        void fromJsonForgivesNullsStraysAndASlash() {
            String json =
                    "{'places':[{'structure':'m:a','name':null,'danger':null,"
                            + "'loot':[{},null,'m:1']},"
                            + "{'id':'m:x','command':' /find x','result':'m:r'}]}";

            List<PlaceEntity> places = read(json).places();

            assertEquals(List.of("m:1"), places.get(0).facts().loot());
            assertEquals(Optional.empty(), places.get(0).facts().danger());
            assertEquals("find x", places.get(1).finder().orElseThrow().command());
        }

        /** The example a fresh install gets must read in full. */
        @Test
        void fromJsonReadsEveryPlaceOfTheSample() throws ConfigException {
            assertEquals(26, read(shipped("compasses/places.json")).places().size());
        }
    }
}

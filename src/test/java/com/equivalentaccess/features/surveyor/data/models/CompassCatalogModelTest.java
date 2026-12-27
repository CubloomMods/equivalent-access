package com.equivalentaccess.features.surveyor.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.domain.entities.CompassCatalogEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CompassCatalogModel}. */
class CompassCatalogModelTest {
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
                            "tower"),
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
                    read("{'searchRadiusChunks':0,'places':[{'structure':'m:a','price':-5}]}");

            assertEquals(1, catalog.searchRadiusChunks());
            assertEquals(0, catalog.places().get(0).price());
        }

        /** A file without a reach or places still reads. */
        @Test
        void fromJsonUsesTheDefaultReachForAnEmptyFile() {
            CompassCatalogEntity catalog = read("{}");

            assertEquals(Constants.Compass.DEFAULT_RADIUS_CHUNKS, catalog.searchRadiusChunks());
            assertEquals(List.of(), catalog.places());
        }

        /** The example a fresh install gets must read in full. */
        @Test
        void fromJsonReadsEveryPlaceOfTheSample() {
            assertEquals(26, read(Constants.Compass.SAMPLE).places().size());
        }
    }
}

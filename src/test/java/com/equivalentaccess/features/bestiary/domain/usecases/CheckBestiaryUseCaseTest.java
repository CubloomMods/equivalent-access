package com.equivalentaccess.features.bestiary.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.bestiary.domain.entities.ConfigReportEntity;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CheckBestiaryUseCase}. */
class CheckBestiaryUseCaseTest {
    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Wrong settings, creatures and items are each named with their file. */
        @Test
        void executeNamesEveryProblemWithItsFile() {
            ConfigReportEntity report =
                    new ConfigReportEntity(
                            "bestiary/creatures/m/x.json",
                            Optional.of("m:x"),
                            List.of("unknown setting 'prise'"),
                            List.of("m:good", "m:bad"));

            List<String> lines =
                    new CheckBestiaryUseCase()
                            .execute(
                                    new CheckBestiaryParams(
                                            List.of(report), id -> false, "m:good"::equals));

            assertEquals(
                    List.of(
                            "bestiary/creatures/m/x.json: unknown setting 'prise'",
                            "bestiary/creatures/m/x.json: no creature is called m:x",
                            "bestiary/creatures/m/x.json: no item is called m:bad"),
                    lines);
        }
    }
}

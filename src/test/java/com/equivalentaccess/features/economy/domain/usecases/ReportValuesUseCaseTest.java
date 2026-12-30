package com.equivalentaccess.features.economy.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.domain.entities.FixedValuesEntity;
import com.equivalentaccess.features.economy.domain.entities.ItemValueEntity;
import com.equivalentaccess.features.economy.domain.entities.TableRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOriginEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import com.equivalentaccess.features.economy.domain.services.PriceListService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ReportValuesUseCase}. */
class ReportValuesUseCaseTest {
    /** The lines the last report saved. */
    private final List<String> saved = new ArrayList<>();

    /** A gem with a value, a rock set to 0 and dust with neither. */
    private final PriceListService prices =
            new PriceListService(
                    new FixedValuesEntity(
                            Map.of(
                                    "a:gem",
                                    item(
                                            "a:gem",
                                            Optional.of(AmountEntity.of(5)),
                                            Enums.ValueOrigin.BUILT_IN),
                                    "a:rock",
                                    item("a:rock", Optional.empty(), Enums.ValueOrigin.REMOVED))),
                    () -> new EconomySettingsEntity(100, 75));

    /** One item of the test's values. */
    private static ItemValueEntity item(
            String id, Optional<AmountEntity> value, Enums.ValueOrigin origin) {
        return new ItemValueEntity(
                value, Optional.of(id), Optional.of(new ValueOriginEntity(origin, List.of())));
    }

    /** The report of the three items, saved or not. */
    private ReportValuesResult report(boolean writable) {
        return new ReportValuesUseCase(
                        prices,
                        (name, lines) -> {
                            saved.addAll(lines);
                            return writable ? Optional.of(name + ".tsv") : Optional.empty();
                        })
                .execute(new ReportValuesParams("a", List.of("a:rock", "a:gem", "a:dust")));
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Each item is counted once and written in name order. */
        @Test
        void executeCountsAndListsEveryItem() {
            ReportValuesResult result = report(true);

            assertEquals(1, result.priced());
            assertEquals(1, result.removed());
            assertEquals(List.of("a:dust"), result.missing());
            assertEquals(Optional.of("a.tsv"), result.file());
            assertEquals(
                    List.of(
                            "item\tvalue\tsource\tselling teaches",
                            "a:dust\t\tnone\ta:dust",
                            "a:gem\t5\tbuilt in\ta:gem",
                            "a:rock\t\tremoved\ta:rock"),
                    saved);
        }

        /** An item priced only by its variants is not missing, also when its value is 0. */
        @Test
        void executeCountsItemsPricedByVariantApart() {
            ValueRuleEntity rule =
                    new TableRuleEntity(
                            new DataKeyEntity("a:spell", Optional.empty()),
                            Map.of("fire", AmountEntity.of(9)));
            PriceListService variants =
                    new PriceListService(
                            new FixedValuesEntity(
                                    Map.of(
                                            "a:tome",
                                            new ItemValueEntity(
                                                    Optional.empty(),
                                                    Optional.of("a:tome"),
                                                    Optional.empty(),
                                                    List.of(rule)),
                                            "a:scroll",
                                            new ItemValueEntity(
                                                    Optional.empty(),
                                                    Optional.of("a:scroll"),
                                                    Optional.of(
                                                            new ValueOriginEntity(
                                                                    Enums.ValueOrigin.REMOVED,
                                                                    List.of())),
                                                    List.of(rule)))),
                            () -> new EconomySettingsEntity(100, 75));

            ReportValuesResult result =
                    new ReportValuesUseCase(
                                    variants,
                                    (name, lines) -> {
                                        saved.addAll(lines);
                                        return Optional.of(name);
                                    })
                            .execute(new ReportValuesParams("a", List.of("a:tome", "a:scroll")));

            assertEquals(2, result.variants());
            assertEquals(0, result.removed());
            assertEquals(List.of(), result.missing());
            assertEquals("a:tome\t\tvariants\ta:tome", saved.get(2));
        }

        /** A list that cannot be written is still counted. */
        @Test
        void executeSaysWhenTheListWasNotWritten() {
            ReportValuesResult result = report(false);

            assertEquals(Optional.empty(), result.file());
            assertEquals(1, result.priced());
        }
    }
}

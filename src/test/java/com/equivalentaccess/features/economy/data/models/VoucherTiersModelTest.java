package com.equivalentaccess.features.economy.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.config.datasources.JsonResourceDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link VoucherTiersModel}. */
class VoucherTiersModelTest {
    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** The shipped tiers are the five the items are made of, lowest first. */
        @Test
        void fromJsonReadsTheShippedTiersInOrder() throws ConfigException {
            List<Map.Entry<String, Long>> tiers =
                    new JsonResourceDataSource<>(
                                    Constants.Value.VOUCHERS, VoucherTiersModel::fromJson)
                            .read()
                            .tiers();

            assertEquals(
                    List.of(
                            Map.entry("bronze", 1_000L),
                            Map.entry("silver", 10_000L),
                            Map.entry("gold", 100_000L),
                            Map.entry("platinum", 1_000_000L),
                            Map.entry("diamond", 10_000_000L)),
                    tiers);
        }
    }
}

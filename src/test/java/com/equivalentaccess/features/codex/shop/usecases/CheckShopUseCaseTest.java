package com.equivalentaccess.features.codex.shop.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.codex.shop.domain.FixedPrice;
import com.equivalentaccess.features.codex.shop.domain.Shop;
import com.equivalentaccess.features.codex.shop.domain.ShopEntry;
import com.equivalentaccess.features.codex.shop.domain.ShopInspector;
import com.equivalentaccess.features.codex.shop.domain.ShopRepository;
import com.equivalentaccess.features.economy.condition.domain.entities.RequirementEntity;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CheckShopUseCase}. */
class CheckShopUseCaseTest {
    /** A shop entry with these settings. */
    private static ShopEntry entry(
            String id,
            long price,
            int limit,
            List<String> commands,
            List<RequirementEntity> requires,
            List<RequirementEntity> verify) {
        return new ShopEntry(
                id,
                Optional.of("c"),
                Optional.of(id),
                Optional.empty(),
                new FixedPrice(price),
                "{}",
                requires,
                limit,
                commands,
                List.of(),
                verify);
    }

    /** A repository holding one shop of these entries. */
    private static ShopRepository shops(ShopEntry... entries) {
        Shop shop = new Shop("s", "S", "i", 1, Map.of(), List.of(), List.of(entries));
        return () -> List.of(shop);
    }

    /** An inspector that finds no stack and no command. */
    private final ShopInspector inspector =
            new ShopInspector() {
                /** No stack resolves. */
                @Override
                public boolean stackResolves(String stackJson) {
                    return false;
                }

                /** Only "good" parses. */
                @Override
                public boolean commandParses(String command) {
                    return command.equals("good");
                }

                /** One invalid fact. */
                @Override
                public List<String> invalidFacts(Map<String, String> facts) {
                    return List.of("water");
                }
            };

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Pack makers need every kind of problem at once. */
        @Test
        void executeReportsStacksCommandsAndFacts() {
            ShopEntry entry = entry("e", 1, 0, List.of("good", "bad"), List.of(), List.of());

            CheckShopReport report =
                    new CheckShopUseCase(shops(entry))
                            .execute(new CheckShopParams("s", inspector))
                            .orElseThrow();

            assertEquals(1, report.total());
            assertEquals(List.of("e", "cmd:e", "fact:water"), report.problems());
        }

        /** A mistyped shop id is not an empty shop. */
        @Test
        void executeReturnsNothingForAnUnknownShop() {
            assertEquals(
                    Optional.empty(),
                    new CheckShopUseCase(shops()).execute(new CheckShopParams("other", inspector)));
        }
    }
}

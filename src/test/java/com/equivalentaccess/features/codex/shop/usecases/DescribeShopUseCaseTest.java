package com.equivalentaccess.features.codex.shop.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.codex.shop.domain.FixedPrice;
import com.equivalentaccess.features.codex.shop.domain.Goods;
import com.equivalentaccess.features.codex.shop.domain.PurchaseRecords;
import com.equivalentaccess.features.codex.shop.domain.Shop;
import com.equivalentaccess.features.codex.shop.domain.ShopEntry;
import com.equivalentaccess.features.codex.shop.domain.ShopRepository;
import com.equivalentaccess.features.economy.condition.domain.entities.NoFacts;
import com.equivalentaccess.features.economy.condition.domain.entities.RequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.StatRequirementEntity;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link DescribeShopUseCase}. */
class DescribeShopUseCaseTest {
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

    /** Everything was bought once. */
    private final PurchaseRecords boughtOnce =
            new PurchaseRecords() {
                /** The count kept. */
                @Override
                public int bought(String shopId, String entryId) {
                    return 1;
                }

                /** Counts a purchase. */
                @Override
                public void record(String shopId, String entryId) {}
            };

    /** Goods that only know some entries. */
    private final Goods onlyKnown =
            new Goods() {
                /** As the test sets it. */
                @Override
                public boolean exists(ShopEntry entry) {
                    return !entry.id().equals("broken");
                }

                /** Records what was given. */
                @Override
                public void give(ShopEntry entry) {}
            };

    /** What a player sees of the shop. */
    private Optional<ShopView> describe(String shopId, ShopEntry... entries) {
        return new DescribeShopUseCase(shops(entries))
                .execute(new DescribeShopParams(shopId, s -> new NoFacts(), boughtOnce, onlyKnown));
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** The screen shows exactly what the server worked out. */
        @Test
        void executeDescribesPriceLockAndOwnership() {
            ShopEntry entry =
                    entry(
                            "e",
                            5,
                            1,
                            List.of(),
                            List.of(new StatRequirementEntity("coins", 11)),
                            List.of());

            ShopRow row = describe("s", entry).orElseThrow().rows().get(0);

            assertEquals(5, row.price());
            assertEquals("Reach 11 coins to unlock", row.lock().orElse(""));
            assertEquals("11coins", row.lockBrief().orElse(""));
            assertEquals(1, row.bought());
            assertTrue(row.owned());
        }

        /** A broken entry must not break the tab. */
        @Test
        void executeLeavesOutEntriesWhoseStackDoesNotExist() {
            ShopEntry broken = entry("broken", 1, 0, List.of(), List.of(), List.of());

            assertTrue(describe("s", broken).orElseThrow().rows().isEmpty());
        }

        /** A mistyped shop id is not an empty shop. */
        @Test
        void executeReturnsNothingForAnUnknownShop() {
            assertEquals(Optional.empty(), describe("other"));
        }
    }
}

package com.equivalentaccess.features.shop.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.condition.domain.FactSource;
import com.equivalentaccess.features.condition.domain.Requirement;
import com.equivalentaccess.features.condition.domain.StatRequirement;
import com.equivalentaccess.features.shop.domain.FixedPrice;
import com.equivalentaccess.features.shop.domain.Goods;
import com.equivalentaccess.features.shop.domain.PurchaseRecords;
import com.equivalentaccess.features.shop.domain.Shop;
import com.equivalentaccess.features.shop.domain.ShopEntry;
import com.equivalentaccess.features.shop.domain.ShopRepository;
import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link DescribeShopUseCase}. */
class DescribeShopUseCaseTest {
    private static ShopEntry entry(
            String id,
            long price,
            int limit,
            List<String> commands,
            List<Requirement> requires,
            List<Requirement> verify) {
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

    private static ShopRepository shops(ShopEntry... entries) {
        Shop shop = new Shop("s", "S", "i", 1, Map.of(), List.of(), List.of(entries));
        return () -> List.of(shop);
    }

    private static final class NoFacts implements FactSource {
        /** Test double: the number kept for the fact, if any. */
        @Override
        public java.util.OptionalDouble number(String factId) {
            return java.util.OptionalDouble.empty();
        }

        /** Test double: the strings kept for the fact. */
        @Override
        public Set<String> values(String factId) {
            return Set.of();
        }

        /** Test double: the statistic kept, 0 when not set. */
        @Override
        public BigInteger stat(String stat) {
            return BigInteger.TEN;
        }

        /** Test double wording of a statistic. */
        @Override
        public String describeStat(String stat, long value) {
            return value + " " + stat;
        }

        /** Test double wording of a statistic. */
        @Override
        public String describeStatBrief(String stat, long value) {
            return value + stat;
        }
    }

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
                            List.of(new StatRequirement("coins", 11)),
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

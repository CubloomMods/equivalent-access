package com.equivalentaccess.features.trade.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SoldAsTest {
    @Nested
    @DisplayName("Method itemId() behaves correctly")
    class ItemId {
        @Test
        void itemIdOfAnyPotionIsTheGlassBottle() {
            assertEquals("minecraft:glass_bottle", SoldAs.itemId("minecraft:potion"));
            assertEquals("minecraft:glass_bottle", SoldAs.itemId("minecraft:splash_potion"));
            assertEquals("minecraft:glass_bottle", SoldAs.itemId("minecraft:lingering_potion"));
        }

        @Test
        void itemIdOfATippedArrowAndAnEnchantedBookIsTheirBase() {
            assertEquals("minecraft:arrow", SoldAs.itemId("minecraft:tipped_arrow"));
            assertEquals("minecraft:book", SoldAs.itemId("minecraft:enchanted_book"));
        }

        @Test
        void itemIdOfAnyOtherItemIsItsOwn() {
            assertEquals("minecraft:diamond", SoldAs.itemId("minecraft:diamond"));
        }
    }
}

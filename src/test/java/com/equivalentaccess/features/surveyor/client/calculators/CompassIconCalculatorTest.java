package com.equivalentaccess.features.surveyor.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.domain.entities.CompassIconsEntity;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CompassIconCalculator}. */
class CompassIconCalculatorTest {
    /** A pack with an icon for one source and one dimension, and one that is not in the game. */
    private final CompassIconsEntity icons =
            new CompassIconsEntity(
                    Map.of("s", "m:bell", "minecraft", "m:gone"),
                    Map.of("x:moon", "m:stone", "minecraft:the_end", "m:gone"),
                    Map.of("ruins", "m:brick"));

    /** Cases for {@code source()}. */
    @Nested
    @DisplayName("Method source() behaves correctly")
    class Source {
        /** The pack's item wins, and everything has its own. */
        @Test
        void sourceTakesThePacksItem() {
            assertEquals(
                    Optional.of("m:bell"),
                    CompassIconCalculator.source(Optional.of("s"), icons, id -> true));
            assertEquals(
                    Optional.of(Constants.Compass.EVERYTHING_ICON),
                    CompassIconCalculator.source(Optional.empty(), icons, id -> true));
        }

        /** The pack's item beats the mod's own. */
        @Test
        void sourceAndDimensionPreferThePackOverTheModsOwn() {
            CompassIconsEntity own =
                    new CompassIconsEntity(
                            Map.of("minecraft", "m:bell"),
                            Map.of("minecraft:the_end", "m:stone"),
                            Map.of());

            assertEquals(
                    Optional.of("m:bell"),
                    CompassIconCalculator.source(Optional.of("minecraft"), own, id -> true));
            assertEquals(
                    "m:stone",
                    CompassIconCalculator.dimension(
                            Optional.of("minecraft:the_end"), own, id -> true));
        }

        /** An item the game lacks falls back to the mod's own, else to the letter. */
        @Test
        void sourceFallsBackToItsOwnIconOrNone() {
            assertEquals(
                    Optional.of("minecraft:grass_block"),
                    CompassIconCalculator.source(
                            Optional.of("minecraft"), icons, id -> !id.equals("m:gone")));
            assertEquals(
                    Optional.empty(),
                    CompassIconCalculator.source(Optional.of("other"), icons, id -> true));
        }
    }

    /** Cases for {@code category()}. */
    @Nested
    @DisplayName("Method category() behaves correctly")
    class Category {
        /** The pack's item wins; without it, or without that item, the mod's own stays. */
        @Test
        void categoryTakesThePacksItemElseTheModsOwn() {
            assertEquals("m:brick", CompassIconCalculator.category("ruins", icons, id -> true));
            assertEquals(
                    Constants.Compass.CATEGORY_ICON,
                    CompassIconCalculator.category("mine", icons, id -> true));
            assertEquals(
                    Constants.Compass.CATEGORY_ICONS.getOrDefault(
                            "ruins", Constants.Compass.CATEGORY_ICON),
                    CompassIconCalculator.category("ruins", icons, id -> false));
        }
    }

    /** Cases for {@code dimension()}. */
    @Nested
    @DisplayName("Method dimension() behaves correctly")
    class Dimension {
        /** The pack's item wins, and any dimension has its own. */
        @Test
        void dimensionTakesThePacksItem() {
            assertEquals(
                    "m:stone",
                    CompassIconCalculator.dimension(Optional.of("x:moon"), icons, id -> true));
            assertEquals(
                    Constants.Compass.ANYWHERE_ICON,
                    CompassIconCalculator.dimension(Optional.empty(), icons, id -> true));
        }

        /** Without a usable one a known dimension has its own, an unknown one the pearl. */
        @Test
        void dimensionFallsBackToItsOwnIconOrThePearl() {
            assertEquals(
                    "minecraft:end_stone",
                    CompassIconCalculator.dimension(
                            Optional.of("minecraft:the_end"), icons, id -> false));
            assertEquals(
                    Constants.Compass.DIMENSION_ICON,
                    CompassIconCalculator.dimension(Optional.of("x:other"), icons, id -> true));
        }
    }
}

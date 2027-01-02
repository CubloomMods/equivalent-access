package com.equivalentaccess.features.codex.domain.entities;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums.CodexRecipe;
import com.equivalentaccess.core.constants.Enums.CodexWay;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link AccessSettingsEntity}. */
class AccessSettingsEntityTest {
    /** Cases for {@code allows()}. */
    @Nested
    @DisplayName("Method allows() behaves correctly")
    class Allows {
        /** The table switch opens the table and nothing else. */
        @Test
        void allowsWithOnlyTheTableOnAllowsOnlyTheTable() {
            AccessSettingsEntity settings = new AccessSettingsEntity(true, false, false);

            assertTrue(settings.allows(CodexWay.TABLE));
            assertFalse(settings.allows(CodexWay.TABLET));
            assertFalse(settings.allows(CodexWay.KEY));
        }

        /** The tablet switch opens the tablet and nothing else. */
        @Test
        void allowsWithOnlyTheTabletOnAllowsOnlyTheTablet() {
            AccessSettingsEntity settings = new AccessSettingsEntity(false, true, false);

            assertFalse(settings.allows(CodexWay.TABLE));
            assertTrue(settings.allows(CodexWay.TABLET));
            assertFalse(settings.allows(CodexWay.KEY));
        }

        /** The key switch opens the key and nothing else. */
        @Test
        void allowsWithOnlyTheKeyOnAllowsOnlyTheKey() {
            AccessSettingsEntity settings = new AccessSettingsEntity(false, false, true);

            assertFalse(settings.allows(CodexWay.TABLE));
            assertFalse(settings.allows(CodexWay.TABLET));
            assertTrue(settings.allows(CodexWay.KEY));
        }

        /** With all three off the key works, and the table and tablet stay off. */
        @Test
        void allowsWithAllOffAllowsOnlyTheKey() {
            AccessSettingsEntity settings = new AccessSettingsEntity(false, false, false);

            assertTrue(settings.allows(CodexWay.KEY));
            assertFalse(settings.allows(CodexWay.TABLE));
            assertFalse(settings.allows(CodexWay.TABLET));
        }

        /** With the table on, a key that is off stays off. */
        @Test
        void allowsWithTheTableOnLeavesTheKeyOff() {
            AccessSettingsEntity settings = new AccessSettingsEntity(true, false, false);

            assertFalse(settings.allows(CodexWay.KEY));
        }

        /** With the tablet on, a key that is off stays off. */
        @Test
        void allowsWithTheTabletOnLeavesTheKeyOff() {
            AccessSettingsEntity settings = new AccessSettingsEntity(false, true, false);

            assertFalse(settings.allows(CodexWay.KEY));
        }

        /** With the table and tablet on, a key that is off stays off. */
        @Test
        void allowsWithBothOnLeavesTheKeyOff() {
            AccessSettingsEntity settings = new AccessSettingsEntity(true, true, false);

            assertFalse(settings.allows(CodexWay.KEY));
        }
    }

    /** Cases for {@code crafts()}. */
    @Nested
    @DisplayName("Method crafts() behaves correctly")
    class Crafts {
        /** With both on, the tablet is made from a table. */
        @Test
        void craftsWithBothOnUsesTheTableRecipes() {
            AccessSettingsEntity settings = new AccessSettingsEntity(true, true, false);

            assertTrue(settings.crafts(CodexRecipe.TABLE));
            assertTrue(settings.crafts(CodexRecipe.TABLET_FROM_TABLE));
            assertFalse(settings.crafts(CodexRecipe.TABLET_ALONE));
        }

        /** Turning the table off leaves the tablet craftable. */
        @Test
        void craftsWithTheTableOffStillMakesTheTablet() {
            AccessSettingsEntity settings = new AccessSettingsEntity(false, true, false);

            assertFalse(settings.crafts(CodexRecipe.TABLE));
            assertFalse(settings.crafts(CodexRecipe.TABLET_FROM_TABLE));
            assertTrue(settings.crafts(CodexRecipe.TABLET_ALONE));
        }

        /** With the tablet off neither of its recipes works, whatever the table. */
        @Test
        void craftsWithTheTabletOffMakesNoTablet() {
            for (boolean table : new boolean[] {true, false}) {
                AccessSettingsEntity settings = new AccessSettingsEntity(table, false, true);

                assertFalse(settings.crafts(CodexRecipe.TABLET_FROM_TABLE));
                assertFalse(settings.crafts(CodexRecipe.TABLET_ALONE));
            }
        }

        /** The key that stays on with all three off brings no recipe with it. */
        @Test
        void craftsWithAllOffMakesNothing() {
            AccessSettingsEntity settings = new AccessSettingsEntity(false, false, false);

            for (CodexRecipe recipe : CodexRecipe.values()) {
                assertFalse(settings.crafts(recipe), recipe.name());
            }
        }
    }
}

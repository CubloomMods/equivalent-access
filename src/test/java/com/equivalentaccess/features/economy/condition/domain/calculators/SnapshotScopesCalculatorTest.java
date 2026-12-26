package com.equivalentaccess.features.economy.condition.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SnapshotScopesCalculator}. */
class SnapshotScopesCalculatorTest {

    /** Cases for {@code of()}. */
    @Nested
    @DisplayName("Method of() behaves correctly")
    class OfCalls {
        /** Paths inside the attachments key need only the attachments. */
        @Test
        void ofReturnsAttachmentsForPathsInsideTheKey() {
            assertEquals(
                    Enums.SnapshotScope.ATTACHMENTS,
                    SnapshotScopesCalculator.of(
                            List.of(
                                    "neoforge:attachments.\"mod:magic\".proficiency.water",
                                    "neoforge:attachments.\"mod:magic\".spells",
                                    "neoforge:attachments")));
        }

        /** One other path means the whole player. */
        @Test
        void ofReturnsFullForOneOtherPath() {
            assertEquals(
                    Enums.SnapshotScope.FULL,
                    SnapshotScopesCalculator.of(
                            List.of("neoforge:attachments.\"mod:a\".x", "XpLevel")));
        }

        /** A longer key that merely starts the same is not the attachments key. */
        @Test
        void ofReturnsFullForALongerKey() {
            assertEquals(
                    Enums.SnapshotScope.FULL,
                    SnapshotScopesCalculator.of(List.of("neoforge:attachmentsX.y")));
        }

        /** No paths means the default. */
        @Test
        void ofReturnsFullWithoutPaths() {
            assertEquals(Enums.SnapshotScope.FULL, SnapshotScopesCalculator.of(List.of()));
        }

        /** A selector after the key stays inside the attachments. */
        @Test
        void ofReturnsAttachmentsForASelectorAfterTheKey() {
            assertEquals(
                    Enums.SnapshotScope.ATTACHMENTS,
                    SnapshotScopesCalculator.of(
                            List.of("neoforge:attachments[0]", "neoforge:attachments{a:1}")));
        }
    }
}

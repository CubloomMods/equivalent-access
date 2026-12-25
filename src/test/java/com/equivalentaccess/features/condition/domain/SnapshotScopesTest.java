package com.equivalentaccess.features.condition.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;
import org.junit.jupiter.api.Test;

class SnapshotScopesTest {
    @Test
    void pathsInsideTheAttachmentsKeyNeedOnlyTheAttachments() {
        assertEquals(
                Enums.SnapshotScope.ATTACHMENTS,
                SnapshotScopes.of(
                        List.of(
                                "neoforge:attachments.\"mod:magic\".proficiency.water",
                                "neoforge:attachments.\"mod:magic\".spells",
                                "neoforge:attachments")));
    }

    @Test
    void oneOtherPathMeansTheWholePlayer() {
        assertEquals(
                Enums.SnapshotScope.FULL,
                SnapshotScopes.of(List.of("neoforge:attachments.\"mod:a\".x", "XpLevel")));
    }

    @Test
    void aLongerKeyThatMerelyStartsTheSameIsNotTheAttachmentsKey() {
        assertEquals(
                Enums.SnapshotScope.FULL, SnapshotScopes.of(List.of("neoforge:attachmentsX.y")));
    }

    @Test
    void noPathsMeansTheDefault() {
        assertEquals(Enums.SnapshotScope.FULL, SnapshotScopes.of(List.of()));
    }

    @Test
    void aSelectorAfterTheKeyStaysInsideTheAttachments() {
        assertEquals(
                Enums.SnapshotScope.ATTACHMENTS,
                SnapshotScopes.of(List.of("neoforge:attachments[0]", "neoforge:attachments{a:1}")));
    }
}

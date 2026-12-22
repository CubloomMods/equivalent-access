package com.equivalentaccess.condition;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SnapshotScopeTest {
    @Test
    void pathsInsideTheAttachmentsKeyNeedOnlyTheAttachments() {
        assertEquals(SnapshotScope.ATTACHMENTS, SnapshotScope.of(List.of(
                "neoforge:attachments.\"mod:magic\".proficiency.water", "neoforge:attachments.\"mod:magic\".spells", "neoforge:attachments")));
    }

    @Test
    void oneOtherPathMeansTheWholePlayer() {
        assertEquals(SnapshotScope.FULL, SnapshotScope.of(List.of("neoforge:attachments.\"mod:a\".x", "XpLevel")));
    }

    @Test
    void aLongerKeyThatMerelyStartsTheSameIsNotTheAttachmentsKey() {
        assertEquals(SnapshotScope.FULL, SnapshotScope.of(List.of("neoforge:attachmentsX.y")));
    }

    @Test
    void noPathsMeansTheDefault() {
        assertEquals(SnapshotScope.FULL, SnapshotScope.of(List.of()));
    }

    @Test
    void aSelectorAfterTheKeyStaysInsideTheAttachments() {
        assertEquals(SnapshotScope.ATTACHMENTS, SnapshotScope.of(List.of("neoforge:attachments[0]", "neoforge:attachments{a:1}")));
    }
}

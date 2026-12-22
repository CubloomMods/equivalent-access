package com.equivalentaccess.shop.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RowStatusTest {
    @Test
    void anAvailableEntryShowsItsPriceAndNote() {
        assertEquals(new RowStatus("3.0k", "Elementary", RowStatus.Tone.NORMAL), RowStatus.of(false, true, "", "Elementary", "3.0k"));
    }

    @Test
    void aLockedEntryNamesWhatIsMissing() {
        var s = RowStatus.of(false, true, "Needs Water proficiency 25 (you have 12.4)", "Intermediate", "20k");
        assertEquals("Locked", s.button());
        assertEquals("Needs Water proficiency 25 (you have 12.4)", s.line());
        assertEquals(RowStatus.Tone.LOCKED, s.tone());
    }

    @Test
    void ownedBeatsLockedAndTeachingEntriesSayLearned() {
        var learned = RowStatus.of(true, true, "Already learned", "Elementary", "3.0k");
        assertEquals("Learned", learned.button());
        assertEquals(RowStatus.Tone.DONE, learned.tone());
        assertEquals("Owned", RowStatus.of(true, false, "", "Rare", "5k").button());
    }
}

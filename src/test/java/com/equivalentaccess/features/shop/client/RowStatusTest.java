package com.equivalentaccess.features.shop.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import org.junit.jupiter.api.Test;

class RowStatusTest {
    @Test
    void anAvailableEntryShowsItsPriceAndNote() {
        assertEquals(
                new RowStatus("3.0k", "Elementary", Enums.RowTone.NORMAL),
                RowStatus.of(false, true, "", "Elementary", "3.0k"));
    }

    @Test
    void aLockedEntryNamesWhatIsMissing() {
        var s = RowStatus.of(false, true, "Water 25", "Intermediate", "20k");
        assertEquals("Locked", s.button());
        assertEquals("Water 25", s.line());
        assertEquals(Enums.RowTone.LOCKED, s.tone());
    }

    @Test
    void theBriefLockTextFitsTheNarrowLine() {
        // The row has room for about sixteen characters; the sentence lives in the tooltip.
        for (String brief : new String[] {"Water 25", "Wind 500", "Know 2 Elem.", "100 EMC/min"}) {
            assertTrue(brief.length() <= 16, brief);
        }
    }

    @Test
    void ownedBeatsLockedAndTeachingEntriesSayLearned() {
        var learned = RowStatus.of(true, true, "Already learned", "Elementary", "3.0k");
        assertEquals("Learned", learned.button());
        assertEquals(Enums.RowTone.DONE, learned.tone());
        assertEquals("Owned", RowStatus.of(true, false, "", "Rare", "5k").button());
    }
}

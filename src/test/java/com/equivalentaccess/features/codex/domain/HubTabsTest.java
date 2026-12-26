package com.equivalentaccess.features.codex.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link HubTabs}. */
class HubTabsTest {
    /** Whether the second tab has something to show. */
    private final AtomicBoolean offered = new AtomicBoolean();

    /** A tab that always shows, listed after one that comes and goes. */
    private final HubTabs tabs = new HubTabs();

    /** Registers both; the factory is never asked here, as it needs the game. */
    HubTabsTest() {
        tabs.register(new HubTab("second", "k", "i", 10, null, offered::get));
        tabs.register(new HubTab("first", "k", "i", 0, null));
    }

    /** The ids of the tabs shown. */
    private List<String> shown() {
        return tabs.shown().stream().map(HubTab::id).toList();
    }

    /** Cases for {@code shown()}. */
    @Nested
    @DisplayName("Method shown() behaves correctly")
    class ShownCalls {
        /** A tab with nothing to show is left out, and can still be found. */
        @Test
        void shownLeavesOutATabWithNothingToShow() {
            assertEquals(List.of("first"), shown());
            assertEquals(2, tabs.all().size());
            assertEquals("second", tabs.find("second").orElseThrow().id());
        }

        /** The answer is asked each time, so the tab can appear later. */
        @Test
        void shownAsksEveryTime() {
            offered.set(true);

            assertEquals(List.of("first", "second"), shown());
        }
    }
}

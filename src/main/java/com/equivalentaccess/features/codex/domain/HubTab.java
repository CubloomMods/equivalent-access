package com.equivalentaccess.features.codex.domain;

import com.equivalentaccess.features.codex.client.CodexHost;
import com.equivalentaccess.features.codex.client.CodexPanel;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.IntSupplier;

/**
 * One tab of the Codex. Each slice registers its own, with a factory for the panel it shows, and
 * may say when the tab has nothing to show and how many things on it want a look.
 */
public record HubTab(
        String id,
        String titleKey,
        String iconItem,
        int order,
        Function<CodexHost, CodexPanel> factory,
        BooleanSupplier shown,
        IntSupplier badge) {
    /** A tab without a count on it. */
    public HubTab(
            String id,
            String titleKey,
            String iconItem,
            int order,
            Function<CodexHost, CodexPanel> factory,
            BooleanSupplier shown) {
        this(id, titleKey, iconItem, order, factory, shown, () -> 0);
    }

    /** A tab that is always offered. */
    public HubTab(
            String id,
            String titleKey,
            String iconItem,
            int order,
            Function<CodexHost, CodexPanel> factory) {
        this(id, titleKey, iconItem, order, factory, () -> true);
    }
}

package com.equivalentaccess.shared.codex;

import java.util.function.BooleanSupplier;
import java.util.function.Function;

/**
 * One tab of the Codex. Each slice registers its own, with a factory for the panel it shows, and
 * may say when the tab has nothing to show.
 */
public record HubTab(
        String id,
        String titleKey,
        String iconItem,
        int order,
        Function<CodexHost, CodexPanel> factory,
        BooleanSupplier shown) {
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

package com.equivalentaccess.features.codex.client.entities;

import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.client.screens.CodexPanelScreen;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.IntSupplier;

/**
 * One tab of the Codex. Each slice registers its own, with a factory for the panel it shows, and
 * may say when the tab has nothing to show and how many things on it want a look.
 */
public record HubTabEntity(
        String id,
        String titleKey,
        String iconItem,
        int order,
        Function<CodexHostScreen, CodexPanelScreen> factory,
        BooleanSupplier shown,
        IntSupplier badge) {
    /** A tab without a count on it. */
    public HubTabEntity(
            String id,
            String titleKey,
            String iconItem,
            int order,
            Function<CodexHostScreen, CodexPanelScreen> factory,
            BooleanSupplier shown) {
        this(id, titleKey, iconItem, order, factory, shown, () -> 0);
    }

    /** A tab that is always offered. */
    public HubTabEntity(
            String id,
            String titleKey,
            String iconItem,
            int order,
            Function<CodexHostScreen, CodexPanelScreen> factory) {
        this(id, titleKey, iconItem, order, factory, () -> true);
    }
}

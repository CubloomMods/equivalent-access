package com.equivalentaccess.shared.codex;

import java.util.function.Function;

/** One tab of the Codex. Each slice registers its own, with a factory for the panel it shows. */
public record HubTab(
        String id,
        String titleKey,
        String iconItem,
        int order,
        Function<CodexHost, CodexPanel> factory) {}

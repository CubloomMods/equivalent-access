package com.equivalentaccess.features.chronicle.client.formatters;

import net.minecraft.network.chat.Component;

/** What the narrator says on the Chronicle. */
public final class SpokenFormatter {
    /** Only the static wording is used. */
    private SpokenFormatter() {}

    /** A line for the narrator. */
    public static Component words(String key, Object... args) {
        return Component.translatable("narration.equivalent_access.chronicle." + key, args);
    }
}

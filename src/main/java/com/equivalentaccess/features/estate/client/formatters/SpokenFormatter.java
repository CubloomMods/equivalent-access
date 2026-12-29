package com.equivalentaccess.features.estate.client.formatters;

import net.minecraft.network.chat.Component;

/** What the narrator says on the Estate. */
public final class SpokenFormatter {
    /** Only the static wording is used. */
    private SpokenFormatter() {}

    /** A line for the narrator. */
    public static Component words(String key, Object... args) {
        return Component.translatable("narration.equivalent_access.estate." + key, args);
    }
}

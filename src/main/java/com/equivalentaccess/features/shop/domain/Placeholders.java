package com.equivalentaccess.features.shop.domain;

/** The only placeholder shop commands know: %player% is the buyer's name. */
public final class Placeholders {
    private Placeholders() {}

    public static String fill(String command, String playerName) {
        return command.replace("%player%", playerName);
    }
}

package com.equivalentaccess.shared.text.formatters;

/** The only placeholder shop commands know: %player% is the buyer's name. */
public final class PlaceholderFormatter {
    /** Holds functions only: never made. */
    private PlaceholderFormatter() {}

    /** Puts the player name in place of %player%. */
    public static String fill(String command, String playerName) {
        return command.replace("%player%", playerName);
    }
}

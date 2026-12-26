package com.equivalentaccess.shared.text;

/** The only placeholder shop commands know: %player% is the buyer's name. */
public final class Placeholders {
    /** Holds functions only: never made. */
    private Placeholders() {}

    /** Puts the player name in place of %player%. */
    public static String fill(String command, String playerName) {
        return command.replace("%player%", playerName);
    }
}

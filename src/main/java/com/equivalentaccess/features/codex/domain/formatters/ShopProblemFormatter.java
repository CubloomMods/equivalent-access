package com.equivalentaccess.features.codex.domain.formatters;

/** What a shop check found, as a sentence. */
public final class ShopProblemFormatter {
    /** Holds functions only: never made. */
    private ShopProblemFormatter() {}

    /**
     * The line for one problem as the check names it: an entry id, {@code cmd:} and an entry id, or
     * {@code fact:} and a fact's name.
     */
    public static String line(String shop, String problem) {
        String start = "shop '" + shop + "': ";
        if (problem.startsWith("cmd:")) {
            return start + "a command of entry '" + problem.substring(4) + "' does not parse";
        }
        if (problem.startsWith("fact:")) {
            return start + "fact '" + problem.substring(5) + "' has a data path that does not work";
        }
        return start + "the item of entry '" + problem + "' does not exist or is not valid";
    }
}

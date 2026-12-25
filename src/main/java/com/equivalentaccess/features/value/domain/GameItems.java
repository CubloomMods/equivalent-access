package com.equivalentaccess.features.value.domain;

import java.util.Set;

/** What the running game knows about items that their values depend on. */
public interface GameItems {
    /** The ids of the items in a tag; empty for a tag the game does not have. */
    Set<String> tagged(String tagId);

    /** A number that changes when the game has loaded its tags or recipes again. */
    long generation();
}

package com.equivalentaccess.features.bestiary.usecases;

import com.equivalentaccess.features.bestiary.domain.CreatureSettings;
import com.equivalentaccess.features.bestiary.domain.KillBook;
import java.util.List;
import java.util.function.Function;

/**
 * What it takes to read a journal.
 *
 * @param creatures every creature the game has
 * @param settings what is true of each
 * @param kills the player's kills
 */
public record ReadJournalParams(
        List<String> creatures, Function<String, CreatureSettings> settings, KillBook kills) {
    /** Keeps its own copy of the creatures. */
    public ReadJournalParams {
        creatures = List.copyOf(creatures);
    }
}

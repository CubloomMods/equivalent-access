package com.equivalentaccess.features.bestiary.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.domain.CreatureSettings;
import com.equivalentaccess.features.bestiary.domain.KillBook;
import com.equivalentaccess.features.bestiary.domain.SigilOffer;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * What it takes to read a journal.
 *
 * @param creatures every creature the game has
 * @param settings what is true of each
 * @param kills the player's kills
 * @param offers the price and drops of a creature, asked only for those the player knows
 * @param unseen what a drop not yet seen gives away
 * @param sells what selling one of an item pays, for those that have a value
 */
public record ReadJournalParams(
        List<String> creatures,
        Function<String, CreatureSettings> settings,
        KillBook kills,
        Function<String, SigilOffer> offers,
        Enums.UnseenDrops unseen,
        Function<String, Optional<Long>> sells) {
    /** Keeps its own copy of the creatures. */
    public ReadJournalParams {
        creatures = List.copyOf(creatures);
    }
}

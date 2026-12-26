package com.equivalentaccess.features.bestiary.domain.entities;

import java.util.List;
import java.util.Optional;

/**
 * A number of kills of one creature that earns something.
 *
 * @param kills kills of creatures nobody summoned that reach it, at least 1
 * @param name what the page calls it, or a language key; never empty, and its reward is kept by it
 * @param discount percent off the creature's sigils from then on, 0 to 99
 * @param coins copper paid once
 * @param commands run once by the server, with {@code {player}} and {@code {creature}}
 * @param sound the sound event of its notice, when not the usual one
 */
public record MilestoneEntity(
        int kills,
        String name,
        int discount,
        long coins,
        List<String> commands,
        Optional<String> sound) {
    /** Keeps its own copy of the commands. */
    public MilestoneEntity {
        commands = List.copyOf(commands);
    }

    /** A milestone that only names a rank and takes something off the price. */
    public static MilestoneEntity of(int kills, String name, int discount) {
        return new MilestoneEntity(kills, name, discount, 0, List.of(), Optional.empty());
    }
}

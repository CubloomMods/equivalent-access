package com.equivalentaccess.features.bestiary.domain.entities;

/**
 * Where a player stands among one creature's milestones.
 *
 * @param tier how many are reached
 * @param title the name of the highest reached, empty before the first
 * @param discount percent off the creature's sigils
 * @param next the name of the one to come, empty when there is none
 * @param nextKills kills that reach it
 */
public record StandingEntity(int tier, String title, int discount, String next, int nextKills) {
    /** No milestone reached and none to come. */
    public static final StandingEntity NONE = new StandingEntity(0, "", 0, "", 0);
}

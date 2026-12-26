package com.equivalentaccess.features.bestiary.domain;

/**
 * How far one player is with one creature.
 *
 * @param defeated kills of creatures that were not summoned
 * @param fromSigils kills of creatures a sigil summoned
 */
public record Progress(int defeated, int fromSigils) {
    /** Whether the player has met it: any kill shows its page. */
    public boolean revealed() {
        return defeated > 0 || fromSigils > 0;
    }

    /** Whether its sigil can be bought. Only kills of creatures that were not summoned count. */
    public boolean unlocks(CreatureSettings settings) {
        return settings.sigil() && defeated >= settings.kills();
    }

    /**
     * Whether the kill just counted is the one that unlocked the sigil. A summoned creature's kill
     * never is.
     */
    public boolean unlockedNow(CreatureSettings settings, boolean summoned) {
        return !summoned && settings.sigil() && defeated == settings.kills();
    }
}

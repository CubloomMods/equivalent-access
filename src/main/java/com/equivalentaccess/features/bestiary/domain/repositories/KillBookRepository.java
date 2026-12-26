package com.equivalentaccess.features.bestiary.domain.repositories;

import com.equivalentaccess.features.bestiary.domain.entities.ProgressEntity;
import java.util.List;

/** What one player has killed, what that dropped and which creatures they pinned. */
public interface KillBookRepository {
    /** The kills of one creature. */
    ProgressEntity of(String entityId);

    /** Counts one more kill, apart for creatures a sigil summoned. */
    void record(String entityId, boolean summoned);

    /** The items the player has seen this creature drop, in the order first seen. */
    List<String> drops(String entityId);

    /** Remembers items the creature dropped, up to a limit for each creature. */
    void found(String entityId, List<String> itemIds);

    /** Whether the player pinned the creature. */
    boolean favourite(String entityId);

    /** Pins the creature, or takes the pin off. */
    void toggleFavourite(String entityId);
}

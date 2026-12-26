package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.core.constants.BestiaryConstants;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.bestiary.data.ReferenceFile;
import com.equivalentaccess.features.bestiary.domain.CreatureSettings;
import com.equivalentaccess.shared.platform.ModPaths;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

/**
 * Writes {@code reference.json}, one creature a tick: learning what each drops at once would stall
 * a server with many modded creatures.
 */
final class ReferenceWriter {
    /** Settings and prices of creatures. */
    private final SigilOffers offers;

    /** Whether prices are written, which means learning what every creature drops. */
    private final BooleanSupplier priced;

    /** The creatures still to look at. */
    private final Deque<String> waiting = new ArrayDeque<>();

    /** The settings gathered so far. */
    private final Map<String, CreatureSettings> creatures = new HashMap<>();

    /** The prices gathered so far. */
    private final Map<String, Long> prices = new HashMap<>();

    /** Writes the file from these. */
    ReferenceWriter(SigilOffers offers, BooleanSupplier priced) {
        this.offers = offers;
        this.priced = priced;
    }

    /** Starts over. */
    void restart() {
        cancel();
        waiting.addAll(CreatureCatalog.ids());
    }

    /** Drops what was not finished. */
    void cancel() {
        waiting.clear();
        creatures.clear();
        prices.clear();
    }

    /** Looks at one more creature, and writes the file after the last. */
    void tick() {
        String id = waiting.poll();
        if (id == null) return;
        creatures.put(id, offers.settings(id));
        if (priced.getAsBoolean()) prices.put(id, offers.offer(id).price());
        if (waiting.isEmpty()) write();
    }

    /** Writes what was gathered; a failure is logged. */
    private void write() {
        Path file =
                ModPaths.config(BestiaryConstants.CREATURE_FOLDER)
                        .resolve(BestiaryConstants.REFERENCE_FILE);
        try {
            ReferenceFile.write(file, creatures, prices);
        } catch (IOException ex) {
            ModConstants.LOG.error("Could not write {}", file, ex);
        }
    }
}

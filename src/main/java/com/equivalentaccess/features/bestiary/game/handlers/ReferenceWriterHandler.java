package com.equivalentaccess.features.bestiary.game.handlers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.data.datasources.ReferenceFileDataSource;
import com.equivalentaccess.features.bestiary.domain.entities.CreatureSettingsEntity;
import com.equivalentaccess.features.bestiary.game.services.CreatureCatalogService;
import com.equivalentaccess.features.bestiary.game.services.SigilOffersService;
import com.equivalentaccess.shared.platform.calculators.ModPathCalculator;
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
public final class ReferenceWriterHandler {
    /** Settings and prices of creatures. */
    private final SigilOffersService offers;

    /** Whether prices are written, which means learning what every creature drops. */
    private final BooleanSupplier priced;

    /** The creatures still to look at. */
    private final Deque<String> waiting = new ArrayDeque<>();

    /** The settings gathered so far. */
    private final Map<String, CreatureSettingsEntity> creatures = new HashMap<>();

    /** The prices gathered so far. */
    private final Map<String, Long> prices = new HashMap<>();

    /** Writes the file from these. */
    public ReferenceWriterHandler(SigilOffersService offers, BooleanSupplier priced) {
        this.offers = offers;
        this.priced = priced;
    }

    /** Starts over. */
    public void restart() {
        cancel();
        waiting.addAll(CreatureCatalogService.ids());
    }

    /** Drops what was not finished. */
    public void cancel() {
        waiting.clear();
        creatures.clear();
        prices.clear();
    }

    /** Looks at one more creature, and writes the file after the last. */
    public void tick() {
        String id = waiting.poll();
        if (id == null) return;
        creatures.put(id, offers.settings(id));
        if (priced.getAsBoolean()) prices.put(id, offers.offer(id).price());
        if (waiting.isEmpty()) write();
    }

    /** Writes what was gathered; a failure is logged. */
    private void write() {
        Path file =
                ModPathCalculator.config(Constants.Bestiary.CREATURE_FOLDER)
                        .resolve(Constants.Bestiary.REFERENCE_FILE);
        try {
            ReferenceFileDataSource.write(file, creatures, prices);
        } catch (IOException ex) {
            Constants.Mod.LOG.error("Could not write {}", file, ex);
        }
    }
}

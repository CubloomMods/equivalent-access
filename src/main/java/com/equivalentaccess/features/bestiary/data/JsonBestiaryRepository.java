package com.equivalentaccess.features.bestiary.data;

import com.equivalentaccess.core.constants.BestiaryConstants;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.bestiary.domain.BestiaryRepository;
import com.equivalentaccess.features.bestiary.domain.BestiaryRules;
import com.equivalentaccess.features.bestiary.domain.CreatureOverride;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.LongSupplier;

/** {@code bestiary.json} and the creature files of one config folder, read again after a change. */
public final class JsonBestiaryRepository implements BestiaryRepository {
    private final Path folder;
    private final LongSupplier clock;
    private final ReloadingConfig<RulesModel, BestiaryRules> rules;
    // One entry per creature asked about, so no more than the game has creatures.
    private final Map<String, ReloadingConfig<OverrideModel, CreatureOverride>> creatures =
            new HashMap<>();

    /** Reads below {@code folder}, looking no more often than {@code clock} allows. */
    public JsonBestiaryRepository(Path folder, LongSupplier clock) {
        this.folder = folder;
        this.clock = clock;
        this.rules =
                new ReloadingConfig<>(
                        new JsonFileSource<>(
                                folder.resolve(BestiaryConstants.RULES_FILE),
                                BestiaryConstants.SAMPLE_RULES,
                                RulesModel::fromJson),
                        model -> {
                            log(BestiaryConstants.RULES_FILE, model.problems());
                            return model.rules();
                        },
                        BestiaryRules.DEFAULT,
                        clock);
    }

    /** The rules of the last good read. */
    @Override
    public BestiaryRules rules() {
        return rules.get();
    }

    /** The creature's file, {@code bestiary/<mod>/<creature>.json}; an odd id has none. */
    @Override
    public CreatureOverride override(String entityId) {
        Path file = file(entityId);
        Path mod =
                folder.resolve(BestiaryConstants.CREATURE_FOLDER)
                        .resolve(entityId.substring(0, Math.max(0, entityId.indexOf(':'))));
        if (!file.startsWith(mod)) {
            return CreatureOverride.NOTHING;
        }
        return creatures
                .computeIfAbsent(
                        entityId,
                        id ->
                                new ReloadingConfig<>(
                                        new CreatureFileSource(file),
                                        model -> {
                                            log(file.toString(), model.problems());
                                            return model.override();
                                        },
                                        OverrideModel.fromJson(new JsonObject()).override(),
                                        clock))
                .get();
    }

    /** Where a creature's file is, or would be. */
    public Path file(String entityId) {
        int colon = entityId.indexOf(':');
        return folder.resolve(BestiaryConstants.CREATURE_FOLDER)
                .resolve(entityId.substring(0, Math.max(0, colon)))
                .resolve(entityId.substring(colon + 1) + ".json")
                .normalize();
    }

    private static void log(String file, Iterable<String> problems) {
        for (String problem : problems) ModConstants.LOG.warn("{}: {}", file, problem);
    }
}

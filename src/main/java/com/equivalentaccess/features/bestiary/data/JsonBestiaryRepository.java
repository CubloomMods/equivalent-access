package com.equivalentaccess.features.bestiary.data;

import com.equivalentaccess.core.constants.BestiaryConstants;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.bestiary.domain.BestiaryRepository;
import com.equivalentaccess.features.bestiary.domain.BestiaryRules;
import com.equivalentaccess.features.bestiary.domain.ConfigReport;
import com.equivalentaccess.features.bestiary.domain.CreatureOverride;
import com.equivalentaccess.shared.config.ConfigException;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.LongSupplier;
import java.util.stream.Stream;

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

    /** The shared file first, then the creature files by path. */
    @Override
    public List<ConfigReport> reports() {
        List<ConfigReport> reports = new ArrayList<>();
        Path shared = folder.resolve(BestiaryConstants.RULES_FILE);
        if (Files.exists(shared)) reports.add(sharedReport(shared));
        Path creatureFolder = folder.resolve(BestiaryConstants.CREATURE_FOLDER);
        if (!Files.isDirectory(creatureFolder)) return reports;
        try (Stream<Path> files = Files.walk(creatureFolder)) {
            files.filter(f -> Files.isRegularFile(f) && f.toString().endsWith(".json"))
                    .sorted()
                    .filter(f ->
                            !creatureFolder
                                    .relativize(f)
                                    .equals(Path.of(BestiaryConstants.REFERENCE_FILE)))
                    .forEach(f -> reports.add(creatureReport(creatureFolder.relativize(f), f)));
        } catch (IOException | UncheckedIOException ex) {
            ModConstants.LOG.error("Could not list {}", creatureFolder, ex);
        }
        return reports;
    }

    private ConfigReport sharedReport(Path file) {
        try {
            RulesModel model = new JsonFileSource<>(file, "", RulesModel::fromJson).read();
            List<String> items = new ArrayList<>();
            model.rules().mods().values().forEach(o -> items.addAll(itemsOf(o)));
            return new ConfigReport(
                    BestiaryConstants.RULES_FILE, Optional.empty(), model.problems(), items);
        } catch (ConfigException ex) {
            return broken(BestiaryConstants.RULES_FILE, Optional.empty());
        }
    }

    private ConfigReport creatureReport(Path relative, Path file) {
        String path = relative.toString().replace('\\', '/');
        String name = BestiaryConstants.CREATURE_FOLDER + "/" + path;
        int slash = path.indexOf('/');
        if (slash < 0) {
            return new ConfigReport(
                    name, Optional.empty(), List.of("not in a mod's folder"), List.of());
        }
        Optional<String> id =
                Optional.of(
                        path.substring(0, slash)
                                + ":"
                                + path.substring(slash + 1, path.length() - ".json".length()));
        try {
            OverrideModel model = new CreatureFileSource(file).read();
            return new ConfigReport(name, id, model.problems(), itemsOf(model.override()));
        } catch (ConfigException ex) {
            return broken(name, id);
        }
    }

    private static ConfigReport broken(String name, Optional<String> entityId) {
        return new ConfigReport(
                name, entityId, List.of("cannot be read: is it valid JSON?"), List.of());
    }

    private static List<String> itemsOf(CreatureOverride override) {
        List<String> items = new ArrayList<>(override.keep().keySet());
        override.codeDrops().ifPresent(items::addAll);
        override.trophy().filter(t -> !t.equals(BestiaryConstants.NO_TROPHY)).ifPresent(items::add);
        return items;
    }

    /** Writes {@code {}} for a creature that has no file yet. */
    @Override
    public String create(String entityId) throws IOException {
        Path file = file(entityId);
        Path mod =
                folder.resolve(BestiaryConstants.CREATURE_FOLDER)
                        .resolve(entityId.substring(0, Math.max(0, entityId.indexOf(':'))));
        if (!file.startsWith(mod)) throw new IOException("No file can be made for " + entityId);
        if (!Files.exists(file)) {
            Files.createDirectories(Objects.requireNonNull(file.getParent()));
            Files.writeString(file, "{}\n", StandardCharsets.UTF_8);
        }
        return folder.relativize(file).toString().replace('\\', '/');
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

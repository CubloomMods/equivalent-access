package com.equivalentaccess.features.bestiary.data.repositories;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.data.datasources.CreatureFileDataSource;
import com.equivalentaccess.features.bestiary.data.models.OverrideModel;
import com.equivalentaccess.features.bestiary.data.models.RulesModel;
import com.equivalentaccess.features.bestiary.domain.entities.BestiaryRulesEntity;
import com.equivalentaccess.features.bestiary.domain.entities.ConfigReportEntity;
import com.equivalentaccess.features.bestiary.domain.entities.CreatureOverrideEntity;
import com.equivalentaccess.features.bestiary.domain.repositories.BestiaryRepository;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.JsonFileDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.equivalentaccess.shared.config.services.ConfigSourcesService;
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

/**
 * {@code bestiary/settings.json} and the creature files of one config folder, read again after a
 * change.
 */
public final class JsonBestiaryRepository implements BestiaryRepository {
    /** The mod's config folder. */
    private final Path folder;

    /** Makes the source of each file, with what datapacks hold. */
    private final ConfigSourcesService sources;

    /** Milliseconds, to limit how often files are looked at. */
    private final LongSupplier clock;

    /** The shared rules, read again when the file changes. */
    private final ReloadingConfigCache<RulesModel, BestiaryRulesEntity> rules;

    // One entry per creature asked about, so no more than the game has creatures.
    /** One reader per creature asked about. */
    private final Map<String, ReloadingConfigCache<OverrideModel, CreatureOverrideEntity>>
            creatures = new HashMap<>();

    /** Reads below {@code folder}, looking no more often than {@code clock} allows. */
    public JsonBestiaryRepository(Path folder, ConfigSourcesService sources, LongSupplier clock) {
        this.sources = sources;
        this.folder = folder;
        this.clock = clock;
        this.rules =
                new ReloadingConfigCache<>(
                        sources.file(Constants.Bestiary.RULES_FILE, RulesModel::fromJson),
                        model -> {
                            log(Constants.Bestiary.RULES_FILE, model.problems());
                            return model.rules();
                        },
                        BestiaryRulesEntity.DEFAULT,
                        clock);
    }

    /** The rules of the last good read. */
    @Override
    public BestiaryRulesEntity rules() {
        return rules.get();
    }

    /** The shared file first, then the creature files by path. */
    @Override
    public List<ConfigReportEntity> reports() {
        List<ConfigReportEntity> reports = new ArrayList<>();
        Path shared = folder.resolve(Constants.Bestiary.RULES_FILE);
        if (Files.exists(shared)) reports.add(sharedReport(shared));
        Path creatureFolder = folder.resolve(Constants.Bestiary.CREATURE_FOLDER);
        if (!Files.isDirectory(creatureFolder)) return reports;
        try (Stream<Path> files = Files.walk(creatureFolder)) {
            files.filter(f -> Files.isRegularFile(f) && f.toString().endsWith(".json"))
                    .sorted()
                    .forEach(f -> reports.add(creatureReport(creatureFolder.relativize(f), f)));
        } catch (IOException | UncheckedIOException ex) {
            Constants.Mod.LOG.error("Could not list {}", creatureFolder, ex);
        }
        return reports;
    }

    /** What is wrong with the shared rules file. */
    private ConfigReportEntity sharedReport(Path file) {
        try {
            RulesModel model = new JsonFileDataSource<>(file, RulesModel::fromJson).read();
            List<String> items = new ArrayList<>();
            model.rules().mods().values().forEach(o -> items.addAll(itemsOf(o)));
            return new ConfigReportEntity(
                    Constants.Bestiary.RULES_FILE, Optional.empty(), model.problems(), items);
        } catch (ConfigException ex) {
            return broken(Constants.Bestiary.RULES_FILE, Optional.empty());
        }
    }

    /** What is wrong with one creature's file, and which creature it names. */
    private ConfigReportEntity creatureReport(Path relative, Path file) {
        String path = relative.toString().replace('\\', '/');
        String name = Constants.Bestiary.CREATURE_FOLDER + "/" + path;
        int slash = path.indexOf('/');
        if (slash < 0) {
            return new ConfigReportEntity(
                    name, Optional.empty(), List.of("not in a mod's folder"), List.of());
        }
        Optional<String> id =
                Optional.of(
                        path.substring(0, slash)
                                + ":"
                                + path.substring(slash + 1, path.length() - ".json".length()));
        try {
            OverrideModel model = new JsonFileDataSource<>(file, OverrideModel::fromJson).read();
            return new ConfigReportEntity(name, id, model.problems(), itemsOf(model.override()));
        } catch (ConfigException ex) {
            return broken(name, id);
        }
    }

    /** The report of a file that cannot be read at all. */
    private static ConfigReportEntity broken(String name, Optional<String> entityId) {
        return new ConfigReportEntity(
                name, entityId, List.of("cannot be read: is it valid JSON?"), List.of());
    }

    /** Every item a creature's settings name. */
    private static List<String> itemsOf(CreatureOverrideEntity override) {
        List<String> items = new ArrayList<>(override.keep().keySet());
        override.codeDrops().ifPresent(items::addAll);
        override.trophy()
                .filter(t -> !t.equals(Constants.Bestiary.NO_TROPHY))
                .ifPresent(items::add);
        return items;
    }

    /** Writes {@code {}} for a creature that has no file yet. */
    @Override
    public String create(String entityId) throws IOException {
        Path file = file(entityId);
        Path mod =
                folder.resolve(Constants.Bestiary.CREATURE_FOLDER)
                        .resolve(entityId.substring(0, Math.max(0, entityId.indexOf(':'))));
        if (!file.startsWith(mod)) throw new IOException("No file can be made for " + entityId);
        if (!Files.exists(file)) {
            Files.createDirectories(Objects.requireNonNull(file.getParent()));
            Files.writeString(file, "{}\n", StandardCharsets.UTF_8);
        }
        return folder.relativize(file).toString().replace('\\', '/');
    }

    /**
     * The creature's file, {@code bestiary/creatures/<mod>/<creature>.json}; an odd id has none.
     */
    @Override
    public void price(String entityId, Optional<Long> price, Optional<Integer> percent)
            throws IOException {
        create(entityId);
        CreatureFileDataSource source = new CreatureFileDataSource(file(entityId));
        JsonObject content = source.read();
        content.remove("price");
        content.remove("pricePercent");
        if (price.isPresent()) {
            content.addProperty("price", price.get());
            content.add("pricePercent", removal());
        } else if (percent.isPresent()) {
            content.addProperty("pricePercent", percent.get());
            content.add("price", removal());
        }
        source.write(content);
        // read anew at once, not when the cache next looks
        creatures.remove(entityId);
    }

    /** What takes a setting of a lower layer out. */
    private static JsonObject removal() {
        JsonObject removal = new JsonObject();
        removal.addProperty("remove", true);
        return removal;
    }

    @Override
    public CreatureOverrideEntity override(String entityId) {
        Path file = file(entityId);
        Path mod =
                folder.resolve(Constants.Bestiary.CREATURE_FOLDER)
                        .resolve(entityId.substring(0, Math.max(0, entityId.indexOf(':'))));
        if (!file.startsWith(mod)) {
            return CreatureOverrideEntity.NOTHING;
        }
        return creatures
                .computeIfAbsent(
                        entityId,
                        id ->
                                new ReloadingConfigCache<>(
                                        sources.file(
                                                folder.relativize(file)
                                                        .toString()
                                                        .replace('\\', '/'),
                                                OverrideModel::fromJson),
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
        return folder.resolve(Constants.Bestiary.CREATURE_FOLDER)
                .resolve(entityId.substring(0, Math.max(0, colon)))
                .resolve(entityId.substring(colon + 1) + ".json")
                .normalize();
    }

    /** Warns of each thing wrong in a file. */
    private static void log(String file, Iterable<String> problems) {
        for (String problem : problems) Constants.Mod.LOG.warn("{}: {}", file, problem);
    }
}

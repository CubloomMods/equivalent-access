package com.equivalentaccess.features.income.data;

import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.shared.config.ConfigFile;
import java.util.List;
import java.util.Optional;

/** All generators defined by the pack (config/equivalent_access/generators.json, hot-reloaded). */
public final class GeneratorCatalog {
    private static final ConfigFile<List<Generator>> FILE =
            new ConfigFile<>("generators.json", Generator.SAMPLE, Generator::parseAll);

    private GeneratorCatalog() {}

    public static List<Generator> all() {
        return FILE.get();
    }

    public static Optional<Generator> find(String id) {
        return all().stream().filter(g -> g.id().equals(id)).findFirst();
    }
}

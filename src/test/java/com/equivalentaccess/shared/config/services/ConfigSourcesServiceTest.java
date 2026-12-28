package com.equivalentaccess.shared.config.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.shared.config.models.ReportingModel;
import com.equivalentaccess.shared.config.states.DatapackState;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests of {@link ConfigSourcesService}. */
class ConfigSourcesServiceTest {
    /** The config folder. */
    @TempDir private Path folder;

    /** What the datapacks hold. */
    private final DatapackState datapacks = new DatapackState();

    /** The sources under test. */
    private ConfigSourcesService sources() {
        return new ConfigSourcesService(datapacks, folder);
    }

    /** Cases for {@code problems()}. */
    @Nested
    @DisplayName("Method problems() behaves correctly")
    class Problems {
        /** Missing files are empty content, not a problem. */
        @Test
        void problemsOfNothingAreNone() {
            ConfigSourcesService sources = sources();
            sources.file("a.json", json -> json);
            sources.directory("d", (name, json) -> json);

            assertEquals(List.of(), sources.problems());
        }

        /** A broken file, a refused one and a model's own list are all named. */
        @Test
        void problemsNameEveryFileThatDoesNotWork() throws IOException {
            Files.createDirectories(folder.resolve("d"));
            Files.writeString(folder.resolve("a.json"), "{");
            Files.writeString(folder.resolve("d/b.json"), "{}");
            Files.writeString(folder.resolve("c.json"), "{}");
            datapacks.replace(Map.of(), List.of("pack: not valid JSON"));
            ConfigSourcesService sources = sources();
            sources.file("a.json", json -> json);
            sources.directory(
                    "d",
                    (name, json) -> {
                        throw new IllegalArgumentException("needs an id");
                    });
            sources.file("c.json", json -> (ReportingModel) () -> List.of("left out x"));

            List<String> problems = sources.problems();

            assertEquals(4, problems.size());
            assertEquals("pack: not valid JSON", problems.get(0));
            assertTrue(problems.get(1).contains("a.json: "), problems.get(1));
            assertTrue(problems.get(2).endsWith("b.json: needs an id"), problems.get(2));
            assertTrue(problems.get(3).endsWith("c.json: left out x"), problems.get(3));
        }
    }
}

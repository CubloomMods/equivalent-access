package com.equivalentaccess.shared.config.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.shared.config.models.ReportingModel;
import com.equivalentaccess.shared.config.states.LowerLayersState;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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
    private final LowerLayersState datapacks = new LowerLayersState();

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

    /** Cases for {@code file()}. */
    @Nested
    @DisplayName("Method file() behaves correctly")
    class File {
        /** One changed line lies over a datapack, which lies over the mod's default. */
        @Test
        void fileLaysTheConfigOverDatapacksOverTheDefaults() throws Exception {
            LowerLayersState layers =
                    new LowerLayersState(
                            Map.of("a.json", json("{\"a\":1,\"b\":1,\"c\":1}")),
                            folder.resolve("defaults.json"));
            layers.replace(Map.of("a.json", List.of(json("{\"b\":2,\"c\":2}"))), List.of());
            Files.writeString(folder.resolve("a.json"), "{\"c\":3}");

            assertEquals(
                    "{\"a\":1,\"b\":2,\"c\":3}",
                    new ConfigSourcesService(layers, folder)
                            .file("a.json", JsonObject::toString)
                            .read());
        }

        /** A folder's files are there without a config folder. */
        @Test
        void fileAndDirectoryReadTheDefaultsAlone() throws Exception {
            LowerLayersState layers =
                    new LowerLayersState(
                            Map.of("d/b.json", json("{}"), "v.json", json("{\"values\":{}}")),
                            folder.resolve("defaults.json"));
            ConfigSourcesService sources = new ConfigSourcesService(layers, folder);

            assertEquals(List.of("b"), sources.directory("d", (name, json) -> name).read());
            assertEquals(
                    "{\"values\":{}}",
                    sources.fileAndFolder("v", "values", "{}", JsonObject::toString).read());
        }
    }

    /** An object written as text. */
    private static JsonObject json(String text) {
        return JsonParser.parseString(text).getAsJsonObject();
    }
}

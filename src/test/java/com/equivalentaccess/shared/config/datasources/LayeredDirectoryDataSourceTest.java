package com.equivalentaccess.shared.config.datasources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.equivalentaccess.shared.config.exceptions.ConfigException;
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

/** Tests of a folder of files in their layers. */
class LayeredDirectoryDataSourceTest {
    /** The config folder of the files. */
    @TempDir private Path folder;

    /** What the datapacks hold. */
    private final LowerLayersState datapacks = new LowerLayersState();

    /** The folder {@code d}, each file read as its name and content. */
    private LayeredDirectoryDataSource<String> source() {
        return new LayeredDirectoryDataSource<>(
                datapacks, "d", folder, (name, json) -> name + "=" + json);
    }

    /** A datapack layer. */
    private static List<JsonObject> layer(String json) {
        return List.of(JsonParser.parseString(json).getAsJsonObject());
    }

    /** Cases for {@code read()}. */
    @Nested
    @DisplayName("Method read() behaves correctly")
    class Read {
        /** Files of both places come in name order, and one name merges. */
        @Test
        void readMergesByFileNameInNameOrder() throws ConfigException, IOException {
            datapacks.replace(
                    Map.of(
                            "d/b.json", layer("{\"x\":1}"),
                            "d/c.json", layer("{}"),
                            "d/deep/e.json", layer("{}"),
                            "other.json", layer("{}")),
                    List.of());
            Files.writeString(folder.resolve("b.json"), "{\"x\":2}");
            Files.writeString(folder.resolve("a.json"), "{}");

            assertEquals(List.of("a={}", "b={\"x\":2}", "c={}"), source().read());
        }

        /** The config folder can take a datapack's file away. */
        @Test
        void readLeavesOutARemovedFile() throws ConfigException, IOException {
            datapacks.replace(Map.of("d/a.json", layer("{}")), List.of());
            Files.writeString(folder.resolve("a.json"), "{\"remove\":true}");

            assertEquals(List.of(), source().read());
        }

        /** Only JSON files count, not a folder that is named like one. */
        @Test
        void readIgnoresWhatIsNotAJsonFile() throws ConfigException, IOException {
            Files.writeString(folder.resolve("notes.txt"), "{}");
            Files.createDirectory(folder.resolve("x.json"));

            assertEquals(List.of(), source().read());
        }

        /** One broken file does not take the others with it. */
        @Test
        void readLeavesOutABrokenFile() throws ConfigException, IOException {
            Files.writeString(folder.resolve("a.json"), "{");
            Files.writeString(folder.resolve("b.json"), "{}");

            assertEquals(List.of("b={}"), source().read());
        }
    }

    /** Cases for {@code stamp()}. */
    @Nested
    @DisplayName("Method stamp() behaves correctly")
    class Stamp {
        /** A new file is noticed. */
        @Test
        void stampChangesWhenAFileComes() throws ConfigException, IOException {
            long before = source().stamp().orElseThrow();
            Files.writeString(folder.resolve("a.json"), "{}");

            assertNotEquals(before, source().stamp().orElseThrow());
        }
    }
}

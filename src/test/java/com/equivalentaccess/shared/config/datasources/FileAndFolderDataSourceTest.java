package com.equivalentaccess.shared.config.datasources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

/** Tests of {@link FileAndFolderDataSource}. */
class FileAndFolderDataSourceTest {
    /** The config folder. */
    @TempDir private Path root;

    /** What the datapacks hold. */
    private final LowerLayersState datapacks = new LowerLayersState();

    /** The file {@code v.json} and folder {@code v}, read as the merged text. */
    private FileAndFolderDataSource<String> source() {
        return new FileAndFolderDataSource<>(
                datapacks, root, "v", "values", "{}", JsonObject::toString);
    }

    /** A datapack layer. */
    private static List<JsonObject> layer(String json) {
        return List.of(JsonParser.parseString(json).getAsJsonObject());
    }

    /** Writes a file of the config folder. */
    private void write(String name, String json) throws IOException {
        Path file = root.resolve(name);
        Files.createDirectories(file.getParent());
        Files.writeString(file, json);
    }

    /** Cases for {@code read()}. */
    @Nested
    @DisplayName("Method read() behaves correctly")
    class Read {
        /** Each place wins over the one before it. */
        @Test
        void readMergesDatapacksThenTheFolderThenTheFile() throws ConfigException, IOException {
            datapacks.replace(
                    Map.of(
                            "v.json", layer("{\"values\":{\"a\":1,\"b\":1,\"c\":1,\"d\":1}}"),
                            "v/p.json", layer("{\"values\":{\"b\":2,\"c\":2,\"d\":2}}"),
                            "v/deep/q.json", layer("{\"values\":{\"a\":9}}")),
                    List.of());
            write("v/y.json", "{\"values\":{\"c\":4,\"d\":4}}");
            write("v/x.json", "{\"values\":{\"c\":3}}");
            write("v.json", "{\"values\":{\"d\":5}}");

            assertEquals("{\"values\":{\"a\":1,\"b\":2,\"c\":4,\"d\":5}}", source().read());
        }

        /** Without any layer the absent content stands. */
        @Test
        void readOfNothingIsTheAbsentContent() throws ConfigException {
            assertEquals("{}", source().read());
            assertFalse(source().announces());
        }

        /**
         * A folder, a file or a datapack file is content; other files of the folder are not read.
         */
        @Test
        void readIgnoresWhatIsNotAJsonFileOfTheFolder() throws ConfigException, IOException {
            write("v/notes.txt", "{");
            Files.createDirectories(root.resolve("v/sub.json"));

            assertEquals("{}", source().read());
            assertTrue(source().announces());
        }

        /** A file whose section is not an object takes nothing from the others away. */
        @Test
        void readLeavesOutAFileWhoseSectionIsNotAnObject() throws ConfigException, IOException {
            datapacks.replace(Map.of("v/p.json", layer("{\"values\":5}")), List.of());
            write("v/a.json", "{\"values\":{\"a\":1}}");
            write("v/b.json", "{\"values\":[]}");

            assertEquals("{\"values\":{\"a\":1}}", source().read());

            write("v.json", "{\"values\":{\"m\":2}}");

            assertEquals("{\"values\":{\"a\":1,\"m\":2}}", source().read());
        }

        /** A broken file of the folder is left out, a broken main file is not. */
        @Test
        void readLeavesOutABrokenFolderFileButFailsOnTheMainFile()
                throws ConfigException, IOException {
            write("v/x.json", "{");
            write("v/y.json", "{\"values\":{\"a\":1}}");

            assertEquals("{\"values\":{\"a\":1}}", source().read());

            write("v.json", "{");

            assertThrows(ConfigException.class, () -> source().read());
        }
    }

    /** Cases for {@code problems()}. */
    @Nested
    @DisplayName("Method problems() behaves correctly")
    class Problems {
        /** A key in two config files is reported; one also in a datapack is not. */
        @Test
        void problemsReportsAKeyInTwoConfigFiles() throws IOException {
            datapacks.replace(Map.of("v.json", layer("{\"values\":{\"b\":1}}")), List.of());
            write("v/x.json", "{\"values\":{\"a\":1,\"b\":2}}");
            write("v.json", "{\"values\":{\"a\":2}}");

            assertEquals(
                    List.of("a is in x.json and v.json, and the last one wins"),
                    source().problems());
        }

        /** A broken main file is named once. */
        @Test
        void problemsNamesABrokenMainFileOnce() throws IOException {
            write("v.json", "{");

            assertEquals(1, source().problems().size());
        }

        /** A section that is not an object is named in words, from any place. */
        @Test
        void problemsSaysThatASectionIsNotAnObject() throws IOException {
            datapacks.replace(Map.of("v/p.json", layer("{\"values\":5}")), List.of());
            write("v/b.json", "{\"values\":[]}");

            assertEquals(
                    List.of(
                            root.resolve("v/b.json") + ": \"values\" is not an object",
                            "datapack v/p.json: \"values\" is not an object"),
                    source().problems());
        }

        /** A broken file is named. */
        @Test
        void problemsNamesABrokenFile() throws IOException {
            write("v/x.json", "{");

            List<String> problems = source().problems();

            assertEquals(1, problems.size());
            assertTrue(problems.get(0).startsWith(root.resolve("v/x.json") + ": "));
        }
    }

    /** Cases for {@code stamp()}. */
    @Nested
    @DisplayName("Method stamp() behaves correctly")
    class Stamp {
        /** A file that comes into the folder changes it. */
        @Test
        void stampChangesWhenAFolderFileComes() throws ConfigException, IOException {
            long before = source().stamp().orElseThrow();

            write("v/x.json", "{}");

            assertNotEquals(before, source().stamp().orElseThrow());
        }
    }
}

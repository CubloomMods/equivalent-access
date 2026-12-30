package com.equivalentaccess.shared.config.datasources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests of {@link DefaultFilesDataSource}. */
class DefaultFilesDataSourceTest {
    /** A folder of its own for each test. */
    @TempDir Path root;

    /** Two files. */
    private final Map<String, String> files = Map.of("a.json", "{\"a\":1}", "d/b.json", "{}");

    /** Cases for {@code write()}. */
    @Nested
    @DisplayName("Method write() behaves correctly")
    class Write {
        /** Each file is written under its name, over what was there. */
        @Test
        void writeWritesEveryFileOverTheOldCopy() throws ConfigException, IOException {
            Path copy = root.resolve("generated/defaults");
            Files.createDirectories(copy);
            Files.writeString(copy.resolve("a.json"), "old");

            new DefaultFilesDataSource(copy).write(files);

            assertEquals("{\"a\":1}", Files.readString(copy.resolve("a.json")));
            assertEquals("{}", Files.readString(copy.resolve("d/b.json")));
        }

        /** A file of a release before does not stay, but what is no JSON is left. */
        @Test
        void writeDeletesAJsonFileThatIsNoDefaultAnyMore() throws ConfigException, IOException {
            Files.writeString(root.resolve("gone.json"), "{}");
            Files.writeString(root.resolve("notes.txt"), "mine");

            new DefaultFilesDataSource(root).write(files);

            assertFalse(Files.exists(root.resolve("gone.json")));
            assertTrue(Files.exists(root.resolve("notes.txt")));
        }

        /** A folder that cannot be made is a config failure. */
        @Test
        void writeThrowsWhenTheFolderCannotBeMade() throws IOException {
            Path blocked = Files.writeString(root.resolve("file"), "").resolve("copy");

            assertThrows(
                    ConfigException.class, () -> new DefaultFilesDataSource(blocked).write(files));
        }
    }

    /** Cases for {@code shipped()}. */
    @Nested
    @DisplayName("Method shipped() behaves correctly")
    class Shipped {
        /** The list of defaults names exactly the files the mod carries. */
        @Test
        void shippedReadsEveryFileOfTheModsConfigFolder()
                throws ConfigException, IOException, URISyntaxException {
            String base = Constants.Config.SHIPPED_DEFAULTS_ROOT;
            Path carried =
                    Path.of(
                                    DefaultFilesDataSource.class
                                            .getResource(base + "chat_filters.json")
                                            .toURI())
                            .getParent();
            Set<String> found = new TreeSet<>();
            try (Stream<Path> files = Files.walk(carried)) {
                files.filter(Files::isRegularFile)
                        .forEach(f ->
                                found.add(carried.relativize(f).toString().replace('\\', '/')));
            }

            assertEquals(found, new TreeSet<>(Constants.Config.SHIPPED_DEFAULTS));
            assertEquals(
                    found.size(),
                    DefaultFilesDataSource.shipped(base, Constants.Config.SHIPPED_DEFAULTS).size());
        }

        /** A name the mod does not carry is a fault. */
        @Test
        void shippedThrowsForAFileTheModDoesNotCarry() {
            assertThrows(
                    ConfigException.class,
                    () -> DefaultFilesDataSource.shipped("/nowhere/", List.of("a.json")));
        }
    }
}

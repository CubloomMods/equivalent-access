package com.equivalentaccess.shared.config.datasources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

/** Tests of {@link ExampleFilesDataSource}. */
class ExampleFilesDataSourceTest {
    /** A folder of its own for each test. */
    @TempDir Path root;

    /** Two examples. */
    private final Map<String, String> examples = Map.of("a.json", "{\"a\":1}", "b.json", "{}");

    /** Cases for {@code install()}. */
    @Nested
    @DisplayName("Method install() behaves correctly")
    class Install {
        /** A new config folder gets every example. */
        @Test
        void installWritesEveryExampleIntoANewFolder() throws ConfigException, IOException {
            Path folder = root.resolve("config/mod");

            new ExampleFilesDataSource(folder).install(examples);

            assertEquals("{\"a\":1}", Files.readString(folder.resolve("a.json")));
            assertEquals("{}", Files.readString(folder.resolve("b.json")));
        }

        /** A deleted or changed file is the pack's word, so an old folder is left alone. */
        @Test
        void installLeavesAnExistingFolderAlone() throws ConfigException, IOException {
            Files.writeString(root.resolve("a.json"), "mine");

            new ExampleFilesDataSource(root).install(examples);

            assertEquals("mine", Files.readString(root.resolve("a.json")));
            assertFalse(Files.exists(root.resolve("b.json")));
        }

        /** A folder that cannot be made is a config failure. */
        @Test
        void installThrowsWhenTheFolderCannotBeMade() throws IOException {
            Path blocked = Files.writeString(root.resolve("file"), "").resolve("mod");

            assertThrows(
                    ConfigException.class,
                    () -> new ExampleFilesDataSource(blocked).install(examples));
        }
    }

    /** Cases for {@code shipped()}. */
    @Nested
    @DisplayName("Method shipped() behaves correctly")
    class Shipped {
        /** A new config folder gets exactly the files the mod carries, in the same layout. */
        @Test
        void shippedReadsEveryFileOfTheModsConfigFolder()
                throws ConfigException, IOException, URISyntaxException {
            String base = Constants.Config.SHIPPED_EXAMPLES_ROOT;
            Path carried =
                    Path.of(ExampleFilesDataSource.class.getResource(base + "access.json").toURI())
                            .getParent();
            Set<String> found = new TreeSet<>();
            try (Stream<Path> files = Files.walk(carried)) {
                files.filter(Files::isRegularFile)
                        .forEach(f ->
                                found.add(carried.relativize(f).toString().replace('\\', '/')));
            }

            assertEquals(found, new TreeSet<>(Constants.Config.SHIPPED_EXAMPLES));
            assertEquals(
                    found.size(),
                    ExampleFilesDataSource.shipped(base, Constants.Config.SHIPPED_EXAMPLES).size());
        }

        /** A name the mod does not carry is a fault. */
        @Test
        void shippedThrowsForAFileTheModDoesNotCarry() {
            assertThrows(
                    ConfigException.class,
                    () -> ExampleFilesDataSource.shipped("/nowhere/", List.of("a.json")));
        }
    }
}

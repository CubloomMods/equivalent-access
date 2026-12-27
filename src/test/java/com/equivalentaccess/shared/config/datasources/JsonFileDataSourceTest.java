package com.equivalentaccess.shared.config.datasources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.equivalentaccess.shared.config.exceptions.ConfigException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.OptionalLong;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests of {@link JsonFileDataSource}. */
class JsonFileDataSourceTest {
    /** A folder of its own for each test. */
    @TempDir Path folder;

    /** A source reading the text under "a", or "none" without one. */
    private JsonFileDataSource<String> source(Path file) {
        return new JsonFileDataSource<>(file, o -> o.has("a") ? o.get("a").getAsString() : "none");
    }

    /** Cases for {@code stamp()}. */
    @Nested
    @DisplayName("Method stamp() behaves correctly")
    class Stamp {
        /** A missing file has a stamp of its own and is not written. */
        @Test
        void stampLeavesAMissingFileMissing() throws ConfigException {
            Path file = folder.resolve("sub/x.json");

            assertEquals(OptionalLong.of(-1), source(file).stamp());
            assertFalse(Files.exists(file.getParent()));
            assertFalse(source(file).announces());
        }

        /** Deleting a file changes the stamp, so that it is read again. */
        @Test
        void stampChangesWhenAFileIsDeleted() throws ConfigException, IOException {
            Path file = Files.writeString(folder.resolve("x.json"), "{\"a\":\"c\"}");
            OptionalLong before = source(file).stamp();
            Files.delete(file);

            assertNotEquals(before, source(file).stamp());
            assertEquals("none", source(file).read());
        }
    }

    /** Cases for {@code read()}. */
    @Nested
    @DisplayName("Method read() behaves correctly")
    class Read {
        /** A missing file reads as the empty content the parser was given. */
        @Test
        void readOfAMissingFileGivesTheEmptyContent() throws ConfigException {
            Path file = folder.resolve("x.json");

            assertEquals("none", source(file).read());
            assertEquals(
                    "own",
                    new JsonFileDataSource<>(file, "{\"a\":\"own\"}", o -> o.get("a").getAsString())
                            .read());
        }

        /** The parser gets the content of the file. */
        @Test
        void readParsesTheFile() throws ConfigException, IOException {
            Path file = Files.writeString(folder.resolve("x.json"), "{\"a\":\"c\"}");

            assertEquals("c", source(file).read());
        }

        /** A syntax error must reach the caller as a config failure. */
        @Test
        void readThrowsForBrokenJson() throws IOException {
            Path file = Files.writeString(folder.resolve("x.json"), "{");

            assertThrows(ConfigException.class, () -> source(file).read());
        }

        /** A parser error must not escape as a bare runtime exception. */
        @Test
        void readThrowsForAMissingField() throws IOException {
            Path file = Files.writeString(folder.resolve("x.json"), "{}");
            JsonFileDataSource<String> strict =
                    new JsonFileDataSource<>(file, o -> o.get("a").getAsString());

            assertThrows(ConfigException.class, strict::read);
        }
    }
}

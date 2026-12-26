package com.equivalentaccess.shared.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests of {@link JsonFileSource}. */
class JsonFileSourceTest {
    /** A folder of its own for each test. */
    @TempDir Path folder;

    /** A source over a file with a sample. */
    private JsonFileSource<String> source(Path file) {
        return new JsonFileSource<>(file, "{\"a\":\"b\"}", o -> o.get("a").getAsString());
    }

    /** Cases for {@code stamp()}. */
    @Nested
    @DisplayName("Method stamp() behaves correctly")
    class Stamp {
        /** Pack makers start from the written sample. */
        @Test
        void stampWritesTheSampleWhenTheFileIsMissing() throws ConfigException, IOException {
            Path file = folder.resolve("sub/x.json");

            assertTrue(source(file).stamp().isPresent());
            assertEquals("{\"a\":\"b\"}", Files.readString(file));
        }
    }

    /** Cases for {@code read()}. */
    @Nested
    @DisplayName("Method read() behaves correctly")
    class Read {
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

            assertThrows(ConfigException.class, () -> source(file).read());
        }
    }
}

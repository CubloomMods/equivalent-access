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

class JsonFileSourceTest {
    @TempDir Path folder;

    private JsonFileSource<String> source(Path file) {
        return new JsonFileSource<>(file, "{\"a\":\"b\"}", o -> o.get("a").getAsString());
    }

    @Nested
    @DisplayName("Method stamp() behaves correctly")
    class Stamp {
        @Test
        void stampWritesTheSampleWhenTheFileIsMissing() throws ConfigException, IOException {
            Path file = folder.resolve("sub/x.json");

            assertTrue(source(file).stamp().isPresent());
            assertEquals("{\"a\":\"b\"}", Files.readString(file));
        }
    }

    @Nested
    @DisplayName("Method read() behaves correctly")
    class Read {
        @Test
        void readParsesTheFile() throws ConfigException, IOException {
            Path file = Files.writeString(folder.resolve("x.json"), "{\"a\":\"c\"}");

            assertEquals("c", source(file).read());
        }

        @Test
        void readThrowsForBrokenJson() throws IOException {
            Path file = Files.writeString(folder.resolve("x.json"), "{");

            assertThrows(ConfigException.class, () -> source(file).read());
        }

        @Test
        void readThrowsForAMissingField() throws IOException {
            Path file = Files.writeString(folder.resolve("x.json"), "{}");

            assertThrows(ConfigException.class, () -> source(file).read());
        }
    }
}

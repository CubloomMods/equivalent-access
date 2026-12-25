package com.equivalentaccess.shared.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JsonDirectorySourceTest {
    @TempDir Path folder;

    private JsonDirectorySource<String> source(Path directory) {
        return new JsonDirectorySource<>(directory, o -> o.get("a").getAsString());
    }

    @Nested
    @DisplayName("Method stamp() behaves correctly")
    class Stamp {
        @Test
        void stampIsEmptyWhenTheFolderIsMissing() throws ConfigException {
            assertFalse(source(folder.resolve("none")).stamp().isPresent());
        }
    }

    @Nested
    @DisplayName("Method read() behaves correctly")
    class Read {
        @Test
        void readReturnsJsonFilesInNameOrderAndSkipsBrokenOnes()
                throws ConfigException, IOException {
            Files.writeString(folder.resolve("b.json"), "{\"a\":\"second\"}");
            Files.writeString(folder.resolve("a.json"), "{\"a\":\"first\"}");
            Files.writeString(folder.resolve("c.json"), "{");
            Files.writeString(folder.resolve("d.txt"), "{\"a\":\"no\"}");

            assertEquals(List.of("first", "second"), source(folder).read());
        }
    }
}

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

/** Tests of {@link JsonDirectorySource}. */
class JsonDirectorySourceTest {
    /** A folder of its own for each test. */
    @TempDir Path folder;

    /** A source reading one text from each file. */
    private JsonDirectorySource<String> source(Path directory) {
        return new JsonDirectorySource<>(directory, o -> o.get("a").getAsString());
    }

    /** Cases for {@code stamp()}. */
    @Nested
    @DisplayName("Method stamp() behaves correctly")
    class Stamp {
        /** No shops folder is a normal install, not an error. */
        @Test
        void stampIsEmptyWhenTheFolderIsMissing() throws ConfigException {
            assertFalse(source(folder.resolve("none")).stamp().isPresent());
        }
    }

    /** Cases for {@code read()}. */
    @Nested
    @DisplayName("Method read() behaves correctly")
    class Read {
        /** One broken shop file must not hide the others. */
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

package com.equivalentaccess.shared.config.datasources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

/** Tests of one file in its layers. */
class LayeredFileDataSourceTest {
    /** The config folder. */
    @TempDir private Path folder;

    /** What the datapacks hold. */
    private final LowerLayersState datapacks = new LowerLayersState();

    /** The file {@code a.json}, read as text. */
    private LayeredFileDataSource<String> source() {
        return new LayeredFileDataSource<>(
                datapacks, "a.json", folder.resolve("a.json"), "{}", JsonObject::toString);
    }

    /** Puts a layer into the datapacks. */
    private void pack(String json) {
        datapacks.replace(
                Map.of("a.json", List.of(JsonParser.parseString(json).getAsJsonObject())),
                List.of());
    }

    /** Cases for {@code read()}. */
    @Nested
    @DisplayName("Method read() behaves correctly")
    class Read {
        /** Without any layer the content is empty. */
        @Test
        void readGivesEmptyContentWithoutLayers() throws ConfigException {
            assertEquals("{}", source().read());
        }

        /** A file may need more than an empty object to mean nothing. */
        @Test
        void readGivesTheAbsentContentWithoutLayers() throws ConfigException {
            LayeredFileDataSource<String> values =
                    new LayeredFileDataSource<>(
                            datapacks,
                            "v.json",
                            folder.resolve("v.json"),
                            "{\"values\":{}}",
                            JsonObject::toString);

            assertEquals("{\"values\":{}}", values.read());
        }

        /** The config file wins. */
        @Test
        void readLaysTheConfigFileOverTheDatapacks() throws ConfigException, IOException {
            pack("{\"a\":1,\"b\":2}");
            Files.writeString(folder.resolve("a.json"), "{\"b\":3}");

            assertEquals("{\"a\":1,\"b\":3}", source().read());
        }

        /** A removed file is empty content, as a missing one is. */
        @Test
        void readGivesEmptyContentForARemovedFile() throws ConfigException, IOException {
            pack("{\"a\":1}");
            Files.writeString(folder.resolve("a.json"), "{\"remove\":true}");

            assertEquals("{}", source().read());
        }

        /** A broken file is reported, so that the last good value stays. */
        @Test
        void readRefusesABrokenConfigFile() throws IOException {
            pack("{\"a\":1}");
            Files.writeString(folder.resolve("a.json"), "{");

            assertThrows(ConfigException.class, () -> source().read());
        }
    }

    /** Cases for {@code stamp()}. */
    @Nested
    @DisplayName("Method stamp() behaves correctly")
    class Stamp {
        /** A config file that comes is noticed. */
        @Test
        void stampChangesWhenTheConfigFileComes() throws ConfigException, IOException {
            long before = source().stamp().orElseThrow();
            Files.writeString(folder.resolve("a.json"), "{}");

            assertNotEquals(before, source().stamp().orElseThrow());
        }

        /** A reload of the datapacks is noticed. */
        @Test
        void stampChangesWithADatapackLoad() throws ConfigException {
            long before = source().stamp().orElseThrow();
            pack("{}");

            assertNotEquals(before, source().stamp().orElseThrow());
        }
    }
}

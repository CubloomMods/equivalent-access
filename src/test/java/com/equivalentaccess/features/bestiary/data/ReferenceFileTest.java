package com.equivalentaccess.features.bestiary.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.equivalentaccess.features.bestiary.domain.BestiaryRules;
import com.equivalentaccess.features.bestiary.domain.CreatureOverride;
import com.equivalentaccess.features.bestiary.domain.CreatureSettings;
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

/** Tests of {@link ReferenceFile}. */
class ReferenceFileTest {
    /** A config folder of its own for each test. */
    @TempDir Path folder;

    /** Cases for {@code write()}. */
    @Nested
    @DisplayName("Method write() behaves correctly")
    class Write {
        /** What is written can be pasted into a creature file and means the same. */
        @Test
        void writeUsesTheWordsACreatureFileReads() throws IOException {
            CreatureSettings warden =
                    BestiaryRules.DEFAULT.resolve(
                            "minecraft:warden", false, CreatureOverride.NOTHING);
            Path file = folder.resolve("bestiary/reference.json");

            ReferenceFile.write(
                    file, Map.of("minecraft:warden", warden), Map.of("minecraft:warden", 480L));

            JsonObject entry =
                    JsonParser.parseString(Files.readString(file))
                            .getAsJsonObject()
                            .getAsJsonObject("minecraft:warden");
            OverrideModel read = OverrideModel.fromJson(entry);
            assertEquals(List.of(), read.problems());
            assertEquals(
                    warden,
                    BestiaryRules.DEFAULT.resolve("minecraft:warden", false, read.override()));
        }

        /** A creature whose price was not learned is written without one. */
        @Test
        void writeLeavesOutAPriceItWasNotGiven() throws IOException {
            CreatureSettings cow =
                    BestiaryRules.DEFAULT.resolve("minecraft:cow", false, CreatureOverride.NOTHING);
            Path file = folder.resolve("reference.json");

            ReferenceFile.write(file, Map.of("minecraft:cow", cow), Map.of());

            JsonObject entry =
                    JsonParser.parseString(Files.readString(file))
                            .getAsJsonObject()
                            .getAsJsonObject("minecraft:cow");
            assertFalse(entry.has("_priceNow"));
        }
    }
}

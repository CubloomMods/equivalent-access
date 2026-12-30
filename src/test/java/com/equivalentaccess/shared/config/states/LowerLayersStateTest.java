package com.equivalentaccess.shared.config.states;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests of {@link LowerLayersState}. */
class LowerLayersStateTest {
    /** The config folder. */
    @TempDir private Path folder;

    /** The mod's one default. */
    private final JsonObject shipped = json("{\"a\":1}");

    /** An object written as text. */
    private static JsonObject json(String text) {
        return JsonParser.parseString(text).getAsJsonObject();
    }

    /** The state under test. */
    private LowerLayersState state() {
        return new LowerLayersState(Map.of("a.json", shipped), folder.resolve("defaults.json"));
    }

    /** Writes the switch file with a time of its own, so that a change is seen. */
    private void turn(String text, long time) throws IOException {
        Path file = Files.writeString(folder.resolve("defaults.json"), text);
        Files.setLastModifiedTime(file, FileTime.fromMillis(time));
    }

    /** Cases for {@code files()}. */
    @Nested
    @DisplayName("Method files() behaves correctly")
    class FilesOfAll {
        /** The defaults are there before any datapack load. */
        @Test
        void filesHoldTheDefaultsWithoutDatapacks() {
            assertEquals(Map.of("a.json", List.of(shipped)), state().files());
        }

        /** A datapack goes over the default, and a load without it takes it away. */
        @Test
        void filesLayDatapacksOverTheDefaults() {
            LowerLayersState state = state();
            JsonObject pack = json("{\"a\":2}");

            state.replace(Map.of("a.json", List.of(pack)), List.of());
            assertEquals(List.of(shipped, pack), state.files().get("a.json"));

            state.replace(Map.of(), List.of());
            assertEquals(List.of(shipped), state.files().get("a.json"));
        }

        /** The switch removes the defaults alone, and deleting it brings them back. */
        @Test
        void filesLeaveOutTheDefaultsWhileTheSwitchRemovesThem() throws IOException {
            LowerLayersState state = state();
            state.replace(Map.of("b.json", List.of(json("{}"))), List.of());

            turn("{\"remove\":true}", 1_000);
            assertEquals(Map.of("b.json", List.of(json("{}"))), state.files());

            Files.delete(folder.resolve("defaults.json"));
            assertEquals(List.of(shipped), state.files().get("a.json"));
        }

        /** A switch that does not say remove changes nothing. */
        @Test
        void filesKeepTheDefaultsUnderAnEmptySwitch() throws IOException {
            turn("{}", 1_000);

            assertEquals(List.of(shipped), state().files().get("a.json"));
        }
    }

    /** Cases for {@code stamp()}. */
    @Nested
    @DisplayName("Method stamp() behaves correctly")
    class Stamp {
        /** A saved switch and a datapack load are both noticed. */
        @Test
        void stampChangesWithTheSwitchAndWithALoad() throws IOException {
            LowerLayersState state = state();
            long before = state.stamp();

            turn("{\"remove\":true}", 1_000);
            long turned = state.stamp();
            state.replace(Map.of(), List.of());

            assertNotEquals(before, turned);
            assertNotEquals(turned, state.stamp());
        }
    }

    /** Cases for {@code unreadable()}. */
    @Nested
    @DisplayName("Method unreadable() behaves correctly")
    class Unreadable {
        /** A broken switch is named, and the defaults stay. */
        @Test
        void unreadableNamesABrokenSwitch() throws IOException {
            LowerLayersState state = state();
            turn("{", 1_000);

            assertEquals(
                    List.of(
                            folder.resolve("defaults.json")
                                    + ": cannot be read, is it valid JSON?"),
                    state.unreadable());
            assertEquals(List.of(shipped), state.files().get("a.json"));
        }

        /** A switch broken while it was on keeps the defaults off until it is put right. */
        @Test
        void unreadableKeepsTheLastAnswerUntilTheSwitchIsFixed() throws IOException {
            LowerLayersState state = state();
            turn("{\"remove\":true}", 1_000);
            assertEquals(Map.of(), state.files());

            turn("{", 2_000);
            assertEquals(Map.of(), state.files());

            turn("{}", 3_000);
            assertEquals(List.of(), state.unreadable());
            assertEquals(List.of(shipped), state.files().get("a.json"));
        }

        /** What a load could not read is kept. */
        @Test
        void unreadableKeepsWhatTheLoadCouldNotRead() {
            LowerLayersState state = state();

            state.replace(Map.of(), List.of("pack: not valid JSON"));

            assertEquals(List.of("pack: not valid JSON"), state.unreadable());
        }
    }
}

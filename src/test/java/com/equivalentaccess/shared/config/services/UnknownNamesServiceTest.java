package com.equivalentaccess.shared.config.services;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.config.datasources.DefaultFilesDataSource;
import com.equivalentaccess.shared.config.datasources.JsonResourceDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests of {@link UnknownNamesService} with the names the mod ships. */
class UnknownNamesServiceTest {
    /** The config folder. */
    @TempDir private Path folder;

    /** The service under test. */
    private UnknownNamesService service() {
        return new UnknownNamesService(
                folder,
                new JsonResourceDataSource<>(Constants.Config.KNOWN_NAMES, Function.identity()));
    }

    /** Writes a file of the config folder. */
    private Path write(String name, String text) throws IOException {
        Path file = folder.resolve(name);
        Files.createDirectories(file.getParent());
        return Files.writeString(file, text);
    }

    /** Cases for {@code problems()}. */
    @Nested
    @DisplayName("Method problems() behaves correctly")
    class Problems {
        /** Every default is known, so that a copy of one is never reported. */
        @Test
        void problemsOfEveryDefaultAreNone() throws ConfigException, IOException {
            for (var each :
                    DefaultFilesDataSource.shipped(
                                    Constants.Config.SHIPPED_DEFAULTS_ROOT,
                                    Constants.Config.SHIPPED_DEFAULTS)
                            .entrySet()) {
                write(each.getKey(), each.getValue());
            }

            assertEquals(List.of(), service().problems());
        }

        /** An old file and a misspelt setting are named. */
        @Test
        void problemsNameAnUnknownFileAndSetting() throws IOException {
            Path old = write("chronicle.json", "{}");
            Path stories =
                    write(
                            "chronicle/stories.json",
                            "{\"stories\":[{\"id\":\"farm\",\"basecost\":1}]}");

            assertEquals(
                    List.of(
                            old + ": the mod reads no file of this name",
                            stories + ": unknown setting 'stories[1].basecost'"),
                    service().problems());
        }

        /** The mod's own files, broken ones and what is no JSON file are passed over. */
        @Test
        void problemsPassOverGeneratedBrokenAndOtherFiles() throws IOException {
            write("generated/reports/values.json", "{}");
            write("chat_filters.json", "{");
            write("economy/values.json.tmp", "{}");

            assertEquals(List.of(), service().problems());
        }
    }
}

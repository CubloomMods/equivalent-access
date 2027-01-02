package com.equivalentaccess.features.bestiary.data.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.bestiary.domain.entities.CreatureOverrideEntity;
import com.equivalentaccess.shared.config.services.ConfigSourcesService;
import com.equivalentaccess.shared.config.states.LowerLayersState;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests of {@link JsonBestiaryRepository}. */
class JsonBestiaryRepositoryTest {
    /** A config folder of its own for each test. */
    @TempDir Path folder;

    /** The clock the repository reads. */
    private long now;

    /** A repository over the test's folder. */
    private JsonBestiaryRepository repository() {
        return new JsonBestiaryRepository(
                folder, new ConfigSourcesService(new LowerLayersState(), folder), () -> now);
    }

    /** Cases for {@code rules()}. */
    @Nested
    @DisplayName("Method rules() behaves correctly")
    class Rules {
        /** A missing file is the built-in rules and stays missing, and a broken edit is ignored. */
        @Test
        void rulesLeavesAMissingFileAndKeepsTheLastGoodRead() throws IOException {
            JsonBestiaryRepository repository = repository();
            assertEquals(10, repository.rules().killsToUnlock());
            Path file = folder.resolve("bestiary/settings.json");
            Files.createDirectories(folder.resolve("bestiary"));
            assertFalse(Files.exists(file));

            Files.writeString(file, "{\"killsToUnlock\": 4}");
            file.toFile().setLastModified(file.toFile().lastModified() + 5000);
            now += 2000;
            assertEquals(4, repository.rules().killsToUnlock());

            Files.writeString(file, "{");
            file.toFile().setLastModified(file.toFile().lastModified() + 10000);
            now += 2000;
            assertEquals(4, repository.rules().killsToUnlock());
        }
    }

    /** Cases for {@code create()} and {@code reports()}. */
    @Nested
    @DisplayName("Method create() behaves correctly")
    class Create {
        /** A new file says nothing, and an edited one is left alone. */
        @Test
        void createWritesAnEmptyFileOnlyOnce() throws IOException {
            assertEquals("bestiary/creatures/m/x.json", repository().create("m:x"));
            Path file = folder.resolve("bestiary/creatures/m/x.json");
            assertEquals("{}", Files.readString(file).strip());

            Files.writeString(file, "{\"price\": 5}");
            repository().create("m:x");

            assertEquals("{\"price\": 5}", Files.readString(file));
        }

        /** The shared file and each creature file are looked at. */
        @Test
        void reportsCoversTheSharedFileAndEveryCreatureFile() throws IOException {
            Files.createDirectories(folder.resolve("bestiary/creatures/m"));
            Files.writeString(folder.resolve("bestiary/settings.json"), "{\"oops\": 1}");
            Files.writeString(folder.resolve("bestiary/creatures/m/a.json"), "{");
            Files.writeString(
                    folder.resolve("bestiary/creatures/m/b.json"), "{\"trophy\": \"m:t\"}");
            Files.writeString(folder.resolve("bestiary/creatures/loose.json"), "{}");

            var reports = repository().reports();

            assertEquals(4, reports.size());
            assertEquals(1, reports.get(0).problems().size());
            assertTrue(reports.stream().anyMatch(r -> r.items().equals(java.util.List.of("m:t"))));
            assertEquals(3, reports.stream().filter(r -> !r.problems().isEmpty()).count());
        }
    }

    /** Cases for {@code override()}. */
    @Nested
    @DisplayName("Method override() behaves correctly")
    class Override_ {
        /** Asking about a creature writes no file. */
        @Test
        void overrideSaysNothingWithoutAFile() {
            assertEquals(CreatureOverrideEntity.NOTHING, repository().override("m:x"));
            assertFalse(Files.exists(folder.resolve("bestiary")));
        }

        /** A file added, broken and removed while the game runs. */
        @Test
        void overrideFollowsTheFileAndKeepsTheLastGoodOne() throws IOException {
            JsonBestiaryRepository repository = repository();
            repository.override("m:x");
            Path file = folder.resolve("bestiary/creatures/m/x.json");
            Files.createDirectories(folder.resolve("bestiary/creatures/m"));
            Files.writeString(file, "{\"price\": 5}");
            now += 2000;
            assertEquals(Optional.of(5L), repository.override("m:x").price());

            Files.writeString(file, "{");
            file.toFile().setLastModified(file.toFile().lastModified() + 5000);
            now += 2000;
            assertEquals(Optional.of(5L), repository.override("m:x").price());

            Files.delete(file);
            now += 2000;
            assertEquals(Optional.empty(), repository.override("m:x").price());
        }

        /** An id cannot reach outside the creature folder. */
        @Test
        void overrideIgnoresAnIdThatLeavesTheFolder() throws IOException {
            Files.writeString(folder.resolve("secret.json"), "{\"price\": 5}");

            assertTrue(repository().override("m:../../secret").price().isEmpty());
        }
    }

    /** Cases for {@code price()}. */
    @Nested
    @DisplayName("Method price() behaves correctly")
    class Price {
        /** A price replaces the percentage, and other settings stay. */
        @Test
        void priceWritesThePriceAndKeepsTheRest() throws IOException {
            JsonBestiaryRepository repository = repository();
            repository.create("m:x");
            Path file = folder.resolve("bestiary/creatures/m/x.json");
            Files.writeString(file, "{\"kills\": 3, \"pricePercent\": 200}");

            repository.price("m:x", Optional.of(500L), Optional.empty());

            CreatureOverrideEntity override = repository.override("m:x");
            assertEquals(Optional.of(500L), override.price());
            assertEquals(Optional.empty(), override.pricePercent());
            assertEquals(Optional.of(3), override.kills());
        }

        /** A percentage takes the fixed price out, and reading the file finds nothing wrong. */
        @Test
        void priceWithAPercentRemovesThePrice() throws IOException {
            JsonBestiaryRepository repository = repository();
            repository.price("m:x", Optional.of(500L), Optional.empty());

            repository.price("m:x", Optional.empty(), Optional.of(150));

            assertEquals(Optional.empty(), repository.override("m:x").price());
            assertEquals(Optional.of(150), repository.override("m:x").pricePercent());
            assertTrue(repository.reports().stream().allMatch(r -> r.problems().isEmpty()));
        }

        /** With neither, the file says nothing of the price. */
        @Test
        void priceWithNeitherClearsBoth() throws IOException {
            JsonBestiaryRepository repository = repository();
            repository.price("m:x", Optional.empty(), Optional.of(150));

            repository.price("m:x", Optional.empty(), Optional.empty());

            assertEquals(
                    "{}", Files.readString(folder.resolve("bestiary/creatures/m/x.json")).strip());
        }

        /** A file that cannot be read is left as it is. */
        @Test
        void priceWithABrokenFileThrowsAndKeepsIt() throws IOException {
            JsonBestiaryRepository repository = repository();
            repository.create("m:x");
            Path file = folder.resolve("bestiary/creatures/m/x.json");
            Files.writeString(file, "{");

            assertThrows(
                    IOException.class,
                    () -> repository.price("m:x", Optional.of(5L), Optional.empty()));
            assertEquals("{", Files.readString(file));
        }
    }
}

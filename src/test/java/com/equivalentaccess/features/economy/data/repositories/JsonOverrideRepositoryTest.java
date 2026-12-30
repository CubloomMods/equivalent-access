package com.equivalentaccess.features.economy.data.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.data.datasources.ValuesFileDataSource;
import com.equivalentaccess.features.economy.data.models.ValuesModel;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.TableLineEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests of {@link JsonOverrideRepository}. */
class JsonOverrideRepositoryTest {
    /** The file's text; null while there is none. */
    private final AtomicReference<String> file = new AtomicReference<>();

    /** The clock the repository reads. */
    private final AtomicLong time = new AtomicLong();

    /** Grows on each write, as a modification time does. */
    private long stamp;

    /** A repository over the pretend file. */
    private final JsonOverrideRepository repository =
            new JsonOverrideRepository(source(), files(Path.of("unused/values.json")), time::get);

    /** The values file at this path, with the folder {@code values} beside it. */
    private static ValuesFileDataSource files(Path main) {
        return new ValuesFileDataSource(main, main.resolveSibling("values"));
    }

    /** The pretend file as a config source. */
    private ConfigDataSource<ValuesModel> source() {
        return new ConfigDataSource<ValuesModel>() {
            /** A name for the log. */
            @Override
            public String name() {
                return "test";
            }

            /** Grows with each of the test's writes. */
            @Override
            public OptionalLong stamp() {
                return file.get() == null ? OptionalLong.empty() : OptionalLong.of(stamp);
            }

            /** Parses the test's text. */
            @Override
            public ValuesModel read() throws ConfigException {
                try {
                    return ValuesModel.fromJson(
                            JsonParser.parseString(file.get()).getAsJsonObject());
                } catch (RuntimeException ex) {
                    throw new ConfigException("bad", ex);
                }
            }
        };
    }

    /** Changes the file. */
    private void write(String json) {
        file.set(json);
        stamp++;
        time.addAndGet(5_000);
    }

    /** Cases for {@code get()}. */
    @Nested
    @DisplayName("Method get() behaves correctly")
    class Get {
        /** No file means no changes. */
        @Test
        void getWithNoFileReturnsNoChanges() {
            assertEquals(ValueOverridesEntity.NONE, repository.get());
        }

        /** A broken edit keeps the changes last read. */
        @Test
        void getAfterAWrongChangeKeepsTheLastGoodChanges() {
            write("{\"values\":{\"a:b\":3}}");
            ValueOverridesEntity read = repository.get();
            write("{}");

            assertSame(read, repository.get());
            assertEquals(Optional.of(3L), read.items().get("a:b").value());
        }
    }

    /** Cases for {@code change()}. */
    @Nested
    @DisplayName("Method change() behaves correctly")
    class Change {
        /** A folder for the tests that write real files. */
        @TempDir Path folder;

        /** A repository that writes to this file. */
        private JsonOverrideRepository over(Path path) {
            return new JsonOverrideRepository(source(), files(path), time::get);
        }

        /** The values object of a written file. */
        private JsonObject values(Path path) throws IOException {
            return JsonParser.parseString(Files.readString(path))
                    .getAsJsonObject()
                    .getAsJsonObject("values");
        }

        /** Setting and removing one entry leaves the rest of the file. */
        @Test
        void changeSetsAndRemovesAnEntryAndKeepsTheOthers() throws IOException {
            Path path = folder.resolve("values.json");
            Files.writeString(path, "{\"values\":{\"#a:t\":4,\"a:b\":1},\"note\":\"x\"}");

            assertTrue(over(path).change("a:c", Optional.of(9L)).isEmpty());
            assertTrue(over(path).change("a:b", Optional.empty()).isEmpty());

            assertEquals(JsonParser.parseString("{\"#a:t\":4,\"a:c\":9}"), values(path));
            assertTrue(Files.readString(path).contains("note"));
        }

        /** A missing file is created by the first change. */
        @Test
        void changeWithoutAFileWritesOne() throws IOException {
            Path path = folder.resolve("new/values.json");

            over(path).change("a:b", Optional.of(0L));

            assertEquals(0, values(path).get("a:b").getAsLong());
        }

        /** A file that cannot be read is not overwritten. */
        @Test
        void changeOfAnUnreadableFileFailsAndLeavesIt() throws IOException {
            Path path = folder.resolve("values.json");
            Files.writeString(path, "{ not json");

            assertEquals(
                    Failure.of(Enums.FailureReason.BROKEN),
                    over(path).change("a:b", Optional.of(1L)));
            assertEquals("{ not json", Files.readString(path));
        }

        /** Setting an item again replaces its value. */
        @Test
        void changeOverwritesAnEntry() throws IOException {
            Path path = folder.resolve("values.json");
            Files.writeString(path, "{\"values\":{\"a:b\":1}}");

            over(path).change("a:b", Optional.of(5L));

            assertEquals(5, values(path).get("a:b").getAsLong());
        }

        /** A file of another shape is refused. */
        @Test
        void changeOfAFileWithoutValuesFails() throws IOException {
            Path path = folder.resolve("values.json");
            Files.writeString(path, "{}");

            assertEquals(
                    Failure.of(Enums.FailureReason.BROKEN),
                    over(path).change("a:b", Optional.of(1L)));
        }

        /** A folder that cannot be made reports a failure. */
        @Test
        void changeThatCannotBeWrittenFails() throws IOException {
            Path blocker = Files.writeString(folder.resolve("blocker"), "a file, not a folder");

            assertEquals(
                    Failure.of(Enums.FailureReason.BROKEN),
                    over(blocker.resolve("values.json")).change("a:b", Optional.of(1L)));
        }

        /** Setting the value of an entry keeps what it teaches. */
        @Test
        void changeKeepsWhatAnObjectEntryTeaches() throws IOException {
            Path path = folder.resolve("values.json");
            Files.writeString(path, "{\"values\":{\"a:b\":{\"value\":1,\"learns\":false}}}");

            over(path).change("a:b", Optional.of(5L));

            assertEquals(
                    JsonParser.parseString("{\"a:b\":{\"value\":5,\"learns\":false}}"),
                    values(path));
        }

        /** An entry that only a datapack teaches is written as an object, so it is not dropped. */
        @Test
        void changeWritesAnObjectWhenADatapackTeachesTheItem() throws IOException {
            write("{\"values\":{\"a:b\":{\"learns\":\"c:d\"}}}");
            Path path = folder.resolve("values.json");

            over(path).change("a:b", Optional.of(5L));

            assertEquals(JsonParser.parseString("{\"a:b\":{\"value\":5}}"), values(path));
        }

        /** Rules that only a datapack writes are not dropped by setting a value. */
        @Test
        void changeWritesAnObjectWhenADatapackGivesRules() throws IOException {
            write("{\"values\":{\"a:b\":{\"by\":\"a:c\",\"times\":{\"1\":2}}}}");
            Path path = folder.resolve("values.json");

            over(path).change("a:b", Optional.of(5L));

            assertEquals(JsonParser.parseString("{\"a:b\":{\"value\":5}}"), values(path));
        }
    }

    /** Cases for {@code teach()}. */
    @Nested
    @DisplayName("Method teach() behaves correctly")
    class Teach {
        /** A folder for the files written. */
        @TempDir Path folder;

        /** What the file holds after teaching. */
        private String taught(String before, Optional<String> target) throws IOException {
            Path path = folder.resolve("values.json");
            Files.writeString(path, before);
            assertTrue(
                    new JsonOverrideRepository(source(), files(path), time::get)
                            .teach("a:b", target)
                            .isEmpty());
            return JsonParser.parseString(Files.readString(path))
                    .getAsJsonObject()
                    .get("values")
                    .toString();
        }

        /** A number becomes the object's value. */
        @Test
        void teachKeepsTheValueOfANumberEntry() throws IOException {
            assertEquals(
                    "{\"a:b\":{\"value\":7,\"learns\":false}}",
                    taught("{\"values\":{\"a:b\":7}}", Optional.empty()));
        }

        /** A new entry holds only what it teaches. */
        @Test
        void teachWithoutAnEntryWritesOnlyLearns() throws IOException {
            assertEquals(
                    "{\"a:b\":{\"learns\":\"c:d\"}}",
                    taught("{\"values\":{}}", Optional.of("c:d")));
        }

        /** A value only a datapack gives is carried over, not lost under the new entry. */
        @Test
        void teachCarriesADatapacksValue() throws IOException {
            write("{\"values\":{\"a:b\":3}}");

            assertEquals(
                    "{\"a:b\":{\"value\":3,\"learns\":false}}",
                    taught("{\"values\":{}}", Optional.empty()));
        }

        /** Teaching again keeps the value and replaces what was taught. */
        @Test
        void teachReplacesWhatAnObjectEntryTeaches() throws IOException {
            assertEquals(
                    "{\"a:b\":{\"value\":2,\"learns\":\"e:f\"}}",
                    taught(
                            "{\"values\":{\"a:b\":{\"value\":2,\"learns\":false}}}",
                            Optional.of("e:f")));
        }

        /** A file that cannot be read is left alone. */
        @Test
        void teachOfAnUnreadableFileFailsAndLeavesIt() throws IOException {
            Path path = folder.resolve("values.json");
            Files.writeString(path, "{ not json");

            assertEquals(
                    Failure.of(Enums.FailureReason.BROKEN),
                    new JsonOverrideRepository(source(), files(path), time::get)
                            .teach("a:b", Optional.empty()));
            assertEquals("{ not json", Files.readString(path));
        }
    }

    /** Cases for {@code price()}. */
    @Nested
    @DisplayName("Method price() behaves correctly")
    class Price {
        /** A folder for the files written. */
        @TempDir Path folder;

        /** A line is added to the values file over what another layer writes. */
        @Test
        void priceWritesTheLineIntoTheValuesFile() throws IOException {
            write("{\"values\":{\"a:b\":{\"by\":\"a:c\",\"prices\":{\"y\":1}}}}");
            Path path = folder.resolve("values.json");
            DataKeyEntity key = new DataKeyEntity("a:c", Optional.empty(), "id", "level");

            assertTrue(
                    new JsonOverrideRepository(source(), files(path), time::get)
                            .price(new TableLineEntity("a:b", key, false, "x", 9))
                            .isEmpty());

            assertEquals(
                    JsonParser.parseString(
                            "{\"values\":{\"a:b\":{\"by\":\"a:c\",\"prices\":{\"x\":9}}}}"),
                    JsonParser.parseString(Files.readString(path)));
        }
    }

    /** Cases for {@code fileOf()}. */
    @Nested
    @DisplayName("Method fileOf() behaves correctly")
    class FileOf {
        /** A folder for the files read. */
        @TempDir Path folder;

        /** A repository over {@code values.json} and {@code values/} in the folder. */
        private JsonOverrideRepository over() {
            return new JsonOverrideRepository(
                    source(), files(folder.resolve("values.json")), time::get);
        }

        /** Writes a file under the folder. */
        private Path write(String name, String json) throws IOException {
            Path path = folder.resolve(name);
            Files.createDirectories(path.getParent());
            return Files.writeString(path, json);
        }

        /** The winning file is named, and a broken one holds nothing. */
        @Test
        void fileOfNamesTheFileThatWins() throws IOException {
            write("values/a.json", "{\"values\":{\"a:b\":1,\"a:c\":1}}");
            write("values/b.json", "{ not json");
            write("values.json", "{\"values\":{\"a:b\":2}}");

            assertEquals(Optional.of("values.json"), over().fileOf("a:b"));
            assertEquals(Optional.of("values/a.json"), over().fileOf("a:c"));
            assertEquals(Optional.empty(), over().fileOf("a:d"));
        }

        /** A change goes to the file that has the entry. */
        @Test
        void changeAndTeachEditTheFileThatHasTheEntry() throws IOException {
            Path part = write("values/a.json", "{\"values\":{\"a:c\":1}}");

            over().change("a:c", Optional.of(7L));
            over().teach("a:c", Optional.empty());

            assertEquals(
                    JsonParser.parseString("{\"values\":{\"a:c\":{\"value\":7,\"learns\":false}}}"),
                    JsonParser.parseString(Files.readString(part)));
            assertFalse(Files.exists(folder.resolve("values.json")));
        }

        /** A change counts at once, without waiting for the next look at the files. */
        @Test
        void changeIsSeenAtOnce() {
            JsonOverrideRepositoryTest.this.write("{\"values\":{}}");
            JsonOverrideRepository repository = over();
            repository.get();
            // the pretend source now holds what the change writes, and no time passes
            file.set("{\"values\":{\"a:b\":7}}");
            stamp++;

            repository.change("a:b", Optional.of(7L));

            assertEquals(Optional.of(7L), repository.get().items().get("a:b").value());
        }

        /** Forgetting an entry takes it out of every file. */
        @Test
        void changeToNothingTakesTheEntryOutOfEveryFile() throws IOException {
            Path part = write("values/a.json", "{\"values\":{\"a:b\":1}}");
            Path main = write("values.json", "{\"values\":{\"a:b\":2}}");

            assertTrue(over().change("a:b", Optional.empty()).isEmpty());

            assertFalse(Files.readString(part).contains("a:b"));
            assertFalse(Files.readString(main).contains("a:b"));
        }
    }
}

package com.equivalentaccess.features.value.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.value.domain.ValueOverrides;
import com.equivalentaccess.shared.config.ConfigException;
import com.equivalentaccess.shared.config.ConfigSource;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JsonOverrideRepositoryTest {
    private final AtomicReference<String> file = new AtomicReference<>();
    private final AtomicLong time = new AtomicLong();
    private long stamp;

    private final JsonOverrideRepository repository =
            new JsonOverrideRepository(source(), new ValuesFile(Path.of("unused")), time::get);

    private ConfigSource<ValuesModel> source() {
        return new ConfigSource<ValuesModel>() {
            @Override
            public String name() {
                return "test";
            }

            @Override
            public OptionalLong stamp() {
                return file.get() == null ? OptionalLong.empty() : OptionalLong.of(stamp);
            }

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

    private void write(String json) {
        file.set(json);
        stamp++;
        time.addAndGet(5_000);
    }

    @Nested
    @DisplayName("Method get() behaves correctly")
    class Get {
        @Test
        void getWithNoFileReturnsNoChanges() {
            assertEquals(ValueOverrides.NONE, repository.get());
        }

        @Test
        void getAfterAWrongChangeKeepsTheLastGoodChanges() {
            write("{\"values\":{\"a:b\":3}}");
            ValueOverrides read = repository.get();
            write("{}");

            assertSame(read, repository.get());
            assertEquals(Map.of("a:b", 3L), read.items());
        }
    }

    @Nested
    @DisplayName("Method change() behaves correctly")
    class Change {
        @TempDir Path folder;

        private JsonOverrideRepository over(Path path) {
            return new JsonOverrideRepository(source(), new ValuesFile(path), time::get);
        }

        private JsonObject values(Path path) throws IOException {
            return JsonParser.parseString(Files.readString(path))
                    .getAsJsonObject()
                    .getAsJsonObject("values");
        }

        @Test
        void changeSetsAndRemovesAnEntryAndKeepsTheOthers() throws IOException {
            Path path = folder.resolve("values.json");
            Files.writeString(path, "{\"values\":{\"#a:t\":4,\"a:b\":1},\"note\":\"x\"}");

            assertTrue(over(path).change("a:c", Optional.of(9L)).isEmpty());
            assertTrue(over(path).change("a:b", Optional.empty()).isEmpty());

            assertEquals(JsonParser.parseString("{\"#a:t\":4,\"a:c\":9}"), values(path));
            assertTrue(Files.readString(path).contains("note"));
        }

        @Test
        void changeWithoutAFileWritesOne() throws IOException {
            Path path = folder.resolve("new/values.json");

            over(path).change("a:b", Optional.of(0L));

            assertEquals(0, values(path).get("a:b").getAsLong());
        }

        @Test
        void changeOfAnUnreadableFileFailsAndLeavesIt() throws IOException {
            Path path = folder.resolve("values.json");
            Files.writeString(path, "{ not json");

            assertEquals(
                    Failure.of(Enums.FailureReason.BROKEN),
                    over(path).change("a:b", Optional.of(1L)));
            assertEquals("{ not json", Files.readString(path));
        }

        @Test
        void changeOverwritesAnEntry() throws IOException {
            Path path = folder.resolve("values.json");
            Files.writeString(path, "{\"values\":{\"a:b\":1}}");

            over(path).change("a:b", Optional.of(5L));

            assertEquals(5, values(path).get("a:b").getAsLong());
        }

        @Test
        void changeOfAFileWithoutValuesFails() throws IOException {
            Path path = folder.resolve("values.json");
            Files.writeString(path, "{}");

            assertEquals(
                    Failure.of(Enums.FailureReason.BROKEN),
                    over(path).change("a:b", Optional.of(1L)));
        }

        @Test
        void changeThatCannotBeWrittenFails() throws IOException {
            Path blocker = Files.writeString(folder.resolve("blocker"), "a file, not a folder");

            assertEquals(
                    Failure.of(Enums.FailureReason.BROKEN),
                    over(blocker.resolve("values.json")).change("a:b", Optional.of(1L)));
        }
    }
}

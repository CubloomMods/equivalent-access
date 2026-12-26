package com.equivalentaccess.features.codex.data.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.codex.data.models.AccessModel;
import com.equivalentaccess.features.codex.domain.entities.AccessSettingsEntity;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.JsonParser;
import java.util.OptionalLong;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link JsonAccessRepository}. */
class JsonAccessRepositoryTest {
    /** The file's text; null while there is none. */
    private final AtomicReference<String> file = new AtomicReference<>();

    /** The clock the repository reads. */
    private final AtomicLong time = new AtomicLong();

    /** Grows on each write, as a modification time does. */
    private long stamp;

    /** A repository over the pretend file. */
    private final JsonAccessRepository repository = new JsonAccessRepository(source(), time::get);

    /** The pretend file as a config source. */
    private ConfigDataSource<AccessModel> source() {
        return new ConfigDataSource<AccessModel>() {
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
            public AccessModel read() throws ConfigException {
                try {
                    return AccessModel.fromJson(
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
    class Read {
        /** No file means every way is on. */
        @Test
        void getWithNoFileReturnsEveryWayOn() {
            assertEquals(new AccessSettingsEntity(true, true, true), repository.get());
        }

        /** A file broken from the start also leaves every way on. */
        @Test
        void getWithAWrongFileFromTheStartReturnsEveryWayOn() {
            write("{\"key\":\"no\"}");

            assertEquals(new AccessSettingsEntity(true, true, true), repository.get());
        }

        /** Fixing a broken file applies the new settings. */
        @Test
        void getAfterAWrongFileIsFixedReturnsTheNewValue() {
            write("{\"key\":\"no\"}");
            repository.get();
            write("{\"tablet\":false}");

            assertEquals(new AccessSettingsEntity(true, false, true), repository.get());
        }

        /** Breaking a good file keeps what was last read. */
        @Test
        void getAfterAWrongChangeKeepsTheLastGoodValue() {
            write("{\"key\":false}");
            assertEquals(new AccessSettingsEntity(true, true, false), repository.get());
            write("{\"key\":\"yes\"}");
            assertEquals(new AccessSettingsEntity(true, true, false), repository.get());
        }
    }
}

package com.equivalentaccess.features.economy.data.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.equivalentaccess.features.economy.data.models.EconomyModel;
import com.equivalentaccess.features.economy.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.domain.entities.MoneyEntity;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.JsonParser;
import java.util.OptionalLong;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link JsonEconomyRepository}. */
class JsonEconomyRepositoryTest {
    /** The file's text; null while there is none. */
    private final AtomicReference<String> file = new AtomicReference<>();

    /** The clock the repository reads. */
    private final AtomicLong time = new AtomicLong();

    /** Grows on each write, as a modification time does. */
    private long stamp;

    /** What the world says a sale pays. */
    private final AtomicInteger percent = new AtomicInteger(75);

    /** A repository over the pretend file. */
    private final JsonEconomyRepository repository =
            new JsonEconomyRepository(source(), time::get, percent::get);

    /** The pretend file as a config source. */
    private ConfigDataSource<EconomyModel> source() {
        return new ConfigDataSource<EconomyModel>() {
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
            public EconomyModel read() throws ConfigException {
                try {
                    return EconomyModel.fromJson(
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
        /** No file means the mod's coins. */
        @Test
        void getWithNoFileReturnsTheDefaultCoins() {
            assertEquals(new EconomySettingsEntity(75), repository.get());
        }

        /** The percentage is the world's, read each time. */
        @Test
        void getFollowsTheWorldsPercentage() {
            percent.set(40);

            assertEquals(40, repository.get().sellPercent());
        }

        /** A broken edit keeps the coins last read. */
        @Test
        void getAfterAWrongChangeKeepsTheLastGoodCoins() {
            write("{\"money\":{\"coins\":[{\"name\":\"gem\",\"worth\":1,\"symbol\":\"G\"}]}}");
            MoneyEntity read = repository.get().money();
            assertNotEquals(MoneyEntity.DEFAULT, read);

            write("not json");

            assertEquals(read, repository.get().money());
        }
    }
}

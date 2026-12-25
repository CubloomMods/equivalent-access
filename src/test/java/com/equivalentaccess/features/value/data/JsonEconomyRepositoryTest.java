package com.equivalentaccess.features.value.data;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.value.domain.EconomySettings;
import com.equivalentaccess.shared.config.ConfigException;
import com.equivalentaccess.shared.config.ConfigSource;
import com.google.gson.JsonParser;
import java.util.OptionalLong;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class JsonEconomyRepositoryTest {
    private final AtomicReference<String> file = new AtomicReference<>();
    private final AtomicLong time = new AtomicLong();
    private long stamp;

    private final JsonEconomyRepository repository = new JsonEconomyRepository(source(), time::get);

    private ConfigSource<EconomyModel> source() {
        return new ConfigSource<EconomyModel>() {
            @Override
            public String name() {
                return "test";
            }

            @Override
            public OptionalLong stamp() {
                return file.get() == null ? OptionalLong.empty() : OptionalLong.of(stamp);
            }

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

    private void write(String json) {
        file.set(json);
        stamp++;
        time.addAndGet(5_000);
    }

    @Nested
    @DisplayName("Method get() behaves correctly")
    class Read {
        @Test
        void readWithNoFileReturnsTheStartingValue() {
            assertEquals(new EconomySettings(100, 75), repository.get());
        }

        @Test
        void readAfterAWrongChangeKeepsTheLastGoodValue() {
            write("{\"buyPercent\":90,\"sellPercent\":40}");
            assertEquals(new EconomySettings(90, 40), repository.get());
            write("{\"buyPercent\":0,\"sellPercent\":40}");
            assertEquals(new EconomySettings(90, 40), repository.get());
        }
    }
}

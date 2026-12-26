package com.equivalentaccess.features.codex.data;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.codex.domain.AccessSettings;
import com.equivalentaccess.shared.config.ConfigException;
import com.equivalentaccess.shared.config.ConfigSource;
import com.google.gson.JsonParser;
import java.util.OptionalLong;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class JsonAccessRepositoryTest {
    private final AtomicReference<String> file = new AtomicReference<>();
    private final AtomicLong time = new AtomicLong();
    private long stamp;

    private final JsonAccessRepository repository = new JsonAccessRepository(source(), time::get);

    private ConfigSource<AccessModel> source() {
        return new ConfigSource<AccessModel>() {
            @Override
            public String name() {
                return "test";
            }

            @Override
            public OptionalLong stamp() {
                return file.get() == null ? OptionalLong.empty() : OptionalLong.of(stamp);
            }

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

    private void write(String json) {
        file.set(json);
        stamp++;
        time.addAndGet(5_000);
    }

    @Nested
    @DisplayName("Method get() behaves correctly")
    class Read {
        @Test
        void getWithNoFileReturnsEveryWayOn() {
            assertEquals(new AccessSettings(true, true, true), repository.get());
        }

        @Test
        void getWithAWrongFileFromTheStartReturnsEveryWayOn() {
            write("{\"key\":\"no\"}");

            assertEquals(new AccessSettings(true, true, true), repository.get());
        }

        @Test
        void getAfterAWrongFileIsFixedReturnsTheNewValue() {
            write("{\"key\":\"no\"}");
            repository.get();
            write("{\"tablet\":false}");

            assertEquals(new AccessSettings(true, false, true), repository.get());
        }

        @Test
        void getAfterAWrongChangeKeepsTheLastGoodValue() {
            write("{\"key\":false}");
            assertEquals(new AccessSettings(true, true, false), repository.get());
            write("{\"key\":\"yes\"}");
            assertEquals(new AccessSettings(true, true, false), repository.get());
        }
    }
}

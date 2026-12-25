package com.equivalentaccess.features.value.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.equivalentaccess.features.value.domain.ValueOverrides;
import com.equivalentaccess.shared.config.ConfigException;
import com.equivalentaccess.shared.config.ConfigSource;
import com.google.gson.JsonParser;
import java.util.Map;
import java.util.OptionalLong;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class JsonOverrideRepositoryTest {
    private final AtomicReference<String> file = new AtomicReference<>();
    private final AtomicLong time = new AtomicLong();
    private long stamp;

    private final JsonOverrideRepository repository =
            new JsonOverrideRepository(source(), time::get);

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
}

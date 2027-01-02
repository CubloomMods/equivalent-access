package com.equivalentaccess.shared.chat.data.repositories;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.shared.chat.data.models.ChatFilterModel;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import java.util.List;
import java.util.OptionalLong;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link JsonChatFilterRepository}. */
class JsonChatFilterRepositoryTest {
    /** A source that hides lines with "spam", or fails when broken. */
    private static ConfigDataSource<ChatFilterModel> source(boolean broken) {
        return new ConfigDataSource<>() {
            /** Test double name. */
            @Override
            public String name() {
                return "chat_filters.json";
            }

            /** Test double: never changes. */
            @Override
            public OptionalLong stamp() {
                return OptionalLong.of(1);
            }

            /** Test double: one filter, or a failure. */
            @Override
            public ChatFilterModel read() throws ConfigException {
                if (broken) throw new ConfigException("broken", new IllegalStateException());
                return new ChatFilterModel(List.of("spam"));
            }
        };
    }

    /** Cases for {@code get()}. */
    @Nested
    @DisplayName("Method get() behaves correctly")
    class Get {
        /** The filters of the source are the ones applied. */
        @Test
        void getReturnsTheFiltersOfTheSource() {
            JsonChatFilterRepository repository =
                    new JsonChatFilterRepository(source(false), () -> 0);

            assertTrue(repository.get().hides("some spam here"));
            assertFalse(repository.get().hides("a normal line"));
        }

        /** A source that cannot be read hides nothing. */
        @Test
        void getWithABrokenSourceHidesNothing() {
            JsonChatFilterRepository repository =
                    new JsonChatFilterRepository(source(true), () -> 0);

            assertFalse(repository.get().hides("some spam here"));
        }
    }
}

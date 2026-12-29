package com.equivalentaccess.features.economy.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link DataKeyEntity}. */
class DataKeyEntityTest {
    /** Cases for {@code label()}. */
    @Nested
    @DisplayName("Method label() behaves correctly")
    class Label {
        /** The field follows the component when there is one. */
        @Test
        void labelNamesTheComponentAndItsField() {
            assertEquals("a:b", new DataKeyEntity("a:b", Optional.empty()).label());
            assertEquals("a:b c", new DataKeyEntity("a:b", Optional.of("c")).label());
        }
    }
}

package com.equivalentaccess.features.economy.value.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ChangeValueUseCase}. */
class ChangeValueUseCaseTest {
    /** The changes asked for. */
    private final List<String> changes = new ArrayList<>();

    /** What the editor answers. */
    private Optional<Failure> answer = Optional.empty();

    /** Writes changes into the test's list. */
    private final ChangeValueUseCase change =
            new ChangeValueUseCase((itemId, value) -> {
                changes.add(itemId + " " + value);
                return answer;
            });

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** The item and value reach the editor. */
        @Test
        void executeChangesTheItemWithTheCorrectParameters() {
            change.execute(new ChangeValueParams("a:b", Optional.of(3L)));
            change.execute(new ChangeValueParams("a:b", Optional.empty()));

            assertEquals(List.of("a:b Optional[3]", "a:b Optional.empty"), changes);
        }

        /** The editor's failure comes back. */
        @Test
        void executeReturnsTheFailureOfTheChange() {
            answer = Failure.of(Enums.FailureReason.BROKEN);

            assertEquals(answer, change.execute(new ChangeValueParams("a:b", Optional.of(1L))));
        }
    }
}

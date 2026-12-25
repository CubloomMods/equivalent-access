package com.equivalentaccess.features.value.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ChangeValueUseCaseTest {
    private final List<String> changes = new ArrayList<>();
    private Optional<Failure> answer = Optional.empty();

    private final ChangeValueUseCase change =
            new ChangeValueUseCase((itemId, value) -> {
                changes.add(itemId + " " + value);
                return answer;
            });

    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        @Test
        void executeChangesTheItemWithTheCorrectParameters() {
            change.execute(new ChangeValueParams("a:b", Optional.of(3L)));
            change.execute(new ChangeValueParams("a:b", Optional.empty()));

            assertEquals(List.of("a:b Optional[3]", "a:b Optional.empty"), changes);
        }

        @Test
        void executeReturnsTheFailureOfTheChange() {
            answer = Failure.of(Enums.FailureReason.BROKEN);

            assertEquals(answer, change.execute(new ChangeValueParams("a:b", Optional.of(1L))));
        }
    }
}

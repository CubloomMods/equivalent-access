package com.equivalentaccess.features.milestones.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.milestones.data.models.MilestoneSetModel;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link MilestoneSetEntity}. */
class MilestoneSetEntityTest {
    /** Reads the text as a milestones file. */
    private static MilestoneSetEntity set(String text) {
        return MilestoneSetModel.fromJson(JsonParser.parseString(text).getAsJsonObject())
                .toEntity();
    }

    /** Cases for {@code pending()}. */
    @Nested
    @DisplayName("Method pending() behaves correctly")
    class PendingCalls {
        /** Passes look only at the kind of milestone they check and skip reached ones. */
        @Test
        void pendingReturnsOnlyUnreachedMilestonesOfTheCheckedKinds() {
            MilestoneSetEntity s =
                    set(
                            "{\"facts\":{\"w\":\"p\"},\"milestones\":["
                                    + "{\"id\":\"stat\",\"coins\":1},{\"id\":\"data\",\"requires\":[{\"fact\":\"w\",\"min\":1}]},{\"id\":\"done\",\"coins\":2}]}");
            assertEquals(
                    List.of("stat", "done"),
                    s.pending(Set.of(), true, false).stream().map(MilestoneEntity::id).toList());
            assertEquals(
                    List.of("data"),
                    s.pending(Set.of(), false, true).stream().map(MilestoneEntity::id).toList());
            assertEquals(
                    List.of("stat", "data"),
                    s.pending(Set.of("done"), true, true).stream()
                            .map(MilestoneEntity::id)
                            .toList());
            assertTrue(s.pending(Set.of("stat", "data", "done"), true, true).isEmpty());
            assertTrue(s.pending(Set.of(), false, false).isEmpty());
        }
    }
}

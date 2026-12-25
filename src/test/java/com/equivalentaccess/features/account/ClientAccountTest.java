package com.equivalentaccess.features.account;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ClientAccountTest {
    @Nested
    @DisplayName("Method setLearned() behaves correctly")
    class SetLearned {
        @Test
        void setLearnedKeepsACopyAndRaisesTheRevision() {
            ClientAccount account = new ClientAccount();
            List<String> ids = new ArrayList<>(List.of("a:a"));
            account.setLearned(ids);
            ids.add("a:b");

            assertEquals(Set.of("a:a"), account.learned());
            assertEquals(1, account.revision());
        }
    }
}

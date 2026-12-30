package com.equivalentaccess.features.skills.data.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.skills.data.parsers.SchoolParser;
import com.equivalentaccess.features.skills.domain.entities.SchoolEntity;
import com.equivalentaccess.shared.config.datasources.LayeredDirectoryDataSource;
import com.equivalentaccess.shared.config.states.LowerLayersState;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests of {@link JsonSchoolRepository}. */
class JsonSchoolRepositoryTest {
    /** The config folder of a test. */
    @TempDir Path folder;

    /** The ids of the schools read from the folder. */
    private List<String> ids(Path schools) {
        return new JsonSchoolRepository(
                        new LayeredDirectoryDataSource<>(
                                new LowerLayersState(), "skills", schools, SchoolParser::parse),
                        () -> 0)
                .all().stream().map(SchoolEntity::id).toList();
    }

    @Nested
    @DisplayName("Method all() behaves correctly")
    class All {
        @Test
        void allListsSchoolsByOrderAndKeepsThemWhenOneFileIsBroken() throws IOException {
            Files.writeString(
                    folder.resolve("b.json"), "{\"order\": 1, \"ranks\": [{\"id\": \"r\"}]}");
            Files.writeString(
                    folder.resolve("a.json"), "{\"order\": 2, \"ranks\": [{\"id\": \"r\"}]}");
            Files.writeString(folder.resolve("broken.json"), "{");
            Files.writeString(folder.resolve("empty.json"), "{}");
            assertEquals(List.of("b", "a"), ids(folder));
        }

        @Test
        void allIsEmptyWithoutAFolder() {
            assertEquals(List.of(), ids(folder.resolve("missing")));
        }
    }
}

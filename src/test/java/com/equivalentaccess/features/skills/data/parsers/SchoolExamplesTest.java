package com.equivalentaccess.features.skills.data.parsers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.skills.data.models.SchoolModel;
import com.equivalentaccess.shared.config.datasources.ExampleFilesDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests that {@link SchoolParser} reads every shipped example school. */
class SchoolExamplesTest {
    @Nested
    @DisplayName("Method parse() behaves correctly")
    class Parse {
        @Test
        void parseReadsEveryShippedSchoolWithoutAProblem() throws ConfigException {
            Map<String, String> examples =
                    ExampleFilesDataSource.withShipped(
                            Map.of(),
                            Constants.Config.SHIPPED_EXAMPLES_ROOT,
                            Constants.Config.SHIPPED_EXAMPLES.stream()
                                    .filter(name -> name.startsWith("skills/"))
                                    .toList());
            assertEquals(6, examples.size());
            examples.forEach((name, json) -> {
                SchoolModel model =
                        SchoolParser.parse(name, JsonParser.parseString(json).getAsJsonObject());
                assertEquals(List.of(), model.problems(), name);
                assertEquals(3, model.entity().ranks().size(), name);
                var skills =
                        model.entity().ranks().stream().flatMap(r -> r.skills().stream()).toList();
                assertEquals(8, skills.size(), name);
                assertEquals(8, skills.stream().map(s -> s.id()).distinct().count(), name);
                assertTrue(
                        model.entity().ranks().stream()
                                .flatMap(r -> r.skills().stream())
                                .allMatch(s -> s.reapply() && !s.commands().isEmpty()),
                        name);
            });
        }
    }
}

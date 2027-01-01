package com.equivalentaccess.features.skills.data.parsers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.skills.data.models.SchoolModel;
import com.equivalentaccess.features.skills.domain.entities.SkillEffectEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillRequirementEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillTextEntity;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SchoolParser}. */
class SchoolParserTest {
    /** Parses the school file "water" of this text. */
    private static SchoolModel parse(String json) {
        return SchoolParser.parse("water", JsonParser.parseString(json).getAsJsonObject());
    }

    @Nested
    @DisplayName("Method parse() behaves correctly")
    class Parse {
        @Test
        void parseReadsEveryPartOfASchool() {
            SchoolModel model =
                    parse(
                            """
                            {"name": "Water", "color": "#3C80C8", "order": 2,
                             "facts": {"know": "a.b"},
                             "ranks": [{"id": "one", "name": "I",
                               "seal": {"price": 5, "verify": [{"fact": "know", "min": 10}]},
                               "skills": [{"id": "ball", "icon": "minecraft:snowball", "price": 7,
                                 "commands": ["say hi"], "reapply": true, "also": "wind"}]}]}
                            """);
            SkillEntity ball = model.entity().ranks().get(0).skills().get(0);
            assertEquals(List.of(), model.problems());
            assertEquals("water", model.entity().id());
            assertEquals(0xFF3C80C8, model.entity().color());
            assertEquals(1, model.entity().ranks().get(0).seal().orElseThrow().verify().size());
            assertEquals("{\"id\":\"minecraft:snowball\",\"count\":1}", ball.iconJson());
            assertEquals(List.of("say hi"), ball.commands());
            assertTrue(ball.reapply());
            assertEquals("wind", ball.also().orElseThrow());
        }

        @Test
        void parseLeavesOutRanksAndSkillsBeyondTheLimits() {
            String skills =
                    IntStream.range(0, 17)
                            .mapToObj(i -> "{\"id\": \"s" + i + "\"}")
                            .collect(Collectors.joining(","));
            String ranks =
                    "{\"id\": \"r\", \"skills\": ["
                            + skills
                            + "]}"
                            + IntStream.range(0, Constants.Skills.MAX_RANKS)
                                    .mapToObj(i -> ",{\"id\": \"r" + i + "\"}")
                                    .collect(Collectors.joining());
            SchoolModel model = parse("{\"ranks\": [" + ranks + "]}");
            assertEquals(Constants.Skills.MAX_RANKS, model.entity().ranks().size());
            assertEquals(
                    Constants.Skills.MAX_SKILLS, model.entity().ranks().get(0).skills().size());
            assertEquals(2, model.problems().size());
        }

        @Test
        void parseReadsTheEffectsAndNoteIconOfASkill() {
            SchoolModel model =
                    parse(
                            """
                            {"ranks": [{"id": "a", "skills": [{"id": "s",
                              "noteIcon": "minecraft:lapis_lazuli",
                              "effects": [{"icon": "minecraft:snowball", "text": "Cold"},
                                          {"text": "Plain"}]}]}]}
                            """);
            SkillTextEntity text = model.entity().skill("s").orElseThrow().text();
            assertEquals(List.of(), model.problems());
            assertEquals("{\"id\":\"minecraft:lapis_lazuli\",\"count\":1}", text.noteIconJson());
            assertEquals(
                    List.of("Cold", "Plain"),
                    text.effects().stream().map(SkillEffectEntity::text).toList());
            assertEquals(
                    "{\"id\":\"minecraft:book\",\"count\":1}", text.effects().get(1).iconJson());
        }

        @Test
        void parseLeavesOutAnEffectWithoutATextAndReportsIt() {
            SchoolModel model =
                    parse(
                            """
                            {"ranks": [{"id": "a", "skills": [{"id": "s",
                              "effects": [{"icon": "minecraft:snowball"}]}]}]}
                            """);
            SkillTextEntity text = model.entity().skill("s").orElseThrow().text();
            assertEquals(List.of(), text.effects());
            assertEquals("", text.noteIconJson());
            assertEquals(1, model.problems().size());
        }

        @Test
        void parseTreatsAnEmptyNoteIconAsNoneAndKeepsAWrittenStack() {
            SchoolModel model =
                    parse(
                            """
                            {"ranks": [{"id": "a", "skills": [
                              {"id": "none", "noteIcon": ""},
                              {"id": "stack", "noteIcon": {"id": "minecraft:snowball", "count": 2}}
                            ]}]}
                            """);
            assertEquals("", model.entity().skill("none").orElseThrow().text().noteIconJson());
            assertEquals(
                    "{\"id\":\"minecraft:snowball\",\"count\":2}",
                    model.entity().skill("stack").orElseThrow().text().noteIconJson());
        }

        @Test
        void parseReadsTheIconOfARequirementAsAnIdOrAStack() {
            SchoolModel model =
                    parse(
                            """
                            {"ranks": [{"id": "a", "skills": [{"id": "s", "requires": [
                              {"stat": "walked", "min": 1, "icon": "minecraft:snowball"},
                              {"stat": "killed", "min": 1,
                               "icon": {"id": "minecraft:stick", "count": 2}},
                              {"stat": "walked", "min": 2}
                            ]}]}]}
                            """);
            assertEquals(
                    List.of("minecraft:snowball", "{\"id\":\"minecraft:stick\",\"count\":2}", ""),
                    model.entity().skill("s").orElseThrow().requires().stream()
                            .map(SkillRequirementEntity::icon)
                            .toList());
        }

        @Test
        void parseKeepsTheFirstOfTwoRanksWithOneId() {
            SchoolModel model =
                    parse(
                            """
                            {"ranks": [{"id": "a", "name": "first"},
                              {"id": "a", "name": "second", "skills": [{"id": "s"}]}]}
                            """);
            assertEquals(1, model.entity().ranks().size());
            assertEquals("a", model.entity().ranks().get(0).id());
            assertEquals("first", model.entity().ranks().get(0).name());
            assertEquals(Optional.empty(), model.entity().skill("s"));
            assertEquals(1, model.problems().size());
        }

        @Test
        void parseRefusesARankWithoutAnId() {
            assertThrows(RuntimeException.class, () -> parse("{\"ranks\": [{}]}"));
        }

        @Test
        void parseReportsRepeatedSkillsUnknownPrerequisitesAndBadColours() {
            SchoolModel model =
                    parse(
                            """
                            {"color": "blue", "ranks": [{"id": "one", "skills": [
                              {"id": "a", "after": ["nothing"]}, {"id": "a"}]}]}
                            """);
            assertEquals(3, model.problems().size());
            assertEquals(List.of(), model.entity().ranks().get(0).skills().get(0).after());
        }

        @Test
        void parseReadsThePacksButtonAndReportsAHalfWrittenOne() {
            SchoolModel model =
                    parse(
                            """
                            {"ranks": [{"id": "one", "skills": [
                              {"id": "a", "button": {"label": "Go", "school": "b"}},
                              {"id": "b", "button": {"label": "Say", "commands": ["say hi"]}},
                              {"id": "c", "button": {"label": "Nothing"}}]}]}
                            """);
            List<SkillEntity> skills = model.entity().ranks().get(0).skills();
            assertEquals("b", skills.get(0).button().orElseThrow().school());
            assertEquals(List.of("say hi"), skills.get(1).button().orElseThrow().commands());
            assertTrue(skills.get(2).button().isEmpty());
            assertEquals(1, model.problems().size());
        }

        @Test
        void parseDropsTheCommandsOfAButtonThatOpensASchool() {
            SchoolModel model =
                    parse(
                            """
                            {"ranks": [{"id": "one", "skills": [{"id": "a",
                              "button": {"label": "Go", "school": "b", "commands": ["x"]}}]}]}
                            """);
            assertEquals(
                    List.of(),
                    model.entity()
                            .ranks()
                            .get(0)
                            .skills()
                            .get(0)
                            .button()
                            .orElseThrow()
                            .commands());
            assertEquals(1, model.problems().size());
        }

        @Test
        void parseRefusesASkillWithoutAnId() {
            assertThrows(RuntimeException.class, () -> parse("{\"ranks\": [{\"skills\": [{}]}]}"));
        }

        @Test
        void parseRefusesAConditionOnAnUndeclaredFact() {
            assertThrows(
                    IllegalArgumentException.class,
                    () ->
                            parse(
                                    "{\"ranks\": [{\"id\": \"r\", \"skills\": [{\"id\": \"a\","
                                            + "\"requires\": [{\"fact\": \"x\", \"min\": 1}]}]}]}"));
        }
    }
}

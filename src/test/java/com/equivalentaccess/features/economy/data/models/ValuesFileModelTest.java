package com.equivalentaccess.features.economy.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.TableLineEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ValuesFileModel}. */
class ValuesFileModelTest {
    /** A file with these entries, written with single quotes. */
    private static ValuesFileModel file(String entries) {
        return new ValuesFileModel(
                JsonParser.parseString("{'values':" + entries + "}").getAsJsonObject());
    }

    /** Cases for {@code setValue()}. */
    @Nested
    @DisplayName("Method setValue() behaves correctly")
    class SetValue {
        /** A plain entry stays a number, unless other files say more of it. */
        @Test
        void setValueWritesANumberOrAnObject() {
            ValuesFileModel file = file("{'a:b':1}");

            file.setValue("a:b", 2, false);
            file.setValue("a:c", 3, true);

            assertEquals(file("{'a:b':2,'a:c':{'value':3}}"), file);
        }
    }

    /** Cases for {@code setLine()}. */
    @Nested
    @DisplayName("Method setLine() behaves correctly")
    class SetLine {
        /** The line for {@code x} at 9, of a table or a list over {@code a:c}. */
        private TableLineEntity line(boolean list) {
            DataKeyEntity key = new DataKeyEntity("a:c", Optional.empty(), "id", "level");
            return new TableLineEntity("a:b", key, list, "x", 9);
        }

        /** The entry as merged from all layers. */
        private Optional<JsonElement> merged(String entry) {
            return Optional.of(JsonParser.parseString(entry));
        }

        /** The other lines of the table stay as they were. */
        @Test
        void setLineChangesOneLine() {
            String entry = "{'by':'a:c','prices':{'x':1,'y':2}}";
            ValuesFileModel file = file("{'a:b':" + entry + "}");

            assertTrue(file.setLine(line(false), merged(entry), Optional.empty()));

            assertEquals(file("{'a:b':{'by':'a:c','prices':{'x':9,'y':2}}}"), file);
        }

        /** An entry another file writes gets only the line, and what reads it. */
        @Test
        void setLineWritesOnlyTheLineOverAnotherFilesTable() {
            ValuesFileModel file = file("{}");

            file.setLine(line(false), merged("{'by':'a:c','prices':{'y':2}}"), Optional.empty());

            assertEquals(file("{'a:b':{'by':'a:c','prices':{'x':9}}}"), file);
        }

        /** A plain value stays beside the new table. */
        @Test
        void setLineStartsATableBesideTheValue() {
            ValuesFileModel file = file("{'a:b':5}");

            file.setLine(line(true), merged("5"), Optional.of(5L));

            assertEquals(file("{'a:b':{'value':5,'each':'a:c','prices':{'x':9}}}"), file);
        }

        /** A name listed under a price leaves that list. */
        @Test
        void setLineTakesTheNameOutOfAPriceGroup() {
            String entry = "{'by':'a:c','prices':{'1':['x','y'],'2':['z']}}";
            ValuesFileModel file = file("{'a:b':" + entry + "}");

            file.setLine(line(false), merged(entry), Optional.empty());

            assertEquals(file("{'a:b':{'by':'a:c','prices':{'1':['y'],'2':['z'],'x':9}}}"), file);
        }

        /** A group that empties over other layers is taken out by saying so. */
        @Test
        void setLineRemovesAnEmptiedGroup() {
            ValuesFileModel file = file("{}");

            file.setLine(
                    line(false), merged("{'by':'a:c','prices':{'1':['x']}}"), Optional.empty());

            assertEquals(file("{'a:b':{'by':'a:c','prices':{'1':{'remove':true},'x':9}}}"), file);
        }

        /** Of a price for each level only the first changes. */
        @Test
        void setLineChangesTheFirstLevel() {
            String entry = "{'each':'a:c','prices':{'x':[1,2]}}";
            ValuesFileModel file = file("{'a:b':" + entry + "}");

            file.setLine(line(true), merged(entry), Optional.empty());

            assertEquals(file("{'a:b':{'each':'a:c','prices':{'x':[9,2]}}}"), file);
        }

        /** A list of rules is copied whole, and gets a rule when none reads the data. */
        @Test
        void setLineEditsAListOfRules() {
            String entry = "{'rules':[{'by':'a:d','prices':{'y':1}}]}";
            ValuesFileModel file = file("{}");

            file.setLine(line(false), merged(entry), Optional.empty());

            assertEquals(
                    file(
                            "{'a:b':{'rules':[{'by':'a:d','prices':{'y':1}},"
                                    + "{'by':'a:c','prices':{'x':9}}]}}"),
                    file);
        }

        /** A multiplier or another path over the same data is not the table. */
        @Test
        void setLineAddsATableBesideRulesThatDoNotTakeIt() {
            String entry =
                    "{'rules':[{'by':'a:c','times':{'1':2}},"
                            + "{'by':'a:c','field':'f','prices':{'y':1}}]}";
            ValuesFileModel file = file("{}");

            file.setLine(line(false), merged(entry), Optional.empty());

            assertEquals(
                    file(
                            "{'a:b':{'rules':[{'by':'a:c','times':{'1':2}},"
                                    + "{'by':'a:c','field':'f','prices':{'y':1}},"
                                    + "{'by':'a:c','prices':{'x':9}}]}}"),
                    file);
        }

        /** Of rules over the same data, the one of the line's kind and words is written. */
        @Test
        void setLineWritesTheRuleOfTheSameKindAndWords() {
            String entry =
                    "{'rules':[{'each':'a:c','prices':{'y':1}},"
                            + "{'by':'a:c','name':'n','prices':{'y':1}},"
                            + "{'by':'a:c','prices':{'y':1}}]}";
            ValuesFileModel file = file("{}");

            file.setLine(line(false), merged(entry), Optional.empty());

            assertEquals(
                    file(
                            "{'a:b':{'rules':[{'each':'a:c','prices':{'y':1}},"
                                    + "{'by':'a:c','name':'n','prices':{'y':1}},"
                                    + "{'by':'a:c','prices':{'y':1,'x':9}}]}}"),
                    file);
        }

        /** One rule written beside the value leaves no place for another. */
        @Test
        void setLineRefusesASecondRuleBesideAnInlineOne() {
            String entry = "{'by':'a:d','prices':{'y':1}}";
            ValuesFileModel file = file("{'a:b':" + entry + "}");

            assertFalse(file.setLine(line(false), merged(entry), Optional.empty()));
            assertEquals(file("{'a:b':" + entry + "}"), file);
        }
    }
}

package com.equivalentaccess.features.economy.data.parsers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.DataReadEntity;
import com.equivalentaccess.features.economy.domain.entities.ListReadEntity;
import com.equivalentaccess.features.economy.domain.entities.TextReadEntity;
import com.google.gson.JsonParser;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ComponentDataParser}. */
class ComponentDataParserTest {
    /** What is read at the field of the written component. */
    private static Optional<DataReadEntity> read(String json, String field) {
        return ComponentDataParser.read(
                JsonParser.parseString(json), new DataKeyEntity("a:c", Optional.ofNullable(field)));
    }

    /** The entries read, as a person reads them; empty for nothing. */
    private static String described(String json, String field) {
        return read(json, field).map(DataReadEntity::describe).orElse("");
    }

    /** Cases for {@code read()}. */
    @Nested
    @DisplayName("Method read() behaves correctly")
    class Read {
        /** A path to one value reads a text. */
        @Test
        void readOfOneValueIsText() {
            assertEquals(Optional.of(new TextReadEntity("a:b")), read("'a:b'", null));
            assertEquals(Optional.of(new TextReadEntity("4")), read("{'a':{'b':4}}", "a.b"));
        }

        /** A map of name to level, a list of names and a list of objects are all entries. */
        @Test
        void readFindsEntriesInEachShape() {
            assertEquals("a:x 3, a:y 1", described("{'levels':{'a:x':3,'a:y':1}}", "levels"));
            assertEquals("a:x 1, a:x 1", described("['a:x','a:x']", null));
            assertEquals(
                    "a:x 2, a:y 1",
                    described("{'data':[{'id':'a:x','level':2,'index':0},{'id':'a:y'}]}", "data"));
        }

        /** A star goes through lists and maps inside one another. */
        @Test
        void readFollowsAStarThroughListsAndMaps() {
            assertEquals(
                    "a:g 1, a:h 1, a:g 1",
                    described(
                            "{'spells':{'0':{'recipe':['a:g','a:h']},'1':{'recipe':['a:g']}}}",
                            "spells.*.recipe"));
            assertEquals(
                    "a:iron 1",
                    described(
                            "{'parts':[{'item':{'c':{'m':[{'material':'a:iron'}]}}}]}",
                            "parts.*.item.c.m.*.material"));
        }

        /** Levels keep a few decimals and stay between 0 and 255. */
        @Test
        void readHoldsLevelsInRange() {
            assertEquals(
                    "a:x 0.73, a:y 0, a:z 255",
                    described("{'a:x':0.7300000190734863,'a:y':-4,'a:z':9000}", null));
        }

        /** A star over strings keeps them all, and one over nothing reads nothing. */
        @Test
        void readOfAStarOverStringsAndNothing() {
            assertEquals("a:x 1", described("{'l':['a:x']}", "l.*"));
            assertEquals(Optional.empty(), read("{'l':[]}", "l.*"));
            assertEquals(Optional.empty(), read("{'a':3}", "a.b"));
        }

        /** A number in the path reads the entry at that position of a list. */
        @Test
        void readOfAPositionIsThatEntry() {
            String parts = "{'m':['a:iron','a:wood']}";

            assertEquals(Optional.of(new TextReadEntity("a:iron")), read(parts, "m.0"));
            assertEquals(Optional.of(new TextReadEntity("a:wood")), read(parts, "m.1"));
            assertEquals(Optional.of(new TextReadEntity("b")), read("[{'a':'b'}]", "0.a"));
        }

        /** A position past the end, below the start or not a number reads nothing. */
        @Test
        void readOfNoSuchPositionIsEmpty() {
            String parts = "{'m':['a:iron']}";

            assertEquals(Optional.empty(), read(parts, "m.1"));
            assertEquals(Optional.empty(), read(parts, "m.-1"));
            assertEquals(Optional.empty(), read(parts, "m.first"));
            assertEquals(Optional.empty(), read(parts, "m.99999999999"));
        }

        /** A position goes with a star before or after it, and may hold a list itself. */
        @Test
        void readOfAPositionWithStarsAndLists() {
            String parts = "{'m':[['a:x','a:y'],['a:z']]}";

            assertEquals("a:x 1, a:y 1", described(parts, "m.0"));
            assertEquals("a:x 1, a:z 1", described(parts, "m.*.0"));
            assertEquals("a:z 1", described(parts, "m.1.*"));
        }

        /** In an object a number is an ordinary name. */
        @Test
        void readOfANumberInAnObjectIsThatName() {
            assertEquals(Optional.of(new TextReadEntity("x")), read("{'m':{'0':'x'}}", "m.0"));
        }

        /** An object naming itself with a number is skipped, not read as a map. */
        @Test
        void readSkipsAnObjectNamedByANumber() {
            assertEquals(Optional.empty(), read("[{'id':5,'level':2}]", null));
        }

        /** A stack is read for at most the set number of entries. */
        @Test
        void readStopsAtTheMostEntries() {
            String many = "['a:x'" + ",'a:x'".repeat(1500) + "]";

            assertEquals(1000, ((ListReadEntity) read(many, null).orElseThrow()).entries().size());
        }

        /** What is missing or of no known shape reads as nothing. */
        @Test
        void readOfNothingKnownIsEmpty() {
            assertEquals(Optional.empty(), read("{'a':1}", "b"));
            assertEquals(Optional.empty(), read("3", "b"));
            assertEquals(Optional.empty(), read("[]", null));
            assertEquals(Optional.empty(), read("{'a':'x','b':1}", null));
        }
    }

    /** Cases for {@code find()}. */
    @Nested
    @DisplayName("Method find() behaves correctly")
    class Find {
        /** The first field with a text or names is offered. */
        @Test
        void findOffersTheFieldThatCanBeRead() {
            var found =
                    ComponentDataParser.find(
                                    "a:c",
                                    com.google.gson.JsonParser.parseString(
                                            "{\"shown\":true,\"levels\":{\"a:x\":2}}"))
                            .orElseThrow();

            assertEquals(Optional.of("levels"), found.getKey().field());
            assertEquals("a:c", found.getKey().component());
        }

        /** A plain text needs no field; a number offers nothing. */
        @Test
        void findReadsAWholeTextAndNoNumber() {
            assertEquals(
                    Optional.empty(),
                    ComponentDataParser.find("a:c", new com.google.gson.JsonPrimitive("x"))
                            .orElseThrow()
                            .getKey()
                            .field());
            assertEquals(
                    Optional.empty(),
                    ComponentDataParser.find("a:c", new com.google.gson.JsonPrimitive(3)));
        }
    }
}

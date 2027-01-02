package com.equivalentaccess.features.codex.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.codex.domain.entities.FixedPriceEntity;
import com.equivalentaccess.features.codex.domain.entities.PerMissingPriceEntity;
import com.equivalentaccess.features.codex.domain.entities.ShopEntity;
import com.equivalentaccess.features.codex.domain.entities.ShopEntryEntity;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ShopModel}. */
class ShopModelTest {
    /** A shop with categories, facts and conditions. */
    private static final String SHOP =
            """
            {"id": "lib", "title": "Library", "facts": {"water": "a.b.water", "spells": "a.b.spells"},
             "categories": [{"id": "w", "name": "Water"}],
             "entries": [
               {"id": "ball", "category": "w", "name": "Water Ball", "price": 3000, "limit": 1,
                "stack": {"id": "minecraft:book", "count": 1},
                "commands": ["execute as %player% run mushoku spell give a:ball"],
                "requires": [{"fact": "water", "min": 0, "label": "Water"}, {"lacks": "spells", "value": "a:ball"}]},
               {"id": "plain", "category": "w", "name": "Plain", "price": 5, "stack": {"id": "minecraft:stone", "count": 1}}
             ]}\
            """;

    /** A shop whose price depends on a fact. */
    private static final String STUDY =
            """
            {"id": "lib", "facts": {"water": "a.b.water"},
             "entries": [
               {"id": "study", "name": "Study", "price": {"perMissing": 60, "fact": "water", "target": 40},
                "stack": {"id": "minecraft:book", "count": 1},
                "commands": ["mushoku knowledge water set 40"],
                "requires": [{"fact": "water", "below": 40, "label": "Studied"}],
                "verify": [{"fact": "water", "min": 40, "label": "Water"}]}
             ]}\
            """;

    /** Reads the text as a shop file. */
    private static ShopEntity parse(String json) {
        return ShopModel.fromJson(JsonParser.parseString(json).getAsJsonObject()).toEntity();
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJsonCalls {
        /** Command entries are recognised and plain entries are not. */
        @Test
        void fromJsonTellsCommandEntriesFromPlainOnes() {
            ShopEntity shop = parse(SHOP);
            assertTrue(shop.entries().get(0).runsCommands());
            assertEquals(1, shop.entries().get(0).commands().size());
            assertFalse(shop.entries().get(1).runsCommands());
            assertEquals(0, shop.entries().get(1).requires().size());
        }

        /** Details are extra tooltip lines and optional. */
        @Test
        void fromJsonReadsOptionalDetails() {
            ShopEntity shop =
                    parse(
                            SHOP.replace(
                                    "\"price\": 3000,",
                                    "\"price\": 3000, \"details\": [\"Mana cost: 10\", \"Water\"],"));
            assertEquals(
                    java.util.List.of("Mana cost: 10", "Water"), shop.entries().get(0).details());
            assertTrue(shop.entries().get(1).details().isEmpty());
        }

        /** Facts and requirements are loaded. */
        @Test
        void fromJsonReadsFactsRequirementsAndLimits() {
            ShopEntity shop = parse(SHOP);
            assertEquals("a.b.water", shop.facts().get("water"));
            assertEquals(2, shop.entries().get(0).requires().size());
            assertEquals(1, shop.entries().get(0).limit());
        }

        /** A shop with a bad requirement fails to load and names the entry. */
        @Test
        void fromJsonNamesTheEntryWithABadRequirement() {
            var error =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> parse(SHOP.replace("\"fact\": \"water\"", "\"fact\": \"nope\"")));
            assertTrue(error.getMessage().contains("ball"));
        }

        /** A scaled price and a verify list are loaded. */
        @Test
        void fromJsonReadsAScaledPriceAndAVerifyList() {
            ShopEntryEntity entry = parse(STUDY).entries().get(0);
            assertEquals(new PerMissingPriceEntity("water", 40, 60), entry.price());
            assertEquals(1, entry.verify().size());
            assertEquals(1, entry.requires().size());
        }

        /** An entry without verify has an empty list. */
        @Test
        void fromJsonDefaultsVerifyToEmpty() {
            assertTrue(parse(SHOP).entries().get(0).verify().isEmpty());
            assertEquals(new FixedPriceEntity(3000), parse(SHOP).entries().get(0).price());
        }

        /** Verify without commands is refused because there is nothing to check. */
        @Test
        void fromJsonRefusesVerifyWithoutCommands() {
            var error =
                    assertThrows(
                            IllegalArgumentException.class,
                            () ->
                                    parse(
                                            STUDY.replace(
                                                    "\"commands\": [\"mushoku knowledge water set 40\"],",
                                                    "")));
            assertTrue(error.getMessage().contains("study"));
        }

        /** A scaled price on an undeclared fact names the entry. */
        @Test
        void fromJsonNamesTheEntryWithAnUndeclaredPriceFact() {
            var error =
                    assertThrows(
                            IllegalArgumentException.class,
                            () ->
                                    parse(
                                            STUDY.replace(
                                                    "\"fact\": \"water\", \"target\"",
                                                    "\"fact\": \"ghost\", \"target\"")));
            assertTrue(error.getMessage().contains("study"));
        }
    }

    /** The example file of the mod. */
    @Nested
    @DisplayName("Class ShopModel behaves correctly")
    class Example {
        /** The shop example is one the mod reads. */
        @Test
        void fromJsonOfTheExampleReadsEveryEntry() throws IOException {
            String text;
            try (InputStream in =
                    ShopModel.class.getResourceAsStream(
                            "/equivalent_access/examples/shops/building.json")) {
                text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
            assertEquals(
                    2,
                    ShopModel.fromJson(JsonParser.parseString(text).getAsJsonObject())
                            .toEntity()
                            .entries()
                            .size());
        }
    }
}

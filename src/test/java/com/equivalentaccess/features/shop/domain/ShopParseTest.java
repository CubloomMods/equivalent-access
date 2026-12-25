package com.equivalentaccess.features.shop.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.shop.data.ShopModel;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

class ShopParseTest {
    static Shop parse(String json) {
        return ShopModel.fromJson(JsonParser.parseString(json).getAsJsonObject()).toEntity();
    }

    static final String SHOP =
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

    @Test
    void commandEntriesAreRecognisedAndPlainEntriesAreNot() {
        Shop shop = parse(SHOP);
        assertTrue(shop.entries().get(0).runsCommands());
        assertEquals(1, shop.entries().get(0).commands().size());
        assertFalse(shop.entries().get(1).runsCommands());
        assertEquals(0, shop.entries().get(1).requires().size());
    }

    @Test
    void detailsAreExtraTooltipLinesAndOptional() {
        Shop shop =
                parse(
                        SHOP.replace(
                                "\"price\": 3000,",
                                "\"price\": 3000, \"details\": [\"Mana cost: 10\", \"Water\"],"));
        assertEquals(java.util.List.of("Mana cost: 10", "Water"), shop.entries().get(0).details());
        assertTrue(shop.entries().get(1).details().isEmpty());
    }

    @Test
    void factsAndRequirementsAreLoaded() {
        Shop shop = parse(SHOP);
        assertEquals("a.b.water", shop.facts().get("water"));
        assertEquals(2, shop.entries().get(0).requires().size());
        assertEquals(1, shop.entries().get(0).limit());
    }

    @Test
    void aShopWithABadRequirementFailsToLoadAndNamesTheEntry() {
        var error =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> parse(SHOP.replace("\"fact\": \"water\"", "\"fact\": \"nope\"")));
        assertTrue(error.getMessage().contains("ball"));
    }

    static final String STUDY =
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

    @Test
    void aScaledPriceAndAVerifyListAreLoaded() {
        ShopEntry entry = parse(STUDY).entries().get(0);
        assertEquals(new PerMissingPrice("water", 40, 60), entry.price());
        assertEquals(1, entry.verify().size());
        assertEquals(1, entry.requires().size());
    }

    @Test
    void anEntryWithoutVerifyHasAnEmptyList() {
        assertTrue(parse(SHOP).entries().get(0).verify().isEmpty());
        assertEquals(new FixedPrice(3000), parse(SHOP).entries().get(0).price());
    }

    @Test
    void verifyWithoutCommandsIsRefusedBecauseThereIsNothingToCheck() {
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

    @Test
    void aScaledPriceOnAnUndeclaredFactNamesTheEntry() {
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

    @Test
    void placeholdersInCommandsAreFilledWithThePlayerName() {
        assertEquals(
                "execute as Steve run x", Placeholders.fill("execute as %player% run x", "Steve"));
    }
}

package com.equivalentaccess.features.economy.data.parsers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.ListPriceEntity;
import com.equivalentaccess.features.economy.domain.entities.ListRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.ScaleRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.TableRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ValueRuleParser}. */
class ValueRuleParserTest {
    /** The rules of the entry written as this text. */
    private static List<ValueRuleEntity> parse(String entry) {
        return ValueRuleParser.parse(JsonParser.parseString(entry).getAsJsonObject());
    }

    /** Cases for {@code parse()}. */
    @Nested
    @DisplayName("Method parse() behaves correctly")
    class Parse {
        /** Both ways of writing a table read the same. */
        @Test
        void parseReadsPricesByNameAndNamesByPrice() {
            ValueRuleEntity byName =
                    parse("{'by':'a:c','field':'f','prices':{'x':5,'y':5}}").get(0);
            ValueRuleEntity byPrice =
                    parse("{'by':'a:c','field':'f','prices':{'5':['x','y']}}").get(0);

            assertEquals(byName, byPrice);
            assertEquals(
                    new TableRuleEntity(
                            new DataKeyEntity("a:c", Optional.of("f")),
                            Map.of("x", AmountEntity.of(5), "y", AmountEntity.of(5))),
                    byName);
        }

        /** A list keeps its order, and a factor may have decimals. */
        @Test
        void parseReadsAListOfRulesInOrder() {
            List<ValueRuleEntity> rules =
                    parse(
                            "{'rules':[{'by':'a:c','prices':{'x':1}},{'by':'a:d','times':{'2':1.5}}]}");

            assertEquals(2, rules.size());
            assertEquals(
                    new ScaleRuleEntity(
                            new DataKeyEntity("a:d", Optional.empty()),
                            Map.of("2", AmountEntity.of(3, 2))),
                    rules.get(1));
        }

        /** A level may be worth nothing, and any text may name one. */
        @Test
        void parseReadsAFactorOfZeroAndATextLevel() {
            assertEquals(
                    new ScaleRuleEntity(
                            new DataKeyEntity("a:c", Optional.empty()),
                            Map.of("poor", AmountEntity.ZERO)),
                    parse("{'by':'a:c','times':{'poor':0}}").get(0));
        }

        /** An entry without a rule's words has no rules. */
        @Test
        void parseOfAPlainEntryHasNoRules() {
            assertEquals(List.of(), parse("{'value':3}"));
        }

        /** A list rule reads a price by name, by level and names by price. */
        @Test
        void parseReadsAListRule() {
            ValueRuleEntity rule =
                    parse(
                                    "{'each':'a:c','field':'levels','per_level':2,'name':'n',"
                                            + "'prices':{'x':5,'y':[1,3],'7':['z']}}")
                            .get(0);

            assertEquals(
                    new ListRuleEntity(
                            new DataKeyEntity("a:c", Optional.of("levels"), "n", "level"),
                            Map.of(
                                    "x",
                                    new ListPriceEntity(AmountEntity.of(5), List.of()),
                                    "y",
                                    new ListPriceEntity(
                                            AmountEntity.of(1),
                                            List.of(AmountEntity.of(1), AmountEntity.of(3))),
                                    "z",
                                    new ListPriceEntity(AmountEntity.of(7), List.of())),
                            Optional.of(AmountEntity.of(2))),
                    rule);
        }

        /** Each mistake is refused. */
        @Test
        void parseRefusesEachMistake() {
            List<String> bad =
                    List.of(
                            "{'field':'f'}",
                            "{'by':'a:c'}",
                            "{'by':'a:c','prices':{'x':1},'times':{'1':2}}",
                            "{'by':'a:c','prices':{}}",
                            "{'by':'','prices':{'x':1}}",
                            "{'by':'a:c','prices':{'x':-1}}",
                            "{'by':'a:c','prices':{'x':1.5}}",
                            "{'by':'a:c','prices':{'dear':['x']}}",
                            "{'by':'a:c','prices':{'1':['x'],'2':['x']}}",
                            "{'by':'a:c','times':{'1':-2}}",
                            "{'rules':[]}",
                            "{'by':'a:c','each':'a:c','prices':{'x':1}}",
                            "{'each':'a:c','times':{'1':2}}",
                            "{'each':'a:c'}",
                            "{'each':'a:c','prices':{'x':[]}}",
                            "{'each':'a:c','prices':{'x':-1}}",
                            "{'each':'a:c','prices':{'x':1},'per_level':0}",
                            "{'by':'a:c','prices':{'x':1},'per_level':2}",
                            "{'rules':[1]}",
                            "{'rules':{}}",
                            "{'rules':[{'by':'a:c','prices':{'x':1},'value':2}]}",
                            "{'rules':[{'by':'a:c','prices':{'x':1}}],'by':'a:d'}");

            for (String entry : bad) {
                assertThrows(RuntimeException.class, () -> parse(entry), entry);
            }
        }

        /** The data that holds other items is not priced a second time, however it is written. */
        @Test
        void parseRefusesARuleThatReadsTheContents() {
            List<String> components =
                    List.of(
                            "minecraft:container",
                            "container",
                            ":bundle_contents",
                            "minecraft:charged_projectiles");

            for (String component : components) {
                for (String word : List.of("by", "each")) {
                    String entry = "{'" + word + "':'" + component + "','prices':{'x':1}}";
                    assertThrows(IllegalArgumentException.class, () -> parse(entry), entry);
                }
            }
        }

        /** Another mod's component may have the same short name. */
        @Test
        void parseReadsAnotherModsContainer() {
            assertEquals(1, parse("{'by':'some_mod:container','prices':{'x':1}}").size());
        }
    }
}

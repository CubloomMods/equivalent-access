package com.equivalentaccess.features.economy.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.Changes;
import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.DataReadEntity;
import com.equivalentaccess.features.economy.domain.entities.ListPriceEntity;
import com.equivalentaccess.features.economy.domain.entities.ListReadEntity;
import com.equivalentaccess.features.economy.domain.entities.ListRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.ReadEntryEntity;
import com.equivalentaccess.features.economy.domain.entities.RecipeEntity;
import com.equivalentaccess.features.economy.domain.entities.ScaleRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.TableLineEntity;
import com.equivalentaccess.features.economy.domain.entities.TableRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.TextReadEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import com.equivalentaccess.features.economy.domain.gateways.GameItemsGateway;
import com.equivalentaccess.features.economy.domain.repositories.OverrideRepository;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SetHeldValueUseCase}. */
class SetHeldValueUseCaseTest {
    /** A potion's data. */
    private static final DataKeyEntity POTION = key("minecraft:potion_contents");

    /** Enchantments. */
    private static final DataKeyEntity ENCHANTMENTS = key("minecraft:enchantments");

    /** The changes the pretend pack has. */
    private ValueOverridesEntity changes = ValueOverridesEntity.NONE;

    /** What the pretend pack was asked to write. */
    private final List<Object> written = new ArrayList<>();

    /** What writing a line answers. */
    private Optional<Failure> answer = Optional.empty();

    /** The use case over the pretend pack, where {@code a:sword} is in {@code c:gear}. */
    private final SetHeldValueUseCase useCase = new SetHeldValueUseCase(pack(), game());

    /** A key of this component. */
    private static DataKeyEntity key(String component) {
        return new DataKeyEntity(component, Optional.empty(), "id", "level");
    }

    /** A table listing these names. */
    private static ValueRuleEntity table(String... names) {
        Map<String, AmountEntity> prices = new java.util.HashMap<>();
        Arrays.stream(names).forEach(name -> prices.put(name, AmountEntity.of(1)));
        return new TableRuleEntity(POTION, prices);
    }

    /** A list rule of enchantments listing sharpness by its short name. */
    private static ValueRuleEntity each() {
        return new ListRuleEntity(
                ENCHANTMENTS,
                Map.of("sharpness", new ListPriceEntity(AmountEntity.of(1), List.of())),
                Optional.empty());
    }

    /** A list of these names at this level. */
    private static DataReadEntity list(int level, String... names) {
        return new ListReadEntity(
                Arrays.stream(names)
                        .map(name -> new ReadEntryEntity(name, AmountEntity.of(level)))
                        .toList());
    }

    /** Rules by item id or tag. */
    private void rules(Map<String, List<ValueRuleEntity>> rules) {
        changes = Changes.of(Map.of(), Map.of(), Map.of(), true, rules);
    }

    /** Prices the item at 9. */
    private SetHeldValueResult price(
            String item, Optional<String> component, Map<DataKeyEntity, DataReadEntity> read) {
        return useCase.execute(new SetHeldValueParams(item, 9, component, read, read));
    }

    /** A pack that remembers what it is asked to write. */
    private OverrideRepository pack() {
        return new OverrideRepository() {
            /** The test's changes. */
            @Override
            public ValueOverridesEntity get() {
                return changes;
            }

            /** No files. */
            @Override
            public Optional<String> fileOf(String key) {
                return Optional.empty();
            }

            /** Remembers the value. */
            @Override
            public Optional<Failure> change(String itemId, Optional<Long> value) {
                written.add(itemId + "=" + value.orElseThrow());
                return answer;
            }

            /** Never asked. */
            @Override
            public Optional<Failure> teach(String itemId, Optional<String> target) {
                return Optional.empty();
            }

            /** Remembers the line. */
            @Override
            public Optional<Failure> price(TableLineEntity line) {
                written.add(line);
                return answer;
            }
        };
    }

    /** A game with one tag. */
    private static GameItemsGateway game() {
        return new GameItemsGateway() {
            /** The sword is gear. */
            @Override
            public Set<String> tagged(String tagId) {
                return tagId.equals("c:gear") ? Set.of("a:sword") : Set.of();
            }

            /** No recipes. */
            @Override
            public List<RecipeEntity> recipes() {
                return List.of();
            }

            /** Nothing is handed back. */
            @Override
            public Optional<String> leftBehind(String itemId) {
                return Optional.empty();
            }

            /** Never reloads. */
            @Override
            public long generation() {
                return 0;
            }
        };
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** An item no table reads gets its value. */
        @Test
        void executeSetsTheValueOfAPlainItem() {
            SetHeldValueResult result = price("a:gem", Optional.empty(), Map.of());

            assertEquals(Enums.HeldOutcome.VALUE_SET, result.outcome());
            assertEquals(List.of("a:gem=9"), written);
        }

        /** A table's line takes the name as the table writes it. */
        @Test
        void executeWritesTheLineUnderTheTablesName() {
            rules(Map.of("minecraft:potion", List.of(table("swiftness"))));

            price(
                    "minecraft:potion",
                    Optional.empty(),
                    Map.of(POTION, new TextReadEntity("minecraft:swiftness")));

            assertEquals(
                    List.of(new TableLineEntity("minecraft:potion", POTION, false, "swiftness", 9)),
                    written);
        }

        /** A tag's table is changed on the tag, with the component's mod for short names. */
        @Test
        void executeWritesATagsTableOnTheTag() {
            rules(Map.of("#c:gear", List.of(each())));

            price(
                    "a:sword",
                    Optional.empty(),
                    Map.of(ENCHANTMENTS, list(1, "minecraft:sharpness")));

            assertEquals(
                    List.of(new TableLineEntity("#c:gear", ENCHANTMENTS, true, "sharpness", 9)),
                    written);
        }

        /** Which entry is meant, and at what price, must be clear. */
        @Test
        void executeRefusesSeveralEntriesAndHigherLevels() {
            rules(Map.of("a:book", List.of(each())));

            assertEquals(
                    Enums.HeldOutcome.MANY_ENTRIES,
                    price("a:book", Optional.empty(), Map.of(ENCHANTMENTS, list(1, "x", "y")))
                            .outcome());
            assertEquals(
                    Enums.HeldOutcome.HIGHER_LEVEL,
                    price("a:book", Optional.empty(), Map.of(ENCHANTMENTS, list(2, "x")))
                            .outcome());
            assertEquals(List.of(), written);
        }

        /** A factor is not a value. */
        @Test
        void executeRefusesAMultiplier() {
            rules(Map.of("a:x", List.of(new ScaleRuleEntity(POTION, Map.of()))));

            SetHeldValueResult result =
                    price("a:x", Optional.empty(), Map.of(POTION, new TextReadEntity("1")));

            assertEquals(Enums.HeldOutcome.MULTIPLIER, result.outcome());
        }

        /** With two tables the sender says which; naming one writes it. */
        @Test
        void executeAsksWhichOfSeveralTables() {
            rules(Map.of("a:x", List.of(table(), each())));
            Map<DataKeyEntity, DataReadEntity> read =
                    Map.of(POTION, new TextReadEntity("p"), ENCHANTMENTS, list(1, "e"));

            SetHeldValueResult asked = price("a:x", Optional.empty(), read);

            assertEquals(Enums.HeldOutcome.SEVERAL_TABLES, asked.outcome());
            assertEquals(2, asked.components().size());
            assertEquals(
                    Enums.HeldOutcome.LINE_SET,
                    price("a:x", Optional.of("potion_contents"), read).outcome());
        }

        /** A named component without a table starts one, and one the item lacks does not. */
        @Test
        void executeStartsATableForNamedData() {
            SetHeldValueResult result =
                    price(
                            "a:x",
                            Optional.of("minecraft:potion_contents"),
                            Map.of(POTION, new TextReadEntity("p")));

            assertEquals(Enums.HeldOutcome.LINE_SET, result.outcome());
            assertEquals(List.of(new TableLineEntity("a:x", POTION, false, "p", 9)), written);
            assertEquals(
                    Enums.HeldOutcome.NOT_ON_ITEM,
                    price("a:x", Optional.of("minecraft:dyed_color"), Map.of()).outcome());
        }

        /** Two tables over one component are told apart by what each reads. */
        @Test
        void executeWritesTheTableThatReadsTheStack() {
            DataKeyEntity first = new DataKeyEntity("a:list", Optional.of("a"), "id", "level");
            DataKeyEntity second = new DataKeyEntity("a:list", Optional.of("b"), "id", "level");
            rules(
                    Map.of(
                            "a:x",
                            List.of(
                                    new TableRuleEntity(first, Map.of()),
                                    new TableRuleEntity(second, Map.of()))));

            price("a:x", Optional.empty(), Map.of(second, new TextReadEntity("y")));

            assertEquals(List.of(new TableLineEntity("a:x", second, false, "y", 9)), written);
        }

        /** What the pack refuses is told apart. */
        @Test
        void executeSaysWhyNothingWasWritten() {
            rules(Map.of("a:x", List.of(table())));
            Map<DataKeyEntity, DataReadEntity> read = Map.of(POTION, new TextReadEntity("p"));

            answer = Failure.of(Enums.FailureReason.NOT_ALLOWED);
            assertEquals(
                    Enums.HeldOutcome.ONE_RULE_ENTRY,
                    price("a:x", Optional.empty(), read).outcome());

            answer = Failure.of(Enums.FailureReason.BROKEN);
            assertEquals(Enums.HeldOutcome.BROKEN, price("a:x", Optional.empty(), read).outcome());
            assertEquals(Enums.HeldOutcome.BROKEN, price("a:y", Optional.empty(), read).outcome());
        }
    }
}

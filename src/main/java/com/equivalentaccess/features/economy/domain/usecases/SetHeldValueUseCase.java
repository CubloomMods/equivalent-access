package com.equivalentaccess.features.economy.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.DataReadEntity;
import com.equivalentaccess.features.economy.domain.entities.ListReadEntity;
import com.equivalentaccess.features.economy.domain.entities.ListRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.ReadEntryEntity;
import com.equivalentaccess.features.economy.domain.entities.ScaleRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.TableLineEntity;
import com.equivalentaccess.features.economy.domain.entities.TableRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.TextReadEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueEntryEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import com.equivalentaccess.features.economy.domain.gateways.GameItemsGateway;
import com.equivalentaccess.features.economy.domain.repositories.OverrideRepository;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;

/**
 * Prices the item in hand: its value when no table reads it, else one line of the table that does.
 * A table that comes from a tag is changed on the tag.
 */
public final class SetHeldValueUseCase {
    /** The pack's values. */
    private final OverrideRepository overrides;

    /** Says which tags an item is in. */
    private final GameItemsGateway game;

    /** Changes the values of {@code overrides}. */
    public SetHeldValueUseCase(OverrideRepository overrides, GameItemsGateway game) {
        this.overrides = overrides;
        this.game = game;
    }

    /** Writes the price, or says why not. */
    public SetHeldValueResult execute(SetHeldValueParams params) {
        Map<DataKeyEntity, Map.Entry<String, ValueRuleEntity>> rules = rules(params.itemId());
        Optional<String> asked = params.component().map(SetHeldValueUseCase::full);
        if (asked.isPresent()) return named(params, rules, asked.get());
        List<Map.Entry<String, ValueRuleEntity>> reading = reading(params, rules.values());
        if (reading.isEmpty()) return item(params);
        List<String> components =
                reading.stream()
                        .map(rule -> full(rule.getValue().key().component()))
                        .distinct()
                        .toList();
        if (components.size() > 1) {
            return new SetHeldValueResult(
                    Enums.HeldOutcome.SEVERAL_TABLES, Optional.empty(), components);
        }
        return line(params, reading.get(0));
    }

    /** The rules that read something on the stack. */
    private static List<Map.Entry<String, ValueRuleEntity>> reading(
            SetHeldValueParams params, Collection<Map.Entry<String, ValueRuleEntity>> rules) {
        return rules.stream()
                .filter(rule -> params.read().containsKey(rule.getValue().key()))
                .toList();
    }

    /** The table of the component the sender named, or a new one on the item. */
    private SetHeldValueResult named(
            SetHeldValueParams params,
            Map<DataKeyEntity, Map.Entry<String, ValueRuleEntity>> rules,
            String component) {
        List<Map.Entry<String, ValueRuleEntity>> known =
                rules.values().stream()
                        .filter(rule -> full(rule.getValue().key().component()).equals(component))
                        .toList();
        if (!known.isEmpty()) {
            return reading(params, known).stream()
                    .findFirst()
                    .map(rule -> line(params, rule))
                    .orElseGet(() -> outcome(Enums.HeldOutcome.NOT_ON_ITEM));
        }
        return params.found().entrySet().stream()
                .filter(data -> full(data.getKey().component()).equals(component))
                .findFirst()
                .map(data -> added(params, data.getKey(), data.getValue()))
                .orElseGet(() -> outcome(Enums.HeldOutcome.NOT_ON_ITEM));
    }

    /**
     * The entry and rule for each data that prices the item: its own rules before those of its
     * tags, in the tags' name order. Of two rules over the same data a table beats a multiplier, as
     * only a table takes a value.
     */
    private Map<DataKeyEntity, Map.Entry<String, ValueRuleEntity>> rules(String itemId) {
        ValueOverridesEntity changes = overrides.get();
        Map<DataKeyEntity, Map.Entry<String, ValueRuleEntity>> found = new LinkedHashMap<>();
        collect(found, itemId, changes.items().getOrDefault(itemId, ValueEntryEntity.EMPTY));
        new TreeMap<>(changes.tags())
                .forEach((tag, entry) -> {
                    if (!entry.rules().isEmpty() && game.tagged(tag).contains(itemId)) {
                        collect(found, "#" + tag, entry);
                    }
                });
        return found;
    }

    /** Adds the entry's rules for the data not yet there. */
    private static void collect(
            Map<DataKeyEntity, Map.Entry<String, ValueRuleEntity>> found,
            String key,
            ValueEntryEntity entry) {
        entry.rules()
                .forEach(rule -> {
                    Map.Entry<String, ValueRuleEntity> there = found.get(rule.key());
                    if (there == null || there.getValue() instanceof ScaleRuleEntity) {
                        found.put(rule.key(), Map.entry(key, rule));
                    }
                });
    }

    /** Sets the value of the item itself. */
    private SetHeldValueResult item(SetHeldValueParams params) {
        Optional<Failure> failure = overrides.change(params.itemId(), Optional.of(params.value()));
        return outcome(
                failure.isPresent() ? Enums.HeldOutcome.BROKEN : Enums.HeldOutcome.VALUE_SET);
    }

    /** Writes the line of an existing rule. */
    private SetHeldValueResult line(
            SetHeldValueParams params, Map.Entry<String, ValueRuleEntity> rule) {
        DataKeyEntity key = rule.getValue().key();
        DataReadEntity read = params.read().get(key);
        String owner = owner(params.itemId());
        return switch (rule.getValue()) {
            case ScaleRuleEntity scale -> outcome(Enums.HeldOutcome.MULTIPLIER);
            case TableRuleEntity table ->
                    one(read)
                            .map(name ->
                                    write(
                                            rule.getKey(),
                                            key,
                                            false,
                                            written(table.prices().keySet(), name, owner),
                                            params.value()))
                            .orElseGet(() -> outcome(Enums.HeldOutcome.MANY_ENTRIES));
            case ListRuleEntity list ->
                    listed(
                            read,
                            name ->
                                    write(
                                            rule.getKey(),
                                            key,
                                            true,
                                            written(
                                                    list.prices().keySet(),
                                                    name,
                                                    owner(key.component())),
                                            params.value()));
        };
    }

    /** Starts a table on the item for data none reads yet: by for a text, each for a list. */
    private SetHeldValueResult added(
            SetHeldValueParams params, DataKeyEntity key, DataReadEntity read) {
        if (read instanceof TextReadEntity text) {
            return write(params.itemId(), key, false, text.text(), params.value());
        }
        return listed(read, name -> write(params.itemId(), key, true, name, params.value()));
    }

    /** Goes on with the one entry of level 1 a list price can be read from. */
    private static SetHeldValueResult listed(
            DataReadEntity read, Function<String, SetHeldValueResult> write) {
        if (read instanceof TextReadEntity text) return write.apply(text.text());
        List<ReadEntryEntity> entries = new ArrayList<>(((ListReadEntity) read).entries());
        if (entries.size() != 1) return outcome(Enums.HeldOutcome.MANY_ENTRIES);
        if (!entries.get(0).level().equals(AmountEntity.of(1))) {
            return outcome(Enums.HeldOutcome.HIGHER_LEVEL);
        }
        return write.apply(entries.get(0).name());
    }

    /** The one name read: a text, or a list of one. */
    private static Optional<String> one(DataReadEntity read) {
        return switch (read) {
            case TextReadEntity text -> Optional.of(text.text());
            case ListReadEntity list ->
                    list.entries().size() == 1
                            ? Optional.of(list.entries().get(0).name())
                            : Optional.empty();
        };
    }

    /** Writes the line. */
    private SetHeldValueResult write(
            String entry, DataKeyEntity key, boolean list, String name, long value) {
        TableLineEntity line = new TableLineEntity(entry, key, list, name, value);
        Enums.HeldOutcome outcome =
                overrides
                        .price(line)
                        .map(failure ->
                                failure.reason() == Enums.FailureReason.NOT_ALLOWED
                                        ? Enums.HeldOutcome.ONE_RULE_ENTRY
                                        : Enums.HeldOutcome.BROKEN)
                        .orElse(Enums.HeldOutcome.LINE_SET);
        return new SetHeldValueResult(outcome, Optional.of(line), List.of());
    }

    /** The name as the table already writes it, so that no second line comes beside it. */
    private static String written(Set<String> listed, String name, String owner) {
        String start = owner + ":";
        if (listed.contains(name) || !name.startsWith(start)) return name;
        String brief = name.substring(start.length());
        return listed.contains(brief) ? brief : name;
    }

    /** The mod of an id. */
    private static String owner(String id) {
        return full(id).substring(0, full(id).indexOf(':'));
    }

    /** The id with its mod; the game's own when it has none. */
    private static String full(String id) {
        return id.indexOf(':') < 0 ? "minecraft:" + id : id;
    }

    /** A result about no line. */
    private static SetHeldValueResult outcome(Enums.HeldOutcome outcome) {
        return new SetHeldValueResult(outcome, Optional.empty(), List.of());
    }
}

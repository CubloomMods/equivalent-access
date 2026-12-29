package com.equivalentaccess.features.economy.domain.services;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.economy.domain.calculators.ValueBookCalculator;
import com.equivalentaccess.features.economy.domain.calculators.ValueSolverCalculator;
import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.ShippedValuesEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueBookEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOriginEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.features.economy.domain.gateways.GameItemsGateway;
import com.equivalentaccess.features.economy.domain.repositories.OverrideRepository;
import com.equivalentaccess.features.economy.domain.repositories.ValueRepository;
import java.util.Map;
import java.util.Optional;

/**
 * The value of every item. Worked out again when the pack's changes or the game's tags and recipes
 * do, and otherwise kept.
 */
public final class ItemValuesService implements ValueRepository {
    /** The values the mod ships. */
    private final ShippedValuesEntity shipped;

    /** The pack's changes. */
    private final OverrideRepository overrides;

    /** The game's items, tags and recipes. */
    private final GameItemsGateway game;

    /** What was last worked out. */
    private ValueBookEntity book = ValueBookEntity.EMPTY;

    /** The changes it was built with. */
    private ValueOverridesEntity applied = ValueOverridesEntity.NONE;

    /** The game data generation it was built from. */
    private long generation;

    /** Whether it was built at all. */
    private boolean built;

    /** Starts from {@code shipped} and applies the changes of {@code overrides}. */
    public ItemValuesService(
            ShippedValuesEntity shipped, OverrideRepository overrides, GameItemsGateway game) {
        this.shipped = shipped;
        this.overrides = overrides;
        this.game = game;
    }

    /** Every item's value, rebuilt after a change. */
    @Override
    public synchronized Map<String, AmountEntity> all() {
        return current().values();
    }

    /** What a sale of each item that is not simply itself teaches. */
    @Override
    public synchronized Map<String, Optional<String>> learns() {
        return current().learns();
    }

    /** The source of every value and removal. */
    @Override
    public synchronized Map<String, ValueOriginEntity> origins() {
        return current().origins();
    }

    /** Where the item's value comes from; a recipe's ingredients are looked up only when asked. */
    @Override
    public synchronized Optional<ValueOriginEntity> origin(String itemId) {
        Map<String, AmountEntity> values = current().values();
        Optional<ValueOriginEntity> origin = Optional.ofNullable(book.origins().get(itemId));
        if (origin.map(ValueOriginEntity::kind).orElse(null) != Enums.ValueOrigin.RECIPE) {
            return origin;
        }
        return Optional.of(
                new ValueOriginEntity(
                        Enums.ValueOrigin.RECIPE,
                        ValueSolverCalculator.madeFrom(
                                itemId,
                                values,
                                ValueBookCalculator.recipes(shipped, game),
                                game::leftBehind)));
    }

    /** The values, worked out again when something changed. */
    private ValueBookEntity current() {
        ValueOverridesEntity changes = overrides.get();
        long loaded = game.generation();
        if (!built || !changes.equals(applied) || loaded != generation) {
            book = ValueBookCalculator.calculate(shipped, changes, game);
            applied = changes;
            generation = loaded;
            built = true;
        }
        return book;
    }
}

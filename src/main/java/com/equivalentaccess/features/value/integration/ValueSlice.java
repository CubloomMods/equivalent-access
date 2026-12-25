package com.equivalentaccess.features.value.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.ValueConstants;
import com.equivalentaccess.features.value.data.DefaultValuesModel;
import com.equivalentaccess.features.value.data.EconomyModel;
import com.equivalentaccess.features.value.data.JsonEconomyRepository;
import com.equivalentaccess.features.value.data.JsonOverrideRepository;
import com.equivalentaccess.features.value.data.ValuesModel;
import com.equivalentaccess.features.value.domain.ItemValues;
import com.equivalentaccess.features.value.domain.PriceList;
import com.equivalentaccess.shared.config.ConfigException;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.config.JsonResourceSource;
import com.equivalentaccess.shared.money.Copper;
import com.equivalentaccess.shared.platform.ModPaths;
import java.util.Map;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

/** Item values and the percentages they are traded at. */
public final class ValueSlice implements FeatureSlice {
    private final RegistryGameItems game = new RegistryGameItems();
    private final PriceList prices =
            new PriceList(
                    new ItemValues(
                            shipped(),
                            new JsonOverrideRepository(
                                    new JsonFileSource<>(
                                            ModPaths.config(ValueConstants.VALUES_FILE),
                                            ValueConstants.SAMPLE_VALUES,
                                            ValuesModel::fromJson),
                                    () -> System.nanoTime() / 1_000_000),
                            game),
                    new JsonEconomyRepository(
                            new JsonFileSource<>(
                                    ModPaths.config(ValueConstants.ECONOMY_FILE),
                                    ValueConstants.SAMPLE_ECONOMY,
                                    EconomyModel::fromJson),
                            () -> System.nanoTime() / 1_000_000));

    private static Map<String, Copper> shipped() {
        try {
            return new JsonResourceSource<>(
                            ValueConstants.DEFAULT_VALUES, DefaultValuesModel::fromJson)
                    .read()
                    .values();
        } catch (ConfigException ex) {
            // the file is part of the jar, so this is a broken build and not something to survive
            throw new IllegalStateException(ex);
        }
    }

    /** What items cost and pay. */
    public PriceList prices() {
        return prices;
    }

    /** Returns "value". */
    @Override
    public String name() {
        return "value";
    }

    /** Reads the files when a server starts, so that a new pack finds them. */
    @Override
    public void registerCommon(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(TagsUpdatedEvent.class, e -> game.reloaded());
        NeoForge.EVENT_BUS.addListener(
                ServerAboutToStartEvent.class, e -> prices.buyPrice("minecraft:stone"));
    }
}

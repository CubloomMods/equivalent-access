package com.equivalentaccess.features.value.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.ValueConstants;
import com.equivalentaccess.features.value.data.EconomyModel;
import com.equivalentaccess.features.value.data.JsonEconomyRepository;
import com.equivalentaccess.features.value.data.JsonValueRepository;
import com.equivalentaccess.features.value.data.ValuesModel;
import com.equivalentaccess.features.value.domain.PriceList;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.platform.ModPaths;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

/** Item values and the percentages they are traded at. */
public final class ValueSlice implements FeatureSlice {
    private final PriceList prices =
            new PriceList(
                    new JsonValueRepository(
                            new JsonFileSource<>(
                                    ModPaths.config(ValueConstants.VALUES_FILE),
                                    ValueConstants.SAMPLE_VALUES,
                                    ValuesModel::fromJson),
                            () -> System.nanoTime() / 1_000_000),
                    new JsonEconomyRepository(
                            new JsonFileSource<>(
                                    ModPaths.config(ValueConstants.ECONOMY_FILE),
                                    ValueConstants.SAMPLE_ECONOMY,
                                    EconomyModel::fromJson),
                            () -> System.nanoTime() / 1_000_000));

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
        NeoForge.EVENT_BUS.addListener(
                ServerAboutToStartEvent.class, e -> prices.buyPrice("minecraft:stone"));
    }
}

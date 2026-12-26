package com.equivalentaccess.features.economy.value.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.value.data.DefaultValuesModel;
import com.equivalentaccess.features.economy.value.data.EconomyModel;
import com.equivalentaccess.features.economy.value.data.JsonEconomyRepository;
import com.equivalentaccess.features.economy.value.data.JsonOverrideRepository;
import com.equivalentaccess.features.economy.value.data.ValuesFile;
import com.equivalentaccess.features.economy.value.data.ValuesModel;
import com.equivalentaccess.features.economy.value.domain.ItemValues;
import com.equivalentaccess.features.economy.value.domain.PriceList;
import com.equivalentaccess.features.economy.value.domain.ShippedValues;
import com.equivalentaccess.features.economy.value.usecases.ChangeValueUseCase;
import com.equivalentaccess.shared.config.ConfigException;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.config.JsonResourceSource;
import com.equivalentaccess.shared.platform.ModPaths;
import java.util.Optional;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/** Item values and the percentages they are traded at. */
public final class ValueSlice implements FeatureSlice {
    /** The game's items and recipes. */
    private final RegistryGameItems game = new RegistryGameItems();

    /** The values the mod ships. */
    private final ShippedValues shipped = shipped();

    /** The pack's changes to values. */
    private final JsonOverrideRepository overrides =
            new JsonOverrideRepository(
                    new JsonFileSource<>(
                            ModPaths.config(Constants.Value.VALUES_FILE),
                            Constants.Value.SAMPLE_VALUES,
                            ValuesModel::fromJson),
                    new ValuesFile(ModPaths.config(Constants.Value.VALUES_FILE)),
                    () -> System.nanoTime() / 1_000_000);

    /** What everything costs and pays. */
    private final PriceList prices =
            new PriceList(
                    new ItemValues(shipped, overrides, game),
                    new JsonEconomyRepository(
                            new JsonFileSource<>(
                                    ModPaths.config(Constants.Value.ECONOMY_FILE),
                                    Constants.Value.SAMPLE_ECONOMY,
                                    EconomyModel::fromJson),
                            () -> System.nanoTime() / 1_000_000));

    /** The value commands. */
    private final ValueCommand command = new ValueCommand(new ChangeValueUseCase(overrides));

    /** Loads the shipped values; the mod cannot run without them. */
    private static ShippedValues shipped() {
        try {
            return new JsonResourceSource<>(
                            Constants.Value.DEFAULT_VALUES, DefaultValuesModel::fromJson)
                    .read();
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

    /** Reads recipes and files once a server runs. */
    @Override
    public void registerCommon(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(TagsUpdatedEvent.class, e -> game.reloaded());
        NeoForge.EVENT_BUS.addListener(
                RegisterCommandsEvent.class,
                e -> command.register(e.getDispatcher(), e.getBuildContext()));
        NeoForge.EVENT_BUS.addListener(
                ServerAboutToStartEvent.class, e -> game.serving(Optional.of(e.getServer())));
        NeoForge.EVENT_BUS.addListener(
                ServerStoppedEvent.class, e -> game.serving(Optional.empty()));
    }
}

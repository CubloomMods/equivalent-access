package com.equivalentaccess.features.economy.value;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.value.data.datasources.ValuesFileDataSource;
import com.equivalentaccess.features.economy.value.data.models.DefaultValuesModel;
import com.equivalentaccess.features.economy.value.data.models.EconomyModel;
import com.equivalentaccess.features.economy.value.data.models.ValuesModel;
import com.equivalentaccess.features.economy.value.data.repositories.JsonEconomyRepository;
import com.equivalentaccess.features.economy.value.data.repositories.JsonOverrideRepository;
import com.equivalentaccess.features.economy.value.domain.entities.ShippedValuesEntity;
import com.equivalentaccess.features.economy.value.domain.services.ItemValuesService;
import com.equivalentaccess.features.economy.value.domain.services.PriceListService;
import com.equivalentaccess.features.economy.value.domain.usecases.ChangeValueUseCase;
import com.equivalentaccess.features.economy.value.game.commands.ValueCommand;
import com.equivalentaccess.features.economy.value.game.gateways.RegistryGameItemsGateway;
import com.equivalentaccess.shared.config.datasources.JsonFileDataSource;
import com.equivalentaccess.shared.config.datasources.JsonResourceDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.equivalentaccess.shared.platform.calculators.ModPathCalculator;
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
    private final RegistryGameItemsGateway game = new RegistryGameItemsGateway();

    /** The values the mod ships. */
    private final ShippedValuesEntity shipped = shipped();

    /** The pack's changes to values. */
    private final JsonOverrideRepository overrides =
            new JsonOverrideRepository(
                    new JsonFileDataSource<>(
                            ModPathCalculator.config(Constants.Value.VALUES_FILE),
                            Constants.Value.SAMPLE_VALUES,
                            ValuesModel::fromJson),
                    new ValuesFileDataSource(ModPathCalculator.config(Constants.Value.VALUES_FILE)),
                    () -> System.nanoTime() / 1_000_000);

    /** What everything costs and pays. */
    private final PriceListService prices =
            new PriceListService(
                    new ItemValuesService(shipped, overrides, game),
                    new JsonEconomyRepository(
                            new JsonFileDataSource<>(
                                    ModPathCalculator.config(Constants.Value.ECONOMY_FILE),
                                    Constants.Value.SAMPLE_ECONOMY,
                                    EconomyModel::fromJson),
                            () -> System.nanoTime() / 1_000_000));

    /** The value commands. */
    private final ValueCommand command = new ValueCommand(new ChangeValueUseCase(overrides));

    /** Loads the shipped values; the mod cannot run without them. */
    private static ShippedValuesEntity shipped() {
        try {
            return new JsonResourceDataSource<>(
                            Constants.Value.DEFAULT_VALUES, DefaultValuesModel::fromJson)
                    .read();
        } catch (ConfigException ex) {
            // the file is part of the jar, so this is a broken build and not something to survive
            throw new IllegalStateException(ex);
        }
    }

    /** What items cost and pay. */
    public PriceListService prices() {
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

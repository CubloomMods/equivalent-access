package com.equivalentaccess.features.value.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.core.constants.ValueConstants;
import com.equivalentaccess.features.value.data.DefaultValuesModel;
import com.equivalentaccess.features.value.data.EconomyModel;
import com.equivalentaccess.features.value.data.JsonEconomyRepository;
import com.equivalentaccess.features.value.data.JsonOverrideRepository;
import com.equivalentaccess.features.value.data.ValuesFile;
import com.equivalentaccess.features.value.data.ValuesModel;
import com.equivalentaccess.features.value.domain.ItemValues;
import com.equivalentaccess.features.value.domain.PriceList;
import com.equivalentaccess.features.value.domain.ShippedValues;
import com.equivalentaccess.features.value.usecases.ChangeValueUseCase;
import com.equivalentaccess.shared.config.ConfigException;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.config.JsonResourceSource;
import com.equivalentaccess.shared.money.Copper;
import com.equivalentaccess.shared.platform.ModPaths;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/** Item values and the percentages they are traded at. */
public final class ValueSlice implements FeatureSlice {
    private final RegistryGameItems game = new RegistryGameItems();
    private final ShippedValues shipped = shipped();
    private final JsonOverrideRepository overrides =
            new JsonOverrideRepository(
                    new JsonFileSource<>(
                            ModPaths.config(ValueConstants.VALUES_FILE),
                            ValueConstants.SAMPLE_VALUES,
                            ValuesModel::fromJson),
                    new ValuesFile(ModPaths.config(ValueConstants.VALUES_FILE)),
                    () -> System.nanoTime() / 1_000_000);
    private final PriceList prices =
            new PriceList(
                    new ItemValues(shipped, overrides, game),
                    new JsonEconomyRepository(
                            new JsonFileSource<>(
                                    ModPaths.config(ValueConstants.ECONOMY_FILE),
                                    ValueConstants.SAMPLE_ECONOMY,
                                    EconomyModel::fromJson),
                            () -> System.nanoTime() / 1_000_000));
    private final ValueCommand command = new ValueCommand(new ChangeValueUseCase(overrides));

    private static ShippedValues shipped() {
        try {
            return new JsonResourceSource<>(
                            ValueConstants.DEFAULT_VALUES, DefaultValuesModel::fromJson)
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

    /** Reads recipes and files once a server runs, and says which items have no value. */
    @Override
    public void registerCommon(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(TagsUpdatedEvent.class, e -> game.reloaded());
        NeoForge.EVENT_BUS.addListener(
                RegisterCommandsEvent.class,
                e -> command.register(e.getDispatcher(), e.getBuildContext()));
        NeoForge.EVENT_BUS.addListener(
                ServerAboutToStartEvent.class, e -> game.serving(Optional.of(e.getServer())));
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, e -> reportMissing());
        NeoForge.EVENT_BUS.addListener(
                ServerStoppedEvent.class, e -> game.serving(Optional.empty()));
    }

    private void reportMissing() {
        Map<String, Copper> values = prices.values();
        List<String> missing =
                BuiltInRegistries.ITEM.keySet().stream()
                        .filter(id -> id.getNamespace().equals("minecraft"))
                        .map(ResourceLocation::toString)
                        .filter(id -> !id.equals("minecraft:air"))
                        .filter(id -> !values.containsKey(id))
                        .filter(id -> !shipped.unobtainable().contains(id))
                        .sorted()
                        .toList();
        if (!missing.isEmpty()) {
            ModConstants.LOG.warn(
                    "{} items of Minecraft have no value: {}", missing.size(), missing);
        }
    }
}

package com.equivalentaccess.features.surveyor;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.client.handlers.CompassClientHandler;
import com.equivalentaccess.features.surveyor.data.models.CompassCatalogModel;
import com.equivalentaccess.features.surveyor.data.repositories.JsonCompassRepository;
import com.equivalentaccess.features.surveyor.domain.repositories.CompassRepository;
import com.equivalentaccess.features.surveyor.game.handlers.CompassKeepingHandler;
import com.equivalentaccess.features.surveyor.game.items.CompassItem;
import com.equivalentaccess.features.surveyor.game.registries.CompassDataRegistry;
import com.equivalentaccess.features.surveyor.game.registries.CompassItemsRegistry;
import com.equivalentaccess.shared.config.datasources.JsonFileDataSource;
import com.equivalentaccess.shared.platform.calculators.ModPathCalculator;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Compasses to places: the item, what players own and the rules that keep it on them. */
public final class SurveyorSlice implements FeatureSlice {
    /** Where the compass item is registered. */
    private final DeferredRegister.Items items = DeferredRegister.createItems(Constants.Mod.MOD_ID);

    /** The compass of every place. */
    private final DeferredItem<CompassItem> compass;

    /** The places the pack sells compasses for. */
    private final CompassRepository catalog =
            new JsonCompassRepository(
                    new JsonFileDataSource<>(
                            ModPathCalculator.config("compasses.json"),
                            Constants.Compass.SAMPLE,
                            CompassCatalogModel::fromJson),
                    () -> System.nanoTime() / 1_000_000);

    /** Registers the compass. */
    public SurveyorSlice() {
        compass =
                items.register(
                        "compass",
                        () -> new CompassItem(new Item.Properties().stacksTo(1), catalog));
    }

    /** Returns "surveyor". */
    @Override
    public String name() {
        return "surveyor";
    }

    /** Adds the registrations and listeners both sides need. */
    @Override
    public void registerCommon(IEventBus modBus) {
        CompassItemsRegistry.COMPONENTS.register(modBus);
        CompassDataRegistry.ATTACHMENTS.register(modBus);
        items.register(modBus);
        CompassKeepingHandler keeping = new CompassKeepingHandler();
        NeoForge.EVENT_BUS.addListener(keeping::onJoin);
        NeoForge.EVENT_BUS.addListener(keeping::onClose);
        NeoForge.EVENT_BUS.addListener(keeping::onEntityUse);
        NeoForge.EVENT_BUS.addListener(keeping::onEntityUseAt);
        NeoForge.EVENT_BUS.addListener(keeping::onBlockUse);
    }

    /** Draws the compass with its needle. */
    @Override
    public void registerClient(IEventBus modBus) {
        CompassClientHandler.register(modBus, compass);
    }
}

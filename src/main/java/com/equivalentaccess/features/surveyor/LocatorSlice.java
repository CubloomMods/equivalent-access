package com.equivalentaccess.features.surveyor;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.account.game.services.AccountsService;
import com.equivalentaccess.features.surveyor.data.models.LocatorSettingsModel;
import com.equivalentaccess.features.surveyor.data.repositories.JsonLocatorSettingsRepository;
import com.equivalentaccess.features.surveyor.domain.repositories.LocatorSettingsRepository;
import com.equivalentaccess.features.surveyor.domain.usecases.LocateStructureUseCase;
import com.equivalentaccess.features.surveyor.game.items.SurveyorCompassItem;
import com.equivalentaccess.shared.config.datasources.JsonFileDataSource;
import com.equivalentaccess.shared.platform.calculators.ModPathCalculator;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Surveyor's Compass: {@code
 * equivalent_access:surveyor_compass[equivalent_access:locate="minecraft:ancient_city"]}, or a tag
 * written "#ns:tag".
 */
public final class LocatorSlice implements FeatureSlice {
    /** Where the compass's item data type is registered. */
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, Constants.Mod.MOD_ID);

    /** What a compass looks for. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> TARGET =
            COMPONENTS.registerComponentType(
                    "locate",
                    b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** Where the compass item is registered. */
    private final DeferredRegister.Items items = DeferredRegister.createItems(Constants.Mod.MOD_ID);

    /** The compass's cost and reach. */
    private final LocatorSettingsRepository settings =
            new JsonLocatorSettingsRepository(
                    new JsonFileDataSource<>(
                            ModPathCalculator.config("locator.json"),
                            Constants.Locator.SAMPLE,
                            LocatorSettingsModel::fromJson),
                    () -> System.nanoTime() / 1_000_000);

    /** A compass whose searches are paid from {@code accounts}. */
    public LocatorSlice(AccountsService accounts) {
        LocateStructureUseCase locate = new LocateStructureUseCase(settings);
        items.register(
                "surveyor_compass",
                () -> new SurveyorCompassItem(new Item.Properties().stacksTo(1), locate, accounts));
    }

    /** Returns "locator". */
    @Override
    public String name() {
        return "locator";
    }

    /** Adds the registrations, listeners and messages both sides need. */
    @Override
    public void registerCommon(IEventBus modBus) {
        COMPONENTS.register(modBus);
        items.register(modBus);
    }
}

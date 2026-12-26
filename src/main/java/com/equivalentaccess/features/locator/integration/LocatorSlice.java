package com.equivalentaccess.features.locator.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.LocatorConstants;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.account.Accounts;
import com.equivalentaccess.features.locator.data.JsonLocatorSettingsRepository;
import com.equivalentaccess.features.locator.data.LocatorSettingsModel;
import com.equivalentaccess.features.locator.domain.LocatorSettingsRepository;
import com.equivalentaccess.features.locator.usecases.LocateStructureUseCase;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.platform.ModPaths;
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
                    Registries.DATA_COMPONENT_TYPE, ModConstants.MOD_ID);

    /** What a compass looks for. */
    static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> TARGET =
            COMPONENTS.registerComponentType(
                    "locate",
                    b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** Where the compass item is registered. */
    private final DeferredRegister.Items items = DeferredRegister.createItems(ModConstants.MOD_ID);

    /** The compass's cost and reach. */
    private final LocatorSettingsRepository settings =
            new JsonLocatorSettingsRepository(
                    new JsonFileSource<>(
                            ModPaths.config("locator.json"),
                            LocatorConstants.SAMPLE,
                            LocatorSettingsModel::fromJson),
                    () -> System.nanoTime() / 1_000_000);

    /** A compass whose searches are paid from {@code accounts}. */
    public LocatorSlice(Accounts accounts) {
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

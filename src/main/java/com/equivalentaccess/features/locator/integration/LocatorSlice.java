package com.equivalentaccess.features.locator.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.LocatorConstants;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.locator.data.JsonLocatorSettingsRepository;
import com.equivalentaccess.features.locator.data.LocatorSettingsModel;
import com.equivalentaccess.features.locator.domain.LocatorSettingsRepository;
import com.equivalentaccess.features.locator.usecases.LocateStructureUseCase;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.equivalentaccess.shared.platform.ModPaths;
import com.equivalentaccess.shared.platform.ProjectE;
import com.google.gson.JsonObject;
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
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, ModConstants.MOD_ID);

    /** What a compass looks for. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> TARGET =
            COMPONENTS.registerComponentType(
                    "locate",
                    b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    private final DeferredRegister.Items items = DeferredRegister.createItems(ModConstants.MOD_ID);
    private final LocatorSettingsRepository settings =
            new JsonLocatorSettingsRepository(
                    new ReloadingConfig<>(
                            new JsonFileSource<>(
                                    ModPaths.config("locator.json"),
                                    LocatorConstants.SAMPLE,
                                    LocatorSettingsModel::fromJson),
                            LocatorSettingsModel::toEntity,
                            LocatorSettingsModel.fromJson(new JsonObject()).toEntity(),
                            System::currentTimeMillis));

    /** A compass whose searches are paid through ProjectE. */
    public LocatorSlice(ProjectE projectE) {
        LocateStructureUseCase locate = new LocateStructureUseCase(settings);
        items.register(
                "surveyor_compass",
                () -> new SurveyorCompassItem(new Item.Properties().stacksTo(1), locate, projectE));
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

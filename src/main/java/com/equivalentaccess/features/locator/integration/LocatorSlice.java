package com.equivalentaccess.features.locator.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.ModConstants;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Slice: Surveyor's Compass.
 * equivalent_access:surveyor_compass[equivalent_access:locate="minecraft:ancient_city"] (or
 * "#ns:tag").
 */
public final class LocatorSlice implements FeatureSlice {
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, ModConstants.MOD_ID);
    private static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(ModConstants.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> TARGET =
            COMPONENTS.registerComponentType(
                    "locate",
                    b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    public static final DeferredHolder<Item, SurveyorCompassItem> COMPASS =
            ITEMS.register(
                    "surveyor_compass",
                    () -> new SurveyorCompassItem(new Item.Properties().stacksTo(1)));

    @Override
    public String name() {
        return "locator";
    }

    @Override
    public void registerCommon(IEventBus modBus) {
        COMPONENTS.register(modBus);
        ITEMS.register(modBus);
    }
}

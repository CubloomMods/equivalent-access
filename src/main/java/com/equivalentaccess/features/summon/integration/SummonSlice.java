package com.equivalentaccess.features.summon.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.core.constants.SummonConstants;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Slice: one-time Summoning Sigils.
 * equivalent_access:summon_sigil[equivalent_access:summon="mod:entity"]. Entities must be on the
 * whitelist in config/equivalent_access/summon.json.
 */
public final class SummonSlice implements FeatureSlice {
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, ModConstants.MOD_ID);
    private static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(ModConstants.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>>
            TARGET =
                    COMPONENTS.registerComponentType(
                            "summon",
                            b ->
                                    b.persistent(ResourceLocation.CODEC)
                                            .networkSynchronized(ResourceLocation.STREAM_CODEC));

    public static final DeferredHolder<Item, SummonSigilItem> SIGIL =
            ITEMS.register(
                    "summon_sigil",
                    () ->
                            new SummonSigilItem(
                                    new Item.Properties().stacksTo(SummonConstants.MAX_STACK)));

    @Override
    public String name() {
        return "summon";
    }

    @Override
    public void registerCommon(IEventBus modBus) {
        COMPONENTS.register(modBus);
        ITEMS.register(modBus);
        NeoForge.EVENT_BUS.addListener(
                EventPriority.LOWEST, LivingDropsEvent.class, SummonedLoot::onDrops);
        NeoForge.EVENT_BUS.addListener(
                EventPriority.LOWEST, LivingExperienceDropEvent.class, SummonedLoot::onExperience);
    }
}

package com.equivalentaccess.features.summon.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.core.constants.SummonConstants;
import com.equivalentaccess.features.summon.domain.SummonRules;
import com.equivalentaccess.features.summon.usecases.SummonCreatureUseCase;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.MobSplitEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * One-time Summoning Sigils: {@code
 * equivalent_access:summon_sigil[equivalent_access:summon="mod:entity"]}. The Bestiary's settings
 * say which creatures work.
 */
public final class SummonSlice implements FeatureSlice {
    /** Where the sigil's item data type is registered. */
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, ModConstants.MOD_ID);

    /** Which creature a sigil summons. */
    static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> TARGET =
            COMPONENTS.registerComponentType(
                    "summon",
                    b ->
                            b.persistent(ResourceLocation.CODEC)
                                    .networkSynchronized(ResourceLocation.STREAM_CODEC));

    /** Where the sigil item is registered. */
    private final DeferredRegister.Items items = DeferredRegister.createItems(ModConstants.MOD_ID);

    /** What sigils may summon and what that drops. */
    private final SummonRules rules;

    /** Registers the sigil item; {@code rules} say what it may summon and what that drops. */
    public SummonSlice(SummonRules rules) {
        this.rules = rules;
        SummonCreatureUseCase summon = new SummonCreatureUseCase(rules);
        items.register(
                "summon_sigil",
                () ->
                        new SummonSigilItem(
                                new Item.Properties().stacksTo(SummonConstants.MAX_STACK), summon));
    }

    /** Returns "summon". */
    @Override
    public String name() {
        return "summon";
    }

    /** Adds the registrations, listeners and messages both sides need. */
    @Override
    public void registerCommon(IEventBus modBus) {
        COMPONENTS.register(modBus);
        items.register(modBus);
        SummonedLoot loot = new SummonedLoot(rules);
        NeoForge.EVENT_BUS.addListener(
                EventPriority.LOWEST, MobSplitEvent.class, SummonMark::onSplit);
        NeoForge.EVENT_BUS.addListener(LivingConversionEvent.Post.class, SummonMark::onConversion);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, LivingDropsEvent.class, loot::onDrops);
        NeoForge.EVENT_BUS.addListener(
                EventPriority.LOWEST, LivingExperienceDropEvent.class, loot::onExperience);
    }
}

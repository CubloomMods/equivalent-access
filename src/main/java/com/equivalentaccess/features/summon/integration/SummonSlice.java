package com.equivalentaccess.features.summon.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.core.constants.SummonConstants;
import com.equivalentaccess.features.summon.data.JsonSummonSettingsRepository;
import com.equivalentaccess.features.summon.data.SummonSettingsModel;
import com.equivalentaccess.features.summon.domain.SummonSettingsRepository;
import com.equivalentaccess.features.summon.usecases.SummonCreatureUseCase;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.equivalentaccess.shared.platform.ModPaths;
import com.google.gson.JsonObject;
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
 * One-time Summoning Sigils: {@code
 * equivalent_access:summon_sigil[equivalent_access:summon="mod:entity"]}. Creatures must be listed
 * in {@code config/equivalent_access/summon.json}.
 */
public final class SummonSlice implements FeatureSlice {
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, ModConstants.MOD_ID);

    /** Which creature a sigil summons. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>>
            TARGET =
                    COMPONENTS.registerComponentType(
                            "summon",
                            b ->
                                    b.persistent(ResourceLocation.CODEC)
                                            .networkSynchronized(ResourceLocation.STREAM_CODEC));

    private final DeferredRegister.Items items = DeferredRegister.createItems(ModConstants.MOD_ID);
    private final SummonSettingsRepository settings =
            new JsonSummonSettingsRepository(
                    new ReloadingConfig<>(
                            new JsonFileSource<>(
                                    ModPaths.config("summon.json"),
                                    SummonConstants.SAMPLE,
                                    SummonSettingsModel::fromJson),
                            SummonSettingsModel::toEntity,
                            SummonSettingsModel.fromJson(new JsonObject()).toEntity(),
                            System::currentTimeMillis));

    /** Registers the sigil item. */
    public SummonSlice() {
        SummonCreatureUseCase summon = new SummonCreatureUseCase(settings);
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
        SummonedLoot loot = new SummonedLoot(settings);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, LivingDropsEvent.class, loot::onDrops);
        NeoForge.EVENT_BUS.addListener(
                EventPriority.LOWEST, LivingExperienceDropEvent.class, loot::onExperience);
    }
}

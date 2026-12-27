package com.equivalentaccess.features.bestiary.game.registries;

import com.equivalentaccess.core.constants.Constants;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * One-time Summoning Sigils: {@code
 * equivalent_access:summon_sigil[equivalent_access:summon="mod:entity"]}.
 */
public final class SummonItemsRegistry {
    /** Where the sigil's item data type is registered. */
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, Constants.Mod.MOD_ID);

    /** Which creature a sigil summons. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>>
            TARGET =
                    COMPONENTS.registerComponentType(
                            "summon",
                            b ->
                                    b.persistent(ResourceLocation.CODEC)
                                            .networkSynchronized(ResourceLocation.STREAM_CODEC));

    /** Where the sigil item is registered. */
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(Constants.Mod.MOD_ID);

    /** Holds registrations only: never made. */
    private SummonItemsRegistry() {}
}

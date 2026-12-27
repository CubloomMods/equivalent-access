package com.equivalentaccess.features.economy.game.registries;

import com.equivalentaccess.core.constants.Constants;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Knowledge Scrolls. A scroll is {@code
 * equivalent_access:knowledge_scroll[equivalent_access:set="starter"]}.
 */
public final class KnowledgeItemsRegistry {
    /** Where the scroll's item data type is registered. */
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, Constants.Mod.MOD_ID);

    /** Which set a scroll teaches. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> SET =
            COMPONENTS.registerComponentType(
                    "set",
                    b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** Where the scroll item is registered. */
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(Constants.Mod.MOD_ID);

    /** Holds registrations only: never made. */
    private KnowledgeItemsRegistry() {}
}

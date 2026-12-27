package com.equivalentaccess.features.economy.game.registries;

import com.equivalentaccess.core.constants.Constants;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Coin vouchers in five tiers (bronze, silver, gold, platinum, diamond). The tier is just a look
 * and a name; the amount is a data component:
 * equivalent_access:coin_voucher_gold[equivalent_access:coins=25000].
 */
public final class VoucherItemsRegistry {
    /** Where the voucher's item data type is registered. */
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, Constants.Mod.MOD_ID);

    /** Where the voucher items are registered. */
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(Constants.Mod.MOD_ID);

    /** The copper a voucher holds. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> COINS =
            COMPONENTS.registerComponentType(
                    "coins",
                    b -> b.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));

    /** Holds registrations only: never made. */
    private VoucherItemsRegistry() {}
}

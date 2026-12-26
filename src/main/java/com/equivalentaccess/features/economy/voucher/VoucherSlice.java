package com.equivalentaccess.features.economy.voucher;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.account.game.services.AccountsService;
import com.equivalentaccess.features.economy.voucher.game.items.CoinVoucherItem;
import com.mojang.serialization.Codec;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Slice: coin vouchers in five tiers (bronze, silver, gold, platinum, diamond). The tier is just a
 * look and a name; the amount is a data component:
 * equivalent_access:coin_voucher_gold[equivalent_access:coins=25000].
 */
public final class VoucherSlice implements FeatureSlice {

    /** Where the voucher's item data type is registered. */
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, Constants.Mod.MOD_ID);

    /** Where the voucher items are registered. */
    private final DeferredRegister.Items items = DeferredRegister.createItems(Constants.Mod.MOD_ID);

    /** The copper a voucher holds. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> COINS =
            COMPONENTS.registerComponentType(
                    "coins",
                    b -> b.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));

    /** The voucher item of each tier, in order. */
    private final Map<String, DeferredHolder<Item, CoinVoucherItem>> vouchers =
            new LinkedHashMap<>();

    /** Vouchers that are banked in {@code accounts}. */
    public VoucherSlice(AccountsService accounts) {
        for (Map.Entry<String, Long> entry : Constants.Voucher.TIERS) {
            String tier = entry.getKey();
            long amount = entry.getValue();
            vouchers.put(
                    tier,
                    items.register(
                            "coin_voucher_" + tier,
                            () ->
                                    new CoinVoucherItem(
                                            new Item.Properties()
                                                    .stacksTo(16)
                                                    .component(COINS.get(), amount),
                                            tier,
                                            accounts)));
        }
    }

    /** Returns "voucher". */
    @Override
    public String name() {
        return "voucher";
    }

    /** Adds the registrations, listeners and messages both sides need. */
    @Override
    public void registerCommon(IEventBus modBus) {
        COMPONENTS.register(modBus);
        items.register(modBus);
        modBus.addListener(
                BuildCreativeModeTabContentsEvent.class,
                event -> {
                    if (event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) {
                        vouchers.values().forEach(v -> event.accept(new ItemStack(v.get())));
                    }
                });
    }
}

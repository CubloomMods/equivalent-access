package com.equivalentaccess.features.voucher;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.core.constants.VoucherConstants;
import com.equivalentaccess.shared.platform.ProjectE;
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
 * Slice: EMC vouchers in five tiers (bronze, silver, gold, platinum, diamond). The tier is just a
 * look and a name; the amount is a data component:
 * equivalent_access:emc_voucher_gold[equivalent_access:emc=25000].
 */
public final class VoucherSlice implements FeatureSlice {

    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, ModConstants.MOD_ID);
    private final DeferredRegister.Items items = DeferredRegister.createItems(ModConstants.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> EMC =
            COMPONENTS.registerComponentType(
                    "emc",
                    b -> b.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));

    private final Map<String, DeferredHolder<Item, EmcVoucherItem>> vouchers =
            new LinkedHashMap<>();

    /** Vouchers that are banked through ProjectE. */
    public VoucherSlice(ProjectE projectE) {
        for (Map.Entry<String, Long> entry : VoucherConstants.TIERS) {
            String tier = entry.getKey();
            long amount = entry.getValue();
            vouchers.put(
                    tier,
                    items.register(
                            "emc_voucher_" + tier,
                            () ->
                                    new EmcVoucherItem(
                                            new Item.Properties()
                                                    .stacksTo(16)
                                                    .component(EMC.get(), amount),
                                            tier,
                                            projectE)));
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

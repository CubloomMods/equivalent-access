package com.equivalentaccess;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.chat.ChatSlice;
import com.equivalentaccess.features.income.integration.IncomeSlice;
import com.equivalentaccess.features.knowledge.integration.KnowledgeSlice;
import com.equivalentaccess.features.locator.integration.LocatorSlice;
import com.equivalentaccess.features.milestone.integration.MilestoneSlice;
import com.equivalentaccess.features.shop.integration.ShopSlice;
import com.equivalentaccess.features.summon.integration.SummonSlice;
import com.equivalentaccess.features.transmutation.TransmutationSlice;
import com.equivalentaccess.features.voucher.VoucherSlice;
import java.util.List;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

/** Mod entry point. Composes the feature slices; contains no feature logic itself. */
@Mod(ModConstants.MOD_ID)
public final class EquivalentAccess {

    private final List<FeatureSlice> slices =
            List.of(
                    new TransmutationSlice(),
                    new VoucherSlice(),
                    new KnowledgeSlice(),
                    new IncomeSlice(),
                    new MilestoneSlice(),
                    new SummonSlice(),
                    new LocatorSlice(),
                    new ShopSlice(),
                    new ChatSlice());

    public EquivalentAccess(IEventBus modBus) {
        for (FeatureSlice slice : slices) {
            ModConstants.LOG.debug("Registering slice '{}'", slice.name());
            slice.registerCommon(modBus);
            if (FMLEnvironment.dist.isClient()) {
                slice.registerClient(modBus);
            }
        }
    }
}

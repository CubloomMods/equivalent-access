package com.equivalentaccess;

import com.equivalentaccess.app.FeatureSlice;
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
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Mod entry point. Composes the feature slices; contains no feature logic itself. */
@Mod(EquivalentAccess.MOD_ID)
public final class EquivalentAccess {
    public static final String MOD_ID = "equivalent_access";
    public static final Logger LOG = LoggerFactory.getLogger("EquivalentAccess");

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
            LOG.debug("Registering slice '{}'", slice.name());
            slice.registerCommon(modBus);
            if (FMLEnvironment.dist.isClient()) {
                slice.registerClient(modBus);
            }
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}

package com.equivalentaccess;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.chat.ChatSlice;
import com.equivalentaccess.features.condition.integration.PlayerStats;
import com.equivalentaccess.features.income.integration.IncomeSlice;
import com.equivalentaccess.features.knowledge.integration.KnowledgeSlice;
import com.equivalentaccess.features.locator.integration.LocatorSlice;
import com.equivalentaccess.features.milestone.integration.MilestoneSlice;
import com.equivalentaccess.features.shop.integration.ShopSlice;
import com.equivalentaccess.features.summon.integration.SummonSlice;
import com.equivalentaccess.features.transmutation.TransmutationSlice;
import com.equivalentaccess.features.voucher.VoucherSlice;
import com.equivalentaccess.shared.codex.HubTabs;
import com.equivalentaccess.shared.platform.ProjectE;
import java.math.BigInteger;
import java.util.List;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

/**
 * Mod entry point. Builds the shared services and composes the features; holds no feature logic.
 */
@Mod(ModConstants.MOD_ID)
public final class EquivalentAccess {
    /** Called by NeoForge. */
    public EquivalentAccess(IEventBus modBus) {
        List<FeatureSlice> slices = slices();
        boolean client = FMLEnvironment.dist.isClient();
        HubTabs tabs = new HubTabs();
        for (FeatureSlice slice : slices) {
            ModConstants.LOG.debug("Registering slice '{}'", slice.name());
            slice.registerCommon(modBus);
            if (client) slice.registerClient(modBus, tabs);
        }
    }

    private static List<FeatureSlice> slices() {
        ProjectE projectE = new ProjectE();
        IncomeSlice income = new IncomeSlice(projectE);
        KnowledgeSlice knowledge = new KnowledgeSlice(projectE);
        PlayerStats stats =
                new PlayerStats(income.statistics(), p -> projectE.emc(p).orElse(BigInteger.ZERO));
        return List.of(
                new TransmutationSlice(),
                new VoucherSlice(projectE),
                knowledge,
                income,
                new MilestoneSlice(stats, projectE, knowledge),
                new SummonSlice(),
                new LocatorSlice(projectE),
                new ShopSlice(stats, projectE),
                new ChatSlice());
    }
}

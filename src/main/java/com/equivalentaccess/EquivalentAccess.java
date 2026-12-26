package com.equivalentaccess;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.account.AccountSlice;
import com.equivalentaccess.features.account.Accounts;
import com.equivalentaccess.features.bestiary.integration.BestiarySlice;
import com.equivalentaccess.features.chat.ChatSlice;
import com.equivalentaccess.features.codex.integration.CodexSlice;
import com.equivalentaccess.features.condition.integration.PlayerStats;
import com.equivalentaccess.features.income.integration.IncomeSlice;
import com.equivalentaccess.features.knowledge.integration.KnowledgeSlice;
import com.equivalentaccess.features.locator.integration.LocatorSlice;
import com.equivalentaccess.features.milestone.integration.MilestoneSlice;
import com.equivalentaccess.features.shop.integration.ShopSlice;
import com.equivalentaccess.features.summon.integration.SummonSlice;
import com.equivalentaccess.features.value.integration.ValueSlice;
import com.equivalentaccess.features.voucher.VoucherSlice;
import com.equivalentaccess.shared.codex.ClientFeedback;
import com.equivalentaccess.shared.codex.CodexThemes;
import com.equivalentaccess.shared.codex.HubTabs;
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

    /**
     * Builds every feature with the services they share; the order is the order they register in.
     */
    private static List<FeatureSlice> slices() {
        CodexThemes themes = new CodexThemes();
        ClientFeedback feedback = new ClientFeedback();
        ValueSlice values = new ValueSlice();
        AccountSlice account = new AccountSlice();
        Accounts accounts = account.accounts();
        IncomeSlice income = new IncomeSlice(accounts, feedback);
        KnowledgeSlice knowledge = new KnowledgeSlice(accounts, values.prices());
        PlayerStats stats =
                new PlayerStats(
                        income.statistics(), p -> BigInteger.valueOf(accounts.of(p).balance()));
        BestiarySlice bestiary = new BestiarySlice(accounts, values.prices(), feedback);
        return List.of(
                values,
                account,
                new CodexSlice(accounts, values.prices(), account.client(), themes, feedback),
                new VoucherSlice(accounts),
                knowledge,
                income,
                new MilestoneSlice(stats, knowledge),
                // before the Bestiary: both thin and read drops at the lowest priority, so their
                // order
                // here keeps it from noting a drop that a summoned creature did not leave
                new SummonSlice(bestiary.summonRules()),
                bestiary,
                new LocatorSlice(accounts),
                new ShopSlice(stats, accounts),
                new ChatSlice());
    }
}

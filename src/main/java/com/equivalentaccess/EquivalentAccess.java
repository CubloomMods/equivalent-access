package com.equivalentaccess;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.app.TabSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.integration.BestiarySlice;
import com.equivalentaccess.features.bestiary.sigil.integration.SummonSlice;
import com.equivalentaccess.features.codex.CodexSlice;
import com.equivalentaccess.features.codex.domain.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.domain.services.ClientFeedbackService;
import com.equivalentaccess.features.codex.game.services.CodexThemesService;
import com.equivalentaccess.features.codex.shop.ShopSlice;
import com.equivalentaccess.features.economy.account.AccountSlice;
import com.equivalentaccess.features.economy.account.game.services.AccountsService;
import com.equivalentaccess.features.economy.condition.game.services.PlayerStatsService;
import com.equivalentaccess.features.economy.knowledge.KnowledgeSlice;
import com.equivalentaccess.features.economy.value.ValueSlice;
import com.equivalentaccess.features.economy.voucher.VoucherSlice;
import com.equivalentaccess.features.estate.integration.IncomeSlice;
import com.equivalentaccess.features.milestones.integration.MilestoneSlice;
import com.equivalentaccess.features.surveyor.integration.LocatorSlice;
import com.equivalentaccess.shared.chat.ChatSlice;
import java.math.BigInteger;
import java.util.List;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

/**
 * Mod entry point. Builds the shared services and composes the features; holds no feature logic.
 */
@Mod(Constants.Mod.MOD_ID)
public final class EquivalentAccess {
    /** Called by NeoForge. */
    public EquivalentAccess(IEventBus modBus) {
        List<FeatureSlice> slices = slices();
        boolean client = FMLEnvironment.dist.isClient();
        HubTabsRegistry tabs = new HubTabsRegistry();
        for (FeatureSlice slice : slices) {
            Constants.Mod.LOG.debug("Registering slice '{}'", slice.name());
            slice.registerCommon(modBus);
            if (client) {
                slice.registerClient(modBus);
                if (slice instanceof TabSlice tabbed) tabbed.registerTabs(modBus, tabs);
            }
        }
    }

    /**
     * Builds every feature with the services they share; the order is the order they register in.
     */
    private static List<FeatureSlice> slices() {
        CodexThemesService themes = new CodexThemesService();
        ClientFeedbackService feedback = new ClientFeedbackService();
        ValueSlice values = new ValueSlice();
        AccountSlice account = new AccountSlice();
        AccountsService accounts = account.accounts();
        IncomeSlice income = new IncomeSlice(accounts, feedback);
        KnowledgeSlice knowledge = new KnowledgeSlice(accounts, values.prices());
        PlayerStatsService stats =
                new PlayerStatsService(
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

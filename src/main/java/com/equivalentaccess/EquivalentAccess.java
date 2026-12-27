package com.equivalentaccess;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.app.TabSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.BestiarySlice;
import com.equivalentaccess.features.codex.CodexSlice;
import com.equivalentaccess.features.codex.client.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.domain.services.ClientFeedbackService;
import com.equivalentaccess.features.codex.game.services.CodexThemesService;
import com.equivalentaccess.features.economy.EconomySlice;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import com.equivalentaccess.features.economy.game.services.PlayerStatsService;
import com.equivalentaccess.features.estate.IncomeSlice;
import com.equivalentaccess.features.milestones.MilestoneSlice;
import com.equivalentaccess.features.surveyor.SurveyorSlice;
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
        EconomySlice economy = new EconomySlice();
        AccountsService accounts = economy.accounts();
        IncomeSlice income = new IncomeSlice(accounts, feedback);
        PlayerStatsService stats =
                new PlayerStatsService(
                        income.statistics(), p -> BigInteger.valueOf(accounts.of(p).balance()));
        BestiarySlice bestiary = new BestiarySlice(accounts, economy.prices(), feedback);
        return List.of(
                economy,
                new CodexSlice(
                        accounts, economy.prices(), economy.client(), themes, feedback, stats),
                income,
                new MilestoneSlice(stats, economy),
                bestiary,
                new SurveyorSlice(accounts, economy.prices()),
                new ChatSlice());
    }
}

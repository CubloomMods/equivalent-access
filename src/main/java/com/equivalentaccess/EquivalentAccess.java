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
import com.equivalentaccess.features.rewards.RewardSlice;
import com.equivalentaccess.features.skills.SkillsSlice;
import com.equivalentaccess.features.surveyor.SurveyorSlice;
import com.equivalentaccess.shared.chat.ChatSlice;
import com.equivalentaccess.shared.config.commands.ConfigCheckCommand;
import com.equivalentaccess.shared.config.datasources.ExampleFilesDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.equivalentaccess.shared.config.handlers.DatapackReloadHandler;
import com.equivalentaccess.shared.config.services.ConfigSourcesService;
import com.equivalentaccess.shared.config.states.DatapackState;
import com.equivalentaccess.shared.platform.calculators.ModPathCalculator;
import java.math.BigInteger;
import java.util.List;
import java.util.function.Function;
import net.minecraft.commands.CommandSourceStack;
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
        // before any feature reads or writes there, which would make the folder look used
        installExamples();
        DatapackState datapacks = new DatapackState();
        new DatapackReloadHandler(datapacks).register();
        ConfigSourcesService sources =
                new ConfigSourcesService(datapacks, ModPathCalculator.config(""));
        List<FeatureSlice> slices = slices(sources);
        new ConfigCheckCommand(
                        sources,
                        slices.stream()
                                .<Function<CommandSourceStack, List<String>>>map(s -> s::problems)
                                .toList())
                .register();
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

    /** Gives a new config folder its examples; the mod runs without them if that fails. */
    private static void installExamples() {
        try {
            new ExampleFilesDataSource(ModPathCalculator.config(""))
                    .install(
                            ExampleFilesDataSource.withShipped(
                                    Constants.Config.EXAMPLES,
                                    Constants.Config.SHIPPED_EXAMPLES_ROOT,
                                    Constants.Config.SHIPPED_EXAMPLES));
        } catch (ConfigException ex) {
            Constants.Mod.LOG.error("Could not write the example config files", ex);
        }
    }

    /**
     * Builds every feature with the services they share; the order is the order they register in.
     */
    private static List<FeatureSlice> slices(ConfigSourcesService sources) {
        CodexThemesService themes = new CodexThemesService();
        ClientFeedbackService feedback = new ClientFeedbackService();
        EconomySlice economy = new EconomySlice(sources);
        AccountsService accounts = economy.accounts();
        IncomeSlice income = new IncomeSlice(accounts, feedback, sources);
        PlayerStatsService stats =
                new PlayerStatsService(
                        income.statistics(), p -> BigInteger.valueOf(accounts.of(p).balance()));
        BestiarySlice bestiary = new BestiarySlice(accounts, economy.prices(), feedback, sources);
        return List.of(
                economy,
                new CodexSlice(
                        accounts,
                        economy.prices(),
                        economy.client(),
                        themes,
                        feedback,
                        stats,
                        sources),
                income,
                new RewardSlice(stats, economy, sources),
                bestiary,
                new SurveyorSlice(accounts, economy.prices(), sources),
                new SkillsSlice(accounts, stats, sources),
                new ChatSlice(sources));
    }
}

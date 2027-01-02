package com.equivalentaccess;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.app.TabSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.BestiarySlice;
import com.equivalentaccess.features.chronicle.IncomeSlice;
import com.equivalentaccess.features.codex.CodexSlice;
import com.equivalentaccess.features.codex.client.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.domain.services.ClientFeedbackService;
import com.equivalentaccess.features.codex.game.services.CodexThemesService;
import com.equivalentaccess.features.economy.EconomySlice;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import com.equivalentaccess.features.economy.game.services.PlayerStatsService;
import com.equivalentaccess.features.rewards.RewardSlice;
import com.equivalentaccess.features.skills.SkillsSlice;
import com.equivalentaccess.features.surveyor.SurveyorSlice;
import com.equivalentaccess.shared.chat.ChatSlice;
import com.equivalentaccess.shared.config.commands.ConfigCheckCommand;
import com.equivalentaccess.shared.config.datasources.DefaultFilesDataSource;
import com.equivalentaccess.shared.config.datasources.JsonResourceDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.equivalentaccess.shared.config.handlers.DatapackReloadHandler;
import com.equivalentaccess.shared.config.services.ConfigSourcesService;
import com.equivalentaccess.shared.config.services.UnknownNamesService;
import com.equivalentaccess.shared.config.states.LowerLayersState;
import com.equivalentaccess.shared.platform.calculators.ModPathCalculator;
import com.equivalentaccess.shared.platform.commands.RootAliasCommand;
import com.equivalentaccess.shared.settings.registries.WorldRulesRegistry;
import com.equivalentaccess.shared.settings.repositories.WorldSettingsRepository;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.math.BigInteger;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Mod entry point. Builds the shared services and composes the features; holds no feature logic.
 */
@Mod(Constants.Mod.MOD_ID)
public final class EquivalentAccess {
    /** Called by NeoForge. */
    public EquivalentAccess(IEventBus modBus, ModContainer container) {
        WorldRulesRegistry rules = new WorldRulesRegistry();
        WorldSettingsRepository world = new WorldSettingsRepository(rules);
        container.registerConfig(ModConfig.Type.COMMON, world.spec());
        // the rules start at the config's values, which are loaded by the time of this event
        modBus.addListener(
                FMLCommonSetupEvent.class,
                event -> {
                    var unused =
                            event.enqueueWork(() ->
                                    rules.register(world.switchStarts(), world.percentStarts()));
                });
        LowerLayersState datapacks =
                new LowerLayersState(
                        defaults(),
                        ModPathCalculator.config(Constants.Config.DEFAULTS_SWITCH_FILE));
        new DatapackReloadHandler(datapacks).register();
        ConfigSourcesService sources =
                new ConfigSourcesService(datapacks, ModPathCalculator.config(""));
        List<FeatureSlice> slices = slices(sources, world);
        UnknownNamesService unknown =
                new UnknownNamesService(
                        ModPathCalculator.config(""),
                        new JsonResourceDataSource<>(
                                Constants.Config.KNOWN_NAMES, Function.identity()));
        new ConfigCheckCommand(
                        sources,
                        Stream.concat(
                                        Stream.<Function<CommandSourceStack, List<String>>>of(
                                                source -> unknown.problems()),
                                        slices.stream()
                                                .<Function<CommandSourceStack, List<String>>>map(
                                                        s -> s::problems))
                                .toList())
                .register();
        // last, so that every command already sits under the root it points at
        NeoForge.EVENT_BUS.addListener(
                EventPriority.LOWEST,
                RegisterCommandsEvent.class,
                event -> RootAliasCommand.register(event.getDispatcher()));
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
     * The mod's defaults by file name, also copied where they can be read; the mod runs without
     * them if they cannot be loaded.
     */
    private static Map<String, JsonObject> defaults() {
        try {
            Map<String, String> shipped =
                    DefaultFilesDataSource.shipped(
                            Constants.Config.SHIPPED_DEFAULTS_ROOT,
                            Constants.Config.SHIPPED_DEFAULTS);
            copy(shipped, Constants.Config.DEFAULTS_COPY_FOLDER);
            copy(
                    DefaultFilesDataSource.shipped(
                            Constants.Config.SHIPPED_EXAMPLES_ROOT,
                            Constants.Config.SHIPPED_EXAMPLES),
                    Constants.Config.EXAMPLES_COPY_FOLDER);
            Map<String, JsonObject> parsed = new LinkedHashMap<>();
            shipped.forEach((name, text) ->
                    parsed.put(name, JsonParser.parseString(text).getAsJsonObject()));
            return parsed;
        } catch (ConfigException | RuntimeException ex) {
            Constants.Mod.LOG.error("Could not load the defaults of the mod", ex);
            return Map.of();
        }
    }

    /** Writes a readable copy into {@code folder}, which the mod itself does not read. */
    private static void copy(Map<String, String> files, String folder) {
        try {
            new DefaultFilesDataSource(ModPathCalculator.config(folder)).write(files);
        } catch (ConfigException ex) {
            Constants.Mod.LOG.error("Could not write the files of {}", folder, ex);
        }
    }

    /**
     * Builds every feature with the services they share; the order is the order they register in.
     */
    private static List<FeatureSlice> slices(
            ConfigSourcesService sources, WorldSettingsRepository world) {
        CodexThemesService themes = new CodexThemesService();
        ClientFeedbackService feedback = new ClientFeedbackService();
        EconomySlice economy = new EconomySlice(sources, world);
        AccountsService accounts = economy.accounts();
        IncomeSlice income = new IncomeSlice(accounts, feedback, sources, world);
        PlayerStatsService stats =
                new PlayerStatsService(
                        income.statistics(), p -> BigInteger.valueOf(accounts.of(p).balance()));
        BestiarySlice bestiary =
                new BestiarySlice(
                        accounts,
                        economy.prices(),
                        feedback,
                        sources,
                        economy.standardPrices(),
                        world);
        return List.of(
                economy,
                new CodexSlice(
                        accounts,
                        economy.prices(),
                        economy.client(),
                        themes,
                        feedback,
                        stats,
                        sources,
                        world),
                income,
                new RewardSlice(stats, economy, sources),
                bestiary,
                new SurveyorSlice(accounts, economy.prices(), sources, world::compassesEnabled),
                new SkillsSlice(accounts, stats, sources, world::skillsEnabled),
                new ChatSlice(sources));
    }
}

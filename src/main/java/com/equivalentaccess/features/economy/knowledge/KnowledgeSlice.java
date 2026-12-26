package com.equivalentaccess.features.economy.knowledge;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.account.game.services.AccountsService;
import com.equivalentaccess.features.economy.knowledge.data.models.KnowledgeSetsModel;
import com.equivalentaccess.features.economy.knowledge.data.repositories.JsonKnowledgeSetRepository;
import com.equivalentaccess.features.economy.knowledge.domain.repositories.KnowledgeSetRepository;
import com.equivalentaccess.features.economy.knowledge.domain.usecases.LearnKnowledgeSetParams;
import com.equivalentaccess.features.economy.knowledge.domain.usecases.LearnKnowledgeSetUseCase;
import com.equivalentaccess.features.economy.knowledge.game.commands.KnowledgeCommand;
import com.equivalentaccess.features.economy.knowledge.game.gateways.PlayerLearnerGateway;
import com.equivalentaccess.features.economy.knowledge.game.items.KnowledgeScrollItem;
import com.equivalentaccess.features.economy.knowledge.game.services.KnowledgeTeacherService;
import com.equivalentaccess.features.economy.value.domain.services.PriceListService;
import com.equivalentaccess.shared.config.datasources.JsonFileDataSource;
import com.equivalentaccess.shared.platform.calculators.ModPathCalculator;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Knowledge Scrolls, the sets file and the learn command. A scroll is {@code
 * equivalent_access:knowledge_scroll[equivalent_access:set="starter"]}.
 */
public final class KnowledgeSlice implements FeatureSlice, KnowledgeTeacherService {
    /** Where the scroll's item data type is registered. */
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, Constants.Mod.MOD_ID);

    /** Which set a scroll teaches. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> SET =
            COMPONENTS.registerComponentType(
                    "set",
                    b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** Where the scroll item is registered. */
    private final DeferredRegister.Items items = DeferredRegister.createItems(Constants.Mod.MOD_ID);

    /** The pack's knowledge sets. */
    private final KnowledgeSetRepository sets =
            new JsonKnowledgeSetRepository(
                    new JsonFileDataSource<>(
                            ModPathCalculator.config("knowledge_sets.json"),
                            Constants.Knowledge.SAMPLE,
                            KnowledgeSetsModel::fromJson),
                    () -> System.nanoTime() / 1_000_000);

    /** Teaches a set. */
    private final LearnKnowledgeSetUseCase learn = new LearnKnowledgeSetUseCase(sets);

    /** The players' accounts. */
    private final AccountsService accounts;

    /** Which items have a value. */
    private final PriceListService prices;

    /** The Knowledge Scroll. */
    private final DeferredHolder<Item, KnowledgeScrollItem> scroll;

    /** Teaches into {@code accounts} the items that {@code prices} values. */
    public KnowledgeSlice(AccountsService accounts, PriceListService prices) {
        this.accounts = accounts;
        this.prices = prices;
        this.scroll =
                items.register(
                        "knowledge_scroll",
                        () ->
                                new KnowledgeScrollItem(
                                        new Item.Properties()
                                                .stacksTo(16)
                                                .component(
                                                        SET.get(), Constants.Knowledge.DEFAULT_SET),
                                        learn,
                                        accounts,
                                        prices));
    }

    /** Teaches a set to a player; empty when there is no such set. */
    @Override
    public Optional<Integer> learn(ServerPlayer player, String setId) {
        return learn.execute(
                new LearnKnowledgeSetParams(
                        setId, new PlayerLearnerGateway(accounts, prices, player)));
    }

    /** Returns "knowledge". */
    @Override
    public String name() {
        return "knowledge";
    }

    /** Adds the registrations, listeners and messages both sides need. */
    @Override
    public void registerCommon(IEventBus modBus) {
        COMPONENTS.register(modBus);
        items.register(modBus);
        modBus.addListener(
                BuildCreativeModeTabContentsEvent.class,
                event -> {
                    if (!event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) return;
                    ItemStack stack = new ItemStack(scroll.get());
                    stack.set(SET.get(), Constants.Knowledge.DEFAULT_SET);
                    event.accept(stack);
                });
        KnowledgeCommand command = new KnowledgeCommand(sets, learn, accounts, prices);
        NeoForge.EVENT_BUS.addListener(
                RegisterCommandsEvent.class, e -> command.register(e.getDispatcher()));
    }
}

package com.equivalentaccess.features.knowledge.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.KnowledgeConstants;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.knowledge.data.JsonKnowledgeSetRepository;
import com.equivalentaccess.features.knowledge.data.KnowledgeSetsModel;
import com.equivalentaccess.features.knowledge.domain.KnowledgeSetRepository;
import com.equivalentaccess.features.knowledge.usecases.LearnKnowledgeSetParams;
import com.equivalentaccess.features.knowledge.usecases.LearnKnowledgeSetUseCase;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.equivalentaccess.shared.platform.ModPaths;
import com.equivalentaccess.shared.platform.ProjectE;
import com.mojang.serialization.Codec;
import java.util.Map;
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
public final class KnowledgeSlice implements FeatureSlice {
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, ModConstants.MOD_ID);

    /** Which set a scroll teaches. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> SET =
            COMPONENTS.registerComponentType(
                    "set",
                    b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    private final DeferredRegister.Items items = DeferredRegister.createItems(ModConstants.MOD_ID);
    private final KnowledgeSetRepository sets =
            new JsonKnowledgeSetRepository(
                    new ReloadingConfig<>(
                            new JsonFileSource<>(
                                    ModPaths.config("knowledge_sets.json"),
                                    KnowledgeConstants.SAMPLE,
                                    KnowledgeSetsModel::fromJson),
                            KnowledgeSetsModel::toEntity,
                            Map.of(),
                            System::currentTimeMillis));
    private final LearnKnowledgeSetUseCase learn = new LearnKnowledgeSetUseCase(sets);
    private final ProjectE projectE;
    private final DeferredHolder<Item, KnowledgeScrollItem> scroll;

    /** Teaches through ProjectE. */
    public KnowledgeSlice(ProjectE projectE) {
        this.projectE = projectE;
        this.scroll =
                items.register(
                        "knowledge_scroll",
                        () ->
                                new KnowledgeScrollItem(
                                        new Item.Properties()
                                                .stacksTo(16)
                                                .component(
                                                        SET.get(), KnowledgeConstants.DEFAULT_SET),
                                        learn,
                                        projectE));
    }

    /** Teaches a set to a player; empty when there is no such set. Other features call this. */
    public Optional<Integer> learn(ServerPlayer player, String setId) {
        return learn.execute(
                new LearnKnowledgeSetParams(setId, new PlayerLearner(projectE, player)));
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
                    stack.set(SET.get(), KnowledgeConstants.DEFAULT_SET);
                    event.accept(stack);
                });
        KnowledgeCommand command = new KnowledgeCommand(sets, learn, projectE);
        NeoForge.EVENT_BUS.addListener(
                RegisterCommandsEvent.class, e -> command.register(e.getDispatcher()));
    }
}

package com.equivalentaccess.features.knowledge.integration;

import com.equivalentaccess.EquivalentAccess;
import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.features.knowledge.data.KnowledgeSetRepository;
import com.equivalentaccess.shared.platform.ProjectEBridge;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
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
 * Slice: Knowledge Scrolls + sets file + command. Scroll:
 * equivalent_access:knowledge_scroll[equivalent_access:set="starter"].
 */
public final class KnowledgeSlice implements FeatureSlice {
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, EquivalentAccess.MOD_ID);
    private static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(EquivalentAccess.MOD_ID);
    private static final KnowledgeSetRepository REPOSITORY = new KnowledgeSetRepository();

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> SET =
            COMPONENTS.registerComponentType(
                    "set",
                    b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    public static final DeferredHolder<Item, KnowledgeScrollItem> SCROLL =
            ITEMS.register(
                    "knowledge_scroll",
                    () ->
                            new KnowledgeScrollItem(
                                    new Item.Properties()
                                            .stacksTo(16)
                                            .component(SET.get(), "starter"),
                                    REPOSITORY));

    /**
     * Public API for other slices: teaches a knowledge set. Returns newly learned count, or -1 if
     * the set is unknown.
     */
    public static int learnSet(net.minecraft.server.level.ServerPlayer player, String setId) {
        var items = REPOSITORY.resolve(setId);
        if (items.isEmpty()) return -1;
        int learned = 0;
        for (Item item : items.get()) if (ProjectEBridge.learn(player, item)) learned++;
        return learned;
    }

    @Override
    public String name() {
        return "knowledge";
    }

    @Override
    public void registerCommon(IEventBus modBus) {
        COMPONENTS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(
                BuildCreativeModeTabContentsEvent.class,
                event -> {
                    if (event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) {
                        ItemStack stack = new ItemStack(SCROLL.get());
                        stack.set(SET.get(), "starter");
                        event.accept(stack);
                    }
                });
        KnowledgeCommand command = new KnowledgeCommand(REPOSITORY);
        NeoForge.EVENT_BUS.addListener(
                RegisterCommandsEvent.class, e -> command.register(e.getDispatcher()));
    }
}

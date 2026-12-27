package com.equivalentaccess.features.surveyor.client.handlers;

import com.equivalentaccess.features.surveyor.client.renderers.CompassRenderer;
import com.equivalentaccess.features.surveyor.client.repositories.CompassArtRepository;
import java.util.function.Supplier;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Gives the compass its own drawing on the client. */
public final class CompassClientHandler implements IClientItemExtensions {
    /** The pictures of the compasses. */
    private final CompassArtRepository art = new CompassArtRepository();

    /** Made on first use, once the game is ready to draw. */
    private CompassRenderer renderer;

    /** Draws {@code item} as a compass and reloads its pictures with the resource packs. */
    public static void register(IEventBus modBus, Supplier<? extends Item> item) {
        CompassClientHandler handler = new CompassClientHandler();
        modBus.addListener(
                (RegisterClientExtensionsEvent event) -> event.registerItem(handler, item.get()));
        modBus.addListener((RegisterClientReloadListenersEvent event) ->
                event.registerReloadListener(
                        (ResourceManagerReloadListener) manager -> handler.art.clear()));
    }

    /** The compass renderer. */
    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        if (renderer == null) renderer = new CompassRenderer(art);
        return renderer;
    }
}

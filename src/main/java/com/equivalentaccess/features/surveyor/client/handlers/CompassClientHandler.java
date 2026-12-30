package com.equivalentaccess.features.surveyor.client.handlers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.client.renderers.CompassRenderer;
import com.equivalentaccess.features.surveyor.client.repositories.CompassArtRepository;
import com.equivalentaccess.features.surveyor.client.services.NeedleService;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Gives the compass its own drawing on the client. */
public final class CompassClientHandler implements IClientItemExtensions {
    /** The pictures of the compasses. */
    private final CompassArtRepository art = new CompassArtRepository();

    /** Where each needle is, shared by the layers and a pack's own model. */
    private final NeedleService needles = new NeedleService();

    /** Made on first use, once the game is ready to draw. */
    private CompassRenderer renderer;

    /** Draws {@code item} as a compass and reloads its pictures with the resource packs. */
    public static void register(IEventBus modBus, Supplier<? extends Item> item) {
        CompassDistanceHandler.register(modBus, item);
        CompassClientHandler handler = new CompassClientHandler();
        modBus.addListener(
                (RegisterClientExtensionsEvent event) -> event.registerItem(handler, item.get()));
        modBus.addListener(
                (ModelEvent.RegisterAdditional event) -> packModels().forEach(event::register));
        modBus.addListener((FMLClientSetupEvent event) -> {
            var unused = event.enqueueWork(() -> handler.offerAngle(item.get()));
        });
        modBus.addListener((RegisterClientReloadListenersEvent event) ->
                event.registerReloadListener(
                        (ResourceManagerReloadListener) manager -> handler.art.clear()));
    }

    /** The compass renderer. */
    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        if (renderer == null) renderer = new CompassRenderer(art, needles);
        return renderer;
    }

    /** The whole models the loaded resource packs give looks. */
    private static List<ModelResourceLocation> packModels() {
        String folder = "models/" + Constants.Compass.MODEL_FOLDER;
        return Minecraft.getInstance()
                .getResourceManager()
                .listResources(folder, path -> path.getPath().endsWith(".json"))
                .keySet()
                .stream()
                .filter(path -> path.getNamespace().equals(Constants.Mod.MOD_ID))
                .map(path -> path.getPath())
                .map(path -> path.substring("models/".length(), path.length() - ".json".length()))
                .map(path -> ModelResourceLocation.standalone(ModIdFormatter.id(path)))
                .toList();
    }

    /** Lets a pack's model pick a frame by the needle's angle, as a part of a full turn. */
    private void offerAngle(Item item) {
        ItemProperties.register(
                item,
                ModIdFormatter.id(Constants.Compass.ANGLE_PROPERTY),
                (stack, level, entity, seed) -> needles.degrees(stack) / 360f);
    }
}

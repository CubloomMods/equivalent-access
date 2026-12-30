package com.equivalentaccess.features.surveyor.client.handlers;

import com.equivalentaccess.features.surveyor.domain.calculators.CompassDistanceCalculator;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.game.registries.CompassItemsRegistry;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Says how far a compass's place is: above the hotbar while it is held, and in its tooltip. */
public final class CompassDistanceHandler {
    /** The compass item. */
    private final Supplier<? extends Item> compass;

    /** Watches for {@code compass}. */
    private CompassDistanceHandler(Supplier<? extends Item> compass) {
        this.compass = compass;
    }

    /** Adds the line and the tooltip of {@code item}. */
    static void register(IEventBus modBus, Supplier<? extends Item> item) {
        CompassDistanceHandler handler = new CompassDistanceHandler(item);
        modBus.addListener((RegisterGuiLayersEvent event) ->
                event.registerAbove(
                        VanillaGuiLayers.HOTBAR,
                        ModIdFormatter.id("compass_distance"),
                        handler::draw));
        NeoForge.EVENT_BUS.addListener(ItemTooltipEvent.class, handler::tooltip);
    }

    /** The distance of this stack from the player, when it is a compass that has found a spot. */
    private OptionalLong distance(ItemStack stack) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !stack.is(compass.get())) return OptionalLong.empty();
        // a search under way is about to change where the needle points
        if (stack.has(CompassItemsRegistry.SEARCHING.get())) return OptionalLong.empty();
        FoundSpotEntity spot = stack.get(CompassItemsRegistry.SPOT.get());
        if (spot == null) return OptionalLong.empty();
        return CompassDistanceCalculator.of(
                spot,
                player.level().dimension().location().toString(),
                player.getX(),
                player.getZ());
    }

    /** The line above the hotbar, clear of the game's own messages. */
    private void draw(GuiGraphics g, DeltaTracker delta) {
        Minecraft game = Minecraft.getInstance();
        LocalPlayer player = game.player;
        if (player == null || game.options.hideGui) return;
        Optional<ItemStack> held =
                Optional.of(player.getMainHandItem())
                        .filter(stack -> stack.is(compass.get()))
                        .or(() -> Optional.of(player.getOffhandItem()));
        held.ifPresent(stack ->
                distance(stack)
                        .ifPresent(blocks -> {
                            // the game draws its messages this far up, so the line goes above them
                            int messages =
                                    Math.max(
                                            Math.max(game.gui.leftHeight, game.gui.rightHeight) + 9,
                                            68);
                            g.drawCenteredString(
                                    game.font,
                                    words(
                                            "hud",
                                            stack.getHoverName(),
                                            String.format(Locale.ROOT, "%,d", blocks)),
                                    g.guiWidth() / 2,
                                    g.guiHeight() - messages - 16,
                                    0xFFFFFFFF);
                        }));
    }

    /** Adds how far the place is under the compass's name. */
    private void tooltip(ItemTooltipEvent event) {
        distance(event.getItemStack())
                .ifPresent(blocks ->
                        event.getToolTip()
                                .add(
                                        Math.min(1, event.getToolTip().size()),
                                        words("away", String.format(Locale.ROOT, "%,d", blocks))
                                                .copy()
                                                .withStyle(ChatFormatting.GOLD)));
    }

    /** One translated line about a compass. */
    private static Component words(String key, Object... args) {
        return Component.translatable("message.equivalent_access.compass." + key, args);
    }
}

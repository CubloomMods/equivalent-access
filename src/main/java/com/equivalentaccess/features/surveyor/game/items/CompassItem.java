package com.equivalentaccess.features.surveyor.game.items;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.CompassCatalogEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.repositories.CompassRepository;
import com.equivalentaccess.features.surveyor.domain.usecases.SearchCompassParams;
import com.equivalentaccess.features.surveyor.domain.usecases.SearchCompassResult;
import com.equivalentaccess.features.surveyor.domain.usecases.SearchCompassUseCase;
import com.equivalentaccess.features.surveyor.game.formatters.PlaceNameFormatter;
import com.equivalentaccess.features.surveyor.game.gateways.LevelStructureSearchGateway;
import com.equivalentaccess.features.surveyor.game.registries.CompassItemsRegistry;
import com.equivalentaccess.features.surveyor.game.repositories.PlayerOwnedCompassRepository;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** A compass to one kind of place. Using it spins the needle, then searches from the player. */
public final class CompassItem extends Item {
    /** The places and the reach. */
    private final CompassRepository catalog;

    /** Searches and remembers. */
    private final SearchCompassUseCase search = new SearchCompassUseCase();

    /** A compass for the places of {@code catalog}. */
    public CompassItem(Properties properties, CompassRepository catalog) {
        super(properties);
        this.catalog = catalog;
    }

    /** Starts the needle spinning; every compass then rests a while. */
    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            stack.set(
                    CompassItemsRegistry.SEARCHING.get(),
                    level.getGameTime() + Constants.Compass.SPIN_TICKS);
            player.getCooldowns().addCooldown(this, Constants.Compass.COOLDOWN_TICKS);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /** Searches once the needle has spun long enough. */
    @Override
    public void inventoryTick(
            ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        Long until = stack.get(CompassItemsRegistry.SEARCHING.get());
        if (until == null || !(entity instanceof ServerPlayer player)) return;
        if (until > level.getGameTime()
                && until - level.getGameTime() <= Constants.Compass.SPIN_TICKS) return;
        stack.remove(CompassItemsRegistry.SEARCHING.get());
        finish(stack, player);
    }

    /** Keeps the hand still while the needle's data changes. */
    @Override
    public boolean shouldCauseReequipAnimation(
            ItemStack before, ItemStack after, boolean slotChanged) {
        return slotChanged || before.getItem() != after.getItem();
    }

    /** A compass cannot be hidden in a shulker box or a bundle. */
    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    /** Says in the tooltip what using the item does. */
    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(
                Component.translatable("tooltip.equivalent_access.compass")
                        .withStyle(ChatFormatting.GRAY));
    }

    /** Searches, points the needle and tells the player. */
    private void finish(ItemStack stack, ServerPlayer player) {
        CompassCatalogEntity current = catalog.get();
        String id = stack.getOrDefault(CompassItemsRegistry.PLACE.get(), "");
        Optional<PlaceEntity> place =
                current.places().stream().filter(each -> each.id().equals(id)).findFirst();
        SearchCompassResult result =
                search.execute(
                        new SearchCompassParams(
                                place,
                                current.searchRadiusChunks(),
                                new PlayerOwnedCompassRepository(player),
                                new LevelStructureSearchGateway(player)));
        result.spot()
                .ifPresentOrElse(
                        spot -> stack.set(CompassItemsRegistry.SPOT.get(), spot),
                        () -> {
                            if (result.outcome() == Enums.SearchOutcome.NOTHING) {
                                stack.remove(CompassItemsRegistry.SPOT.get());
                            }
                        });
        place.ifPresent(found -> tell(player, found, result));
    }

    /** The line above the hotbar, and the sound of news. */
    private static void tell(ServerPlayer player, PlaceEntity place, SearchCompassResult result) {
        Component name = PlaceNameFormatter.of(place);
        String key = "message.equivalent_access.compass.";
        switch (result.outcome()) {
            case NEW_PLACE -> {
                show(
                        player,
                        Component.translatable(key + "new", name, result.distance())
                                .withStyle(ChatFormatting.GOLD));
                play(player, Constants.Compass.FOUND_SOUND);
            }
            case SAME_PLACE ->
                    show(player, Component.translatable(key + "same", name, result.distance()));
            case NOTHING -> {
                show(
                        player,
                        Component.translatable(key + "nothing", name)
                                .withStyle(ChatFormatting.RED));
                play(player, Constants.Compass.NOTHING_SOUND);
            }
            case OTHER_DIMENSION -> {
                // the drifting needle says it
            }
        }
    }

    /** Shows a line where item names appear. */
    private static void show(ServerPlayer player, Component line) {
        player.displayClientMessage(line, true);
    }

    /** Plays a sound only this player hears. */
    private static void play(ServerPlayer player, String sound) {
        player.playNotifySound(
                SoundEvent.createVariableRangeEvent(ModIdFormatter.id(sound)),
                SoundSource.PLAYERS,
                1f,
                1f);
    }
}

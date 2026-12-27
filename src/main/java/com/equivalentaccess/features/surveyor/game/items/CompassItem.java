package com.equivalentaccess.features.surveyor.game.items;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.CompassCatalogEntity;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.entities.SearchProgressEntity;
import com.equivalentaccess.features.surveyor.domain.repositories.CompassRepository;
import com.equivalentaccess.features.surveyor.domain.states.RunningSearchState;
import com.equivalentaccess.features.surveyor.domain.usecases.BeginSearchParams;
import com.equivalentaccess.features.surveyor.domain.usecases.BeginSearchResult;
import com.equivalentaccess.features.surveyor.domain.usecases.BeginSearchUseCase;
import com.equivalentaccess.features.surveyor.domain.usecases.FinishSearchParams;
import com.equivalentaccess.features.surveyor.domain.usecases.FinishSearchUseCase;
import com.equivalentaccess.features.surveyor.domain.usecases.SearchCompassResult;
import com.equivalentaccess.features.surveyor.game.formatters.PlaceNameFormatter;
import com.equivalentaccess.features.surveyor.game.gateways.LevelStructureSearchGateway;
import com.equivalentaccess.features.surveyor.game.registries.CompassItemsRegistry;
import com.equivalentaccess.features.surveyor.game.repositories.PlayerOwnedCompassRepository;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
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

    /** Starts a search. */
    private final BeginSearchUseCase begin = new BeginSearchUseCase();

    /** Remembers what a search found. */
    private final FinishSearchUseCase end = new FinishSearchUseCase();

    /** The searches running. */
    private final RunningSearchState searches;

    /** A compass for the places of {@code catalog}, searching in {@code searches}. */
    public CompassItem(
            Properties properties, CompassRepository catalog, RunningSearchState searches) {
        super(properties);
        this.searches = searches;
        this.catalog = catalog;
    }

    /** Starts the needle spinning; every compass then rests a while. */
    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // a search under way is not started over
        if (!level.isClientSide() && !searches.claim(player.getUUID(), level.getGameTime())) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide()) {
            stack.set(
                    CompassItemsRegistry.SEARCHING.get(),
                    level.getGameTime() + Constants.Compass.SPIN_TICKS);
            player.getCooldowns().addCooldown(this, Constants.Compass.COOLDOWN_TICKS);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /**
     * Removes another player's compass. Otherwise, once the needle has spun a moment, searches a
     * little each tick until it is over.
     */
    @Override
    public void inventoryTick(
            ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!(entity instanceof ServerPlayer player)) return;
        UUID owner = stack.get(CompassItemsRegistry.OWNER.get());
        if (owner != null && !owner.equals(player.getUUID())) {
            stack.setCount(0);
            return;
        }
        Long until = stack.get(CompassItemsRegistry.SEARCHING.get());
        if (until == null) return;
        long now = level.getGameTime();
        if (until > now && until - now <= Constants.Compass.SPIN_TICKS) return;
        String id = stack.getOrDefault(CompassItemsRegistry.PLACE.get(), "");
        Optional<SearchProgressEntity> progress = searches.step(player.getUUID(), id, now);
        if (progress.isEmpty()) {
            // another compass's search goes first, so that two cannot restart each other
            if (!searches.busy(player.getUUID(), now)) start(stack, player, id, now);
        } else if (!progress.get().pending()) {
            finish(stack, player, id, progress.get().spot());
        }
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

    /** Starts the search, or says at once why there is none. */
    private void start(ItemStack stack, ServerPlayer player, String id, long now) {
        CompassCatalogEntity current = catalog.get();
        BeginSearchResult begun =
                begin.execute(
                        new BeginSearchParams(
                                place(current, id),
                                current.searchRings(),
                                new LevelStructureSearchGateway(player)));
        begun.running()
                .ifPresent(running ->
                        searches.start(
                                player.getUUID(),
                                id,
                                now,
                                now
                                        + (long) current.searchSeconds()
                                                * Constants.Compass.TICKS_PER_SECOND,
                                running));
        begun.ended()
                .ifPresent(outcome ->
                        show(
                                stack,
                                player,
                                id,
                                new SearchCompassResult(outcome, Optional.empty(), 0)));
    }

    /** Remembers what the search found and shows it. */
    private void finish(
            ItemStack stack, ServerPlayer player, String id, Optional<FoundSpotEntity> found) {
        show(
                stack,
                player,
                id,
                end.execute(
                        new FinishSearchParams(
                                id,
                                found,
                                player.serverLevel().dimension().location().toString(),
                                player.getX(),
                                player.getZ(),
                                new PlayerOwnedCompassRepository(player))));
    }

    /** Stops the spin, points the needle and tells the player. */
    private void show(ItemStack stack, ServerPlayer player, String id, SearchCompassResult result) {
        stack.remove(CompassItemsRegistry.SEARCHING.get());
        if (result.outcome() == Enums.SearchOutcome.OTHER_DIMENSION) {
            stack.set(
                    CompassItemsRegistry.ASTRAY.get(),
                    player.serverLevel().dimension().location().toString());
        } else {
            stack.remove(CompassItemsRegistry.ASTRAY.get());
        }
        result.spot()
                .ifPresentOrElse(
                        spot -> stack.set(CompassItemsRegistry.SPOT.get(), spot),
                        () -> {
                            if (result.outcome() == Enums.SearchOutcome.NOTHING) {
                                stack.remove(CompassItemsRegistry.SPOT.get());
                            }
                        });
        place(catalog.get(), id).ifPresent(found -> tell(player, found, result));
    }

    /** The place of this id, while the pack sells it. */
    private static Optional<PlaceEntity> place(CompassCatalogEntity catalog, String id) {
        return catalog.places().stream().filter(each -> each.id().equals(id)).findFirst();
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

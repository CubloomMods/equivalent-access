package com.equivalentaccess.features.surveyor.game.services;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.domain.entities.AccountEntity;
import com.equivalentaccess.features.economy.domain.services.PriceListService;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import com.equivalentaccess.features.surveyor.domain.calculators.CompassRowsCalculator;
import com.equivalentaccess.features.surveyor.domain.calculators.PlaceListingCalculator;
import com.equivalentaccess.features.surveyor.domain.entities.CompassCatalogEntity;
import com.equivalentaccess.features.surveyor.domain.entities.ListedPlaceEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.repositories.CompassRepository;
import com.equivalentaccess.features.surveyor.domain.repositories.OwnedCompassRepository;
import com.equivalentaccess.features.surveyor.domain.usecases.BuyCompassParams;
import com.equivalentaccess.features.surveyor.domain.usecases.BuyCompassUseCase;
import com.equivalentaccess.features.surveyor.domain.usecases.ReturnCompassParams;
import com.equivalentaccess.features.surveyor.domain.usecases.ReturnCompassUseCase;
import com.equivalentaccess.features.surveyor.domain.usecases.TakeCompassParams;
import com.equivalentaccess.features.surveyor.domain.usecases.TakeCompassUseCase;
import com.equivalentaccess.features.surveyor.domain.usecases.ToggleFavouriteParams;
import com.equivalentaccess.features.surveyor.domain.usecases.ToggleFavouriteUseCase;
import com.equivalentaccess.features.surveyor.game.gateways.LevelStructureInfoGateway;
import com.equivalentaccess.features.surveyor.game.gateways.PlayerCompassInventoryGateway;
import com.equivalentaccess.features.surveyor.game.payloads.CompassStatePayload;
import com.equivalentaccess.features.surveyor.game.repositories.PlayerFavouritePlacesRepository;
import com.equivalentaccess.features.surveyor.game.repositories.PlayerOwnedCompassRepository;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.PacketDistributor;

/** Answers a player's Codex about compasses: lists them, sells them and hands them out. */
public final class CompassDeskService {
    /** The places and prices. */
    private final CompassRepository catalog;

    /** What items are worth. */
    private final PriceListService prices;

    /** The players' money. */
    private final AccountsService accounts;

    /** The compass item. */
    private final Item item;

    /** Sells once. */
    private final BuyCompassUseCase buy = new BuyCompassUseCase();

    /** Hands out. */
    private final TakeCompassUseCase take = new TakeCompassUseCase();

    /** Takes back. */
    private final ReturnCompassUseCase giveBack = new ReturnCompassUseCase();

    /** Marks favourites. */
    private final ToggleFavouriteUseCase mark = new ToggleFavouriteUseCase();

    /** Whether the world has the feature on. */
    private final BooleanSupplier on;

    /** Serves the places of {@code catalog} as {@code item}, paid from {@code accounts}. */
    public CompassDeskService(
            CompassRepository catalog,
            AccountsService accounts,
            PriceListService prices,
            Item item,
            BooleanSupplier on) {
        this.on = on;
        this.prices = prices;
        this.catalog = catalog;
        this.accounts = accounts;
        this.item = item;
    }

    /** Sends the player every place and where they stand with it. */
    public void sendState(ServerPlayer player) {
        OwnedCompassRepository owned = new PlayerOwnedCompassRepository(player);
        PlayerCompassInventoryGateway inventory =
                new PlayerCompassInventoryGateway(player, item, Optional.empty(), owned);
        PacketDistributor.sendToPlayer(
                player,
                new CompassStatePayload(
                        CompassRowsCalculator.rows(
                                // no rows takes the tab away
                                on.getAsBoolean() ? listed(player) : List.of(),
                                owned,
                                inventory,
                                new PlayerFavouritePlacesRepository(player),
                                unlearned(player),
                                id -> known(BuiltInRegistries.ENTITY_TYPE, id),
                                id -> known(BuiltInRegistries.ITEM, id)),
                        catalog.get().icons(),
                        catalog.get().metals()));
    }

    /** Does what was asked, says why not if it could not, and sends the new state. */
    public void act(ServerPlayer player, String id, Enums.CompassAction action) {
        if (!on.getAsBoolean()) return;
        CompassCatalogEntity current = catalog.get();
        Optional<PlaceEntity> place =
                current.places().stream().filter(each -> each.id().equals(id)).findFirst();
        OwnedCompassRepository owned = new PlayerOwnedCompassRepository(player);
        PlayerCompassInventoryGateway inventory =
                new PlayerCompassInventoryGateway(player, item, place, owned);
        Optional<Failure> failure =
                switch (action) {
                    case BUY -> {
                        boolean sold =
                                listed(player).stream()
                                        .anyMatch(each -> each.place().id().equals(id));
                        yield buy.execute(
                                new BuyCompassParams(
                                        sold ? place : Optional.empty(),
                                        owned,
                                        accounts.of(player)));
                    }
                    case TAKE -> take.execute(new TakeCompassParams(id, owned, inventory));
                    case RETURN -> giveBack.execute(new ReturnCompassParams(id, inventory));
                    case FAVOURITE ->
                            mark.execute(
                                    new ToggleFavouriteParams(
                                            place, new PlayerFavouritePlacesRepository(player)));
                };
        failure.map(Failure::reason)
                .filter(reason -> reason == Enums.FailureReason.NO_ROOM)
                .ifPresent(reason ->
                        player.displayClientMessage(
                                Component.translatable("message.equivalent_access.compass.no_room"),
                                true));
        sendState(player);
    }

    /** Whether the player could still learn an item by selling it. */
    private Predicate<String> unlearned(ServerPlayer player) {
        AccountEntity account = accounts.of(player);
        return item ->
                prices.hasValue(item)
                        && prices.teaches(item)
                                .filter(taught -> !account.knows(taught))
                                .isPresent();
    }

    /** Whether the game has something of this id, so that a missing mod's is not shown. */
    private static boolean known(Registry<?> registry, String id) {
        return registry.containsKey(ResourceLocation.parse(id));
    }

    /** The places the game has a structure for. */
    private List<ListedPlaceEntity> listed(ServerPlayer player) {
        return PlaceListingCalculator.list(
                catalog.get(), new LevelStructureInfoGateway(player.server));
    }
}

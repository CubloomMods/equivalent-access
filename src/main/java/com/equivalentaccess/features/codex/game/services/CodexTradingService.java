package com.equivalentaccess.features.codex.game.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.CodexSlice;
import com.equivalentaccess.features.codex.domain.calculators.GridClickCalculator;
import com.equivalentaccess.features.codex.domain.calculators.RoomCalculator;
import com.equivalentaccess.features.codex.domain.entities.TradeStackEntity;
import com.equivalentaccess.features.codex.domain.usecases.BuyParams;
import com.equivalentaccess.features.codex.domain.usecases.BuyResult;
import com.equivalentaccess.features.codex.domain.usecases.BuyUseCase;
import com.equivalentaccess.features.codex.domain.usecases.SellParams;
import com.equivalentaccess.features.codex.domain.usecases.SellResult;
import com.equivalentaccess.features.codex.domain.usecases.SellUseCase;
import com.equivalentaccess.features.codex.game.dtos.CatalogEntryDto;
import com.equivalentaccess.features.codex.game.dtos.ContentLineDto;
import com.equivalentaccess.features.codex.game.mappers.ItemTradeStackMapper;
import com.equivalentaccess.features.codex.game.menus.CodexMenu;
import com.equivalentaccess.features.codex.game.payloads.CatalogPayload;
import com.equivalentaccess.features.codex.game.payloads.ConfirmSalePayload;
import com.equivalentaccess.features.codex.game.payloads.MarksPayload;
import com.equivalentaccess.features.codex.game.payloads.NoticePayload;
import com.equivalentaccess.features.codex.game.payloads.SoldPayload;
import com.equivalentaccess.features.codex.game.states.PendingSaleState;
import com.equivalentaccess.features.economy.domain.entities.AccountEntity;
import com.equivalentaccess.features.economy.domain.services.PriceListService;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.network.PacketDistributor;

/** The server side of the Codex: sells, buys and tells the client what it can buy. */
public final class CodexTradingService {
    /** The players' money and learned items. */
    private final AccountsService accounts;

    /** What items are worth. */
    private final PriceListService prices;

    /** Decides a sale. */
    private final SellUseCase sell;

    /** Decides a purchase. */
    private final BuyUseCase buy;

    /** Trades over these accounts and prices. */
    public CodexTradingService(
            AccountsService accounts, PriceListService prices, SellUseCase sell, BuyUseCase buy) {
        this.accounts = accounts;
        this.prices = prices;
        this.sell = sell;
        this.buy = buy;
    }

    /** Sells {@code amount} of the stack at {@code source}, or asks first. */
    public void sell(
            ServerPlayer player, CodexMenu menu, int source, int amount, boolean confirmed) {
        ItemStack stack = at(menu, source);
        int count = Math.min(amount, stack.getCount());
        if (stack.isEmpty() || count <= 0) return;
        TradeStackEntity offered =
                ItemTradeStackMapper.of(
                        stack.copyWithCount(count),
                        player.registryAccess(),
                        item -> BrandNewService.of(item, player),
                        prices::keys);
        AccountEntity account = accounts.of(player);
        boolean taught = account.knows(prices.lockKey(offered.itemId()));
        SellResult result = sell.execute(new SellParams(offered, confirmed, account));
        if (result.failure().isEmpty()) {
            stack.shrink(count);
            PacketDistributor.sendToPlayer(player, new SoldPayload(result.quote().total()));
            if (source != Constants.Codex.CURSOR) menu.getSlot(source).setChanged();
            if (!taught || !offered.contents().isEmpty()) sendCatalog(player);
        } else if (result.failure().get().reason() == Enums.FailureReason.NOT_CONFIRMED) {
            int question = menu.nextQuestion();
            menu.setPending(
                    Optional.of(new PendingSaleState(question, source, count, stack.copy())));
            PacketDistributor.sendToPlayer(
                    player,
                    new ConfirmSalePayload(
                            menu.containerId,
                            question,
                            stack.getHoverName(),
                            count,
                            result.quote().total(),
                            lines(stack.copyWithCount(count)),
                            offered.worstHolding() == Enums.Holding.UNKNOWN,
                            offered.holdsAny(id -> !prices.buysBack(id))));
        } else {
            refuse(player, result.failure().get().reason(), result.quote().untradable());
        }
        menu.broadcastChanges();
    }

    /** Sells what was asked about, if the player agreed and it is still the same stack. */
    public void answer(ServerPlayer player, CodexMenu menu, int question, boolean agreed) {
        Optional<PendingSaleState> asked = menu.pending().filter(p -> p.question() == question);
        if (asked.isEmpty()) return; // an answer to a question that was replaced
        menu.setPending(Optional.empty());
        asked.filter(p -> agreed && ItemStack.matches(at(menu, p.source()), p.stack()))
                .ifPresent(p -> sell(player, menu, p.source(), p.count(), true));
    }

    /** Puts one bought item on the cursor, or a stack of them in the inventory. */
    public void buy(ServerPlayer player, CodexMenu menu, String itemId, boolean wholeStack) {
        Optional<Item> item =
                Optional.ofNullable(ResourceLocation.tryParse(itemId))
                        .flatMap(BuiltInRegistries.ITEM::getOptional);
        if (item.isEmpty()) return;
        ItemStack one = new ItemStack(item.get());
        ItemStack carried = menu.getCarried();
        int stackSize = one.getMaxStackSize();
        int room =
                wholeStack
                        ? inventoryRoom(player, one)
                        : RoomCalculator.onCursor(
                                carried.isEmpty(),
                                ItemStack.isSameItemSameComponents(carried, one),
                                carried.getCount(),
                                stackSize);
        BuyResult result =
                buy.execute(
                        new BuyParams(
                                itemId, wholeStack ? stackSize : 1, room, accounts.of(player)));
        if (result.failure().isPresent()) {
            refuse(player, result.failure().get().reason(), Set.of());
        } else if (wholeStack) {
            player.getInventory().add(one.copyWithCount(result.count()));
        } else if (carried.isEmpty()) {
            menu.setCarried(one.copyWithCount(result.count()));
            menu.origin().purchased();
        } else {
            carried.grow(result.count());
            menu.origin().purchased();
        }
        menu.broadcastChanges();
    }

    /**
     * The grid was clicked with something held: what came from the inventory is sold, all of it or
     * {@code one}; what was bought buys one more on its own cell, {@code itemId}, and else stays.
     */
    public void gridClick(
            ServerPlayer player, CodexMenu menu, String itemId, boolean one, boolean wholeStack) {
        ItemStack carried = menu.getCarried();
        if (carried.isEmpty()) return;
        boolean own = BuiltInRegistries.ITEM.getKey(carried.getItem()).toString().equals(itemId);
        switch (GridClickCalculator.of(menu.origin().bought(), own)) {
            case SELL ->
                    sell(player, menu, Constants.Codex.CURSOR, one ? 1 : carried.getCount(), false);
            case BUY -> buy(player, menu, itemId, wholeStack);
            case NOTHING -> {}
        }
    }

    /** Flips the favourite mark of an item that exists. */
    public void toggleFavourite(ServerPlayer player, String itemId) {
        boolean exists =
                Optional.ofNullable(ResourceLocation.tryParse(itemId))
                        .flatMap(BuiltInRegistries.ITEM::getOptional)
                        .isPresent();
        if (!exists) return;
        accounts.of(player).toggleFavourite(itemId);
        sendMarks(player);
    }

    /**
     * Locks or unlocks what is in an inventory slot: an item that does not stack on its own, any
     * other as every item of its kind.
     */
    public void toggleLock(ServerPlayer player, CodexMenu menu, int slot) {
        if (slot < 0 || slot >= Constants.Codex.INVENTORY_SLOTS) return;
        ItemStack stack = menu.getSlot(slot).getItem();
        if (stack.isEmpty()) return;
        if (stack.getMaxStackSize() > 1) {
            accounts.of(player)
                    .toggleLock(
                            prices.lockKey(
                                    BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()));
            sendMarks(player);
            return;
        }
        if (stack.has(CodexSlice.LOCKED.get())) {
            stack.remove(CodexSlice.LOCKED.get());
        } else {
            stack.set(CodexSlice.LOCKED.get(), Unit.INSTANCE);
        }
        menu.getSlot(slot).setChanged();
        menu.broadcastChanges();
    }

    /** Tells the client the player's favourites and locks. */
    public void sendMarks(ServerPlayer player) {
        AccountEntity account = accounts.of(player);
        PacketDistributor.sendToPlayer(
                player,
                new MarksPayload(List.copyOf(account.favourites()), List.copyOf(account.locked())));
    }

    /** Tells the client every learned item that has a price. */
    public void sendCatalog(ServerPlayer player) {
        List<CatalogEntryDto> entries =
                accounts.of(player).learned().stream()
                        .filter(prices::canBuy)
                        .sorted()
                        .map(id ->
                                new CatalogEntryDto(
                                        id, prices.buyPrice(id), prices.sellPrice(id, 0, 0)))
                        .toList();
        PacketDistributor.sendToPlayer(player, new CatalogPayload(entries));
    }

    /** The stack at a slot of the menu, or the one on the cursor. */
    private static ItemStack at(CodexMenu menu, int source) {
        return source == Constants.Codex.CURSOR
                ? menu.getCarried()
                : menu.getSlot(source).getItem();
    }

    /** How many more of this stack the inventory can take. */
    private static int inventoryRoom(ServerPlayer player, ItemStack one) {
        int room = 0;
        for (ItemStack held : player.getInventory().items) {
            room +=
                    RoomCalculator.onCursor(
                            held.isEmpty(),
                            ItemStack.isSameItemSameComponents(held, one),
                            held.getCount(),
                            one.getMaxStackSize());
        }
        return room;
    }

    /** What is inside the offered stack, totalled by the name each stack shows. */
    private static List<ContentLineDto> lines(ItemStack offered) {
        Map<Component, Integer> found = new LinkedHashMap<>();
        count(found, offered, offered.getCount(), 0);
        return found.entrySet().stream()
                .map(e -> new ContentLineDto(e.getKey(), e.getValue()))
                .toList();
    }

    /**
     * Adds what a holder contains, times how many holders there are; copies the game made are not.
     */
    private static void count(
            Map<Component, Integer> found, ItemStack holder, int times, int depth) {
        if (depth > Constants.Trade.DEEPEST_CONTENTS) return;
        Stream.of(
                        holder.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
                                .nonEmptyStream(),
                        holder.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY)
                                .itemCopyStream(),
                        holder
                                .getOrDefault(
                                        DataComponents.CHARGED_PROJECTILES,
                                        ChargedProjectiles.EMPTY)
                                .getItems()
                                .stream())
                .flatMap(Function.identity())
                .filter(inside -> !inside.has(DataComponents.INTANGIBLE_PROJECTILE))
                .forEach(inside -> {
                    found.merge(inside.getHoverName(), inside.getCount() * times, Integer::sum);
                    count(found, inside, inside.getCount() * times, depth + 1);
                });
    }

    /** Tells the player why a sale was refused. */
    private static void refuse(
            ServerPlayer player, Enums.FailureReason reason, Set<String> untradable) {
        MutableComponent message =
                Component.translatable(
                        "message.equivalent_access.trade_"
                                + reason.name().toLowerCase(Locale.ROOT));
        String separator = ": ";
        for (String id : untradable) {
            if (reason != Enums.FailureReason.CONTENT_NOT_TRADABLE) break;
            message.append(separator);
            separator = ", ";
            Optional.ofNullable(ResourceLocation.tryParse(id))
                    .flatMap(BuiltInRegistries.ITEM::getOptional)
                    .ifPresent(item -> message.append(item.getDescription()));
        }
        PacketDistributor.sendToPlayer(player, new NoticePayload(message));
    }
}

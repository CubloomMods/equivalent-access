package com.equivalentaccess.features.codex.integration;

import com.equivalentaccess.core.constants.CodexConstants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.account.Account;
import com.equivalentaccess.features.account.Accounts;
import com.equivalentaccess.features.codex.domain.Room;
import com.equivalentaccess.features.trade.domain.TradeStack;
import com.equivalentaccess.features.trade.usecases.BuyParams;
import com.equivalentaccess.features.trade.usecases.BuyResult;
import com.equivalentaccess.features.trade.usecases.BuyUseCase;
import com.equivalentaccess.features.trade.usecases.SellParams;
import com.equivalentaccess.features.trade.usecases.SellResult;
import com.equivalentaccess.features.trade.usecases.SellUseCase;
import com.equivalentaccess.features.value.domain.PriceList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** The server side of the Codex: sells, buys and tells the client what it can buy. */
final class CodexTrading {
    private final Accounts accounts;
    private final PriceList prices;
    private final SellUseCase sell;
    private final BuyUseCase buy;

    CodexTrading(Accounts accounts, PriceList prices, SellUseCase sell, BuyUseCase buy) {
        this.accounts = accounts;
        this.prices = prices;
        this.sell = sell;
        this.buy = buy;
    }

    /** Sells {@code amount} of the stack at {@code source}, or asks first. */
    void sell(ServerPlayer player, CodexMenu menu, int source, int amount, boolean confirmed) {
        ItemStack stack = at(menu, source);
        int count = Math.min(amount, stack.getCount());
        if (stack.isEmpty() || count <= 0) return;
        TradeStack offered = ItemTradeStacks.of(stack.copyWithCount(count));
        Account account = accounts.of(player);
        boolean taught = account.knows(offered.itemId());
        SellResult result = sell.execute(new SellParams(offered, confirmed, account));
        if (result.failure().isEmpty()) {
            stack.shrink(count);
            PacketDistributor.sendToPlayer(player, new SoldPayload(result.quote().total()));
            if (source != CodexConstants.CURSOR) menu.getSlot(source).setChanged();
            if (!taught || !offered.contents().isEmpty()) sendCatalog(player);
        } else if (result.failure().get().reason() == Enums.FailureReason.NOT_CONFIRMED) {
            int question = menu.nextQuestion();
            menu.setPending(Optional.of(new PendingSale(question, source, count, stack.copy())));
            PacketDistributor.sendToPlayer(
                    player,
                    new ConfirmSalePayload(
                            menu.containerId,
                            question,
                            offered.itemId(),
                            count,
                            result.quote().total(),
                            lines(offered)));
        } else {
            refuse(player, result.failure().get().reason(), result.quote().untradable());
        }
        menu.broadcastChanges();
    }

    /** Sells what was asked about, if the player agreed and it is still the same stack. */
    void answer(ServerPlayer player, CodexMenu menu, int question, boolean agreed) {
        Optional<PendingSale> asked = menu.pending().filter(p -> p.question() == question);
        if (asked.isEmpty()) return; // an answer to a question that was replaced
        menu.setPending(Optional.empty());
        asked.filter(p -> agreed && ItemStack.matches(at(menu, p.source()), p.stack()))
                .ifPresent(p -> sell(player, menu, p.source(), p.count(), true));
    }

    /** Puts one bought item on the cursor, or a stack of them in the inventory. */
    void buy(ServerPlayer player, CodexMenu menu, String itemId, boolean wholeStack) {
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
                        : Room.onCursor(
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
        } else {
            carried.grow(result.count());
        }
        menu.broadcastChanges();
    }

    /** Flips a favourite or lock mark of an item that exists. */
    void toggle(ServerPlayer player, String itemId, boolean lock) {
        boolean exists =
                Optional.ofNullable(ResourceLocation.tryParse(itemId))
                        .flatMap(BuiltInRegistries.ITEM::getOptional)
                        .isPresent();
        if (!exists) return;
        Account account = accounts.of(player);
        if (lock) {
            account.toggleLock(itemId);
        } else {
            account.toggleFavourite(itemId);
        }
        sendMarks(player);
    }

    /** Tells the client the player's favourites and locks. */
    void sendMarks(ServerPlayer player) {
        Account account = accounts.of(player);
        PacketDistributor.sendToPlayer(
                player,
                new MarksPayload(List.copyOf(account.favourites()), List.copyOf(account.locked())));
    }

    /** Tells the client the values, so that hovering an item can show what it pays. */
    void sendValues(ServerPlayer player) {
        List<ValueLine> lines =
                prices.values().entrySet().stream()
                        .map(e -> new ValueLine(e.getKey(), e.getValue()))
                        .toList();
        PacketDistributor.sendToPlayer(
                player,
                new ValuesPayload(
                        lines, prices.settings().buyPercent(), prices.settings().sellPercent()));
    }

    /** Tells the client every learned item that has a price. */
    void sendCatalog(ServerPlayer player) {
        List<CatalogEntry> entries =
                accounts.of(player).learned().stream()
                        .filter(prices::hasValue)
                        .sorted()
                        .map(id ->
                                new CatalogEntry(
                                        id, prices.buyPrice(id), prices.sellPrice(id, 0, 0)))
                        .toList();
        PacketDistributor.sendToPlayer(player, new CatalogPayload(entries));
    }

    private static ItemStack at(CodexMenu menu, int source) {
        return source == CodexConstants.CURSOR ? menu.getCarried() : menu.getSlot(source).getItem();
    }

    private static int inventoryRoom(ServerPlayer player, ItemStack one) {
        int room = 0;
        for (ItemStack held : player.getInventory().items) {
            room +=
                    Room.onCursor(
                            held.isEmpty(),
                            ItemStack.isSameItemSameComponents(held, one),
                            held.getCount(),
                            one.getMaxStackSize());
        }
        return room;
    }

    private static List<ContentLine> lines(TradeStack offered) {
        Map<String, Integer> found = new LinkedHashMap<>();
        count(found, offered, offered.count());
        return found.entrySet().stream()
                .map(e -> new ContentLine(e.getKey(), e.getValue()))
                .toList();
    }

    private static void count(Map<String, Integer> found, TradeStack holder, int times) {
        for (TradeStack inside : holder.contents()) {
            found.merge(inside.itemId(), inside.count() * times, Integer::sum);
            count(found, inside, inside.count() * times);
        }
    }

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

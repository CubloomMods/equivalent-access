package com.equivalentaccess.features.codex.shop.integration;

import com.equivalentaccess.features.codex.shop.data.ItemStacks;
import com.equivalentaccess.features.codex.shop.domain.Shop;
import com.equivalentaccess.features.codex.shop.domain.ShopEntry;
import com.equivalentaccess.features.codex.shop.usecases.BuyShopEntryParams;
import com.equivalentaccess.features.codex.shop.usecases.BuyShopEntryResult;
import com.equivalentaccess.features.codex.shop.usecases.BuyShopEntryUseCase;
import com.equivalentaccess.features.codex.shop.usecases.DescribeShopParams;
import com.equivalentaccess.features.codex.shop.usecases.DescribeShopUseCase;
import com.equivalentaccess.features.codex.shop.usecases.ShopRow;
import com.equivalentaccess.features.codex.shop.usecases.ShopView;
import com.equivalentaccess.features.economy.account.game.services.AccountsService;
import com.equivalentaccess.features.economy.condition.game.gateways.PlayerFactGateway;
import com.equivalentaccess.features.economy.condition.game.services.PlayerStatsService;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server side of the shop tabs: sends what a player sees and reports purchases. */
final class ShopService {
    /** Puts together what a player sees of a shop. */
    private final DescribeShopUseCase describe;

    /** Decides a purchase. */
    private final BuyShopEntryUseCase buy;

    /** The players' statistics. */
    private final PlayerStatsService stats;

    /** The players' money. */
    private final AccountsService accounts;

    /** Parses the stacks entries name. */
    private final ItemStacks stacks;

    /** Describes and sells through the two use cases. */
    ShopService(
            DescribeShopUseCase describe,
            BuyShopEntryUseCase buy,
            PlayerStatsService stats,
            AccountsService accounts,
            ItemStacks stacks) {
        this.describe = describe;
        this.buy = buy;
        this.stats = stats;
        this.accounts = accounts;
        this.stacks = stacks;
    }

    /** Sends the player one shop; unknown shops are ignored. */
    void sendState(ServerPlayer player, String shopId) {
        PlayerGoods goods = new PlayerGoods(player, stacks);
        describe.execute(
                        new DescribeShopParams(
                                shopId,
                                shop -> facts(player, shop),
                                new PlayerPurchases(player),
                                goods))
                .ifPresent(view -> PacketDistributor.sendToPlayer(player, state(goods, view)));
    }

    /** Buys, tells the player the outcome and sends the new state. */
    void buy(ServerPlayer player, String shopId, String entryId) {
        PlayerGoods goods = new PlayerGoods(player, stacks);
        BuyShopEntryResult result =
                buy.execute(
                        new BuyShopEntryParams(
                                shopId,
                                entryId,
                                shop -> facts(player, shop),
                                shop -> facts(player, shop),
                                accounts.of(player),
                                new PlayerPurchases(player),
                                goods,
                                new ServerCommands(player)));
        if (result.entry().isEmpty()) return;
        player.displayClientMessage(message(goods, result, result.entry().get()), true);
        sendState(player, shopId);
    }

    /** What the shop's conditions may read of a player. */
    private PlayerFactGateway facts(ServerPlayer player, Shop shop) {
        return new PlayerFactGateway(player, shop.facts(), stats);
    }

    /** What the player is told of a purchase. */
    private static Component message(
            PlayerGoods goods, BuyShopEntryResult result, ShopEntry entry) {
        if (result.failure().isEmpty()) {
            if (entry.runsCommands()) {
                return Component.translatable(
                        "message.equivalent_access.shop_learned",
                        Component.literal(entry.name().orElse("")));
            }
            Component bought =
                    goods.stack(entry)
                            .map(ItemStack::getHoverName)
                            .orElse(Component.literal(entry.name().orElse("")));
            return Component.translatable("message.equivalent_access.shop_bought", bought);
        }
        String key =
                switch (result.failure().get().reason()) {
                    case LOCKED -> "shop_locked";
                    case LIMIT_REACHED -> "shop_limit";
                    case CANNOT_AFFORD -> "shop_cannot_afford";
                    case VERIFY_FAILED -> "shop_verify_failed";
                    case COMMAND_FAILED -> "shop_command_failed";
                    case REFUND_FAILED -> "shop_refund_failed";
                    default -> "shop_broken";
                };
        return Component.translatable("message.equivalent_access." + key);
    }

    /** A shop as it is sent to one player. */
    private static ShopStatePayload state(PlayerGoods goods, ShopView view) {
        Shop shop = view.shop();
        List<ShopCategoryPayload> categories =
                shop.categories().stream()
                        .map(c -> new ShopCategoryPayload(c.id(), c.name(), c.icon()))
                        .toList();
        List<ShopEntryPayload> rows = new ArrayList<>();
        for (ShopRow row : view.rows()) {
            ShopEntry e = row.entry();
            goods.stack(e)
                    .ifPresent(stack ->
                            rows.add(
                                    new ShopEntryPayload(
                                            e.id(),
                                            e.category(),
                                            stack,
                                            e.name(),
                                            e.note(),
                                            row.price(),
                                            row.lock(),
                                            row.lockBrief(),
                                            row.bought(),
                                            e.limit(),
                                            row.owned(),
                                            e.runsCommands(),
                                            e.details())));
        }
        return new ShopStatePayload(shop.id(), shop.title(), categories, rows);
    }
}

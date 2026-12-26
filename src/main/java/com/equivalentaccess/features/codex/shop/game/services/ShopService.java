package com.equivalentaccess.features.codex.shop.game.services;

import com.equivalentaccess.features.codex.shop.data.parsers.ItemStackParser;
import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntity;
import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntryEntity;
import com.equivalentaccess.features.codex.shop.domain.usecases.BuyShopEntryParams;
import com.equivalentaccess.features.codex.shop.domain.usecases.BuyShopEntryResult;
import com.equivalentaccess.features.codex.shop.domain.usecases.BuyShopEntryUseCase;
import com.equivalentaccess.features.codex.shop.domain.usecases.DescribeShopParams;
import com.equivalentaccess.features.codex.shop.domain.usecases.DescribeShopUseCase;
import com.equivalentaccess.features.codex.shop.domain.usecases.ShopRowResult;
import com.equivalentaccess.features.codex.shop.domain.usecases.ShopViewResult;
import com.equivalentaccess.features.codex.shop.game.gateways.PlayerGoodsGateway;
import com.equivalentaccess.features.codex.shop.game.gateways.ServerCommandGateway;
import com.equivalentaccess.features.codex.shop.game.payloads.ShopCategoryPayload;
import com.equivalentaccess.features.codex.shop.game.payloads.ShopEntryPayload;
import com.equivalentaccess.features.codex.shop.game.payloads.ShopStatePayload;
import com.equivalentaccess.features.codex.shop.game.repositories.PlayerPurchaseRecordsRepository;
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
public final class ShopService {
    /** Puts together what a player sees of a shop. */
    private final DescribeShopUseCase describe;

    /** Decides a purchase. */
    private final BuyShopEntryUseCase buy;

    /** The players' statistics. */
    private final PlayerStatsService stats;

    /** The players' money. */
    private final AccountsService accounts;

    /** Parses the stacks entries name. */
    private final ItemStackParser stacks;

    /** Describes and sells through the two use cases. */
    public ShopService(
            DescribeShopUseCase describe,
            BuyShopEntryUseCase buy,
            PlayerStatsService stats,
            AccountsService accounts,
            ItemStackParser stacks) {
        this.describe = describe;
        this.buy = buy;
        this.stats = stats;
        this.accounts = accounts;
        this.stacks = stacks;
    }

    /** Sends the player one shop; unknown shops are ignored. */
    public void sendState(ServerPlayer player, String shopId) {
        PlayerGoodsGateway goods = new PlayerGoodsGateway(player, stacks);
        describe.execute(
                        new DescribeShopParams(
                                shopId,
                                shop -> facts(player, shop),
                                new PlayerPurchaseRecordsRepository(player),
                                goods))
                .ifPresent(view -> PacketDistributor.sendToPlayer(player, state(goods, view)));
    }

    /** Buys, tells the player the outcome and sends the new state. */
    public void buy(ServerPlayer player, String shopId, String entryId) {
        PlayerGoodsGateway goods = new PlayerGoodsGateway(player, stacks);
        BuyShopEntryResult result =
                buy.execute(
                        new BuyShopEntryParams(
                                shopId,
                                entryId,
                                shop -> facts(player, shop),
                                shop -> facts(player, shop),
                                accounts.of(player),
                                new PlayerPurchaseRecordsRepository(player),
                                goods,
                                new ServerCommandGateway(player)));
        if (result.entry().isEmpty()) return;
        player.displayClientMessage(message(goods, result, result.entry().get()), true);
        sendState(player, shopId);
    }

    /** What the shop's conditions may read of a player. */
    private PlayerFactGateway facts(ServerPlayer player, ShopEntity shop) {
        return new PlayerFactGateway(player, shop.facts(), stats);
    }

    /** What the player is told of a purchase. */
    private static Component message(
            PlayerGoodsGateway goods, BuyShopEntryResult result, ShopEntryEntity entry) {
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
    private static ShopStatePayload state(PlayerGoodsGateway goods, ShopViewResult view) {
        ShopEntity shop = view.shop();
        List<ShopCategoryPayload> categories =
                shop.categories().stream()
                        .map(c -> new ShopCategoryPayload(c.id(), c.name(), c.icon()))
                        .toList();
        List<ShopEntryPayload> rows = new ArrayList<>();
        for (ShopRowResult row : view.rows()) {
            ShopEntryEntity e = row.entry();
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

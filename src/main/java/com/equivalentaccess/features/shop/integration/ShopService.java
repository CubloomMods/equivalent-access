package com.equivalentaccess.features.shop.integration;

import com.equivalentaccess.features.condition.integration.PlayerFacts;
import com.equivalentaccess.features.condition.integration.PlayerStats;
import com.equivalentaccess.features.shop.data.ItemStacks;
import com.equivalentaccess.features.shop.domain.Shop;
import com.equivalentaccess.features.shop.domain.ShopEntry;
import com.equivalentaccess.features.shop.usecases.BuyShopEntryParams;
import com.equivalentaccess.features.shop.usecases.BuyShopEntryResult;
import com.equivalentaccess.features.shop.usecases.BuyShopEntryUseCase;
import com.equivalentaccess.features.shop.usecases.DescribeShopParams;
import com.equivalentaccess.features.shop.usecases.DescribeShopUseCase;
import com.equivalentaccess.features.shop.usecases.ShopRow;
import com.equivalentaccess.features.shop.usecases.ShopView;
import com.equivalentaccess.shared.platform.ProjectE;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server side of the shop tabs: sends what a player sees and reports purchases. */
final class ShopService {
    private final DescribeShopUseCase describe;
    private final BuyShopEntryUseCase buy;
    private final PlayerStats stats;
    private final ProjectE projectE;

    /** Describes and sells through the two use cases. */
    ShopService(
            DescribeShopUseCase describe,
            BuyShopEntryUseCase buy,
            PlayerStats stats,
            ProjectE projectE) {
        this.describe = describe;
        this.buy = buy;
        this.stats = stats;
        this.projectE = projectE;
    }

    /** Sends the player one shop; unknown shops are ignored. */
    void sendState(ServerPlayer player, String shopId) {
        describe.execute(
                        new DescribeShopParams(
                                shopId,
                                shop -> facts(player, shop),
                                new PlayerPurchases(player),
                                new PlayerGoods(player)))
                .ifPresent(view -> PacketDistributor.sendToPlayer(player, state(player, view)));
    }

    /** Buys, tells the player the outcome and sends the new state. */
    void buy(ServerPlayer player, String shopId, String entryId) {
        BuyShopEntryResult result =
                buy.execute(
                        new BuyShopEntryParams(
                                shopId,
                                entryId,
                                shop -> facts(player, shop),
                                shop -> facts(player, shop),
                                projectE.wallet(player),
                                new PlayerPurchases(player),
                                new PlayerGoods(player),
                                new ServerCommands(player)));
        if (result.entry().isEmpty()) return;
        player.displayClientMessage(message(player, result, result.entry().get()), true);
        sendState(player, shopId);
    }

    private PlayerFacts facts(ServerPlayer player, Shop shop) {
        return new PlayerFacts(player, shop.facts(), stats);
    }

    private static Component message(
            ServerPlayer player, BuyShopEntryResult result, ShopEntry entry) {
        if (result.failure().isEmpty()) {
            if (entry.runsCommands()) {
                return Component.translatable(
                        "message.equivalent_access.shop_learned",
                        Component.literal(entry.name().orElse("")));
            }
            Component bought =
                    ItemStacks.resolve(player.registryAccess(), entry.stackJson())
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
                    default -> "shop_broken";
                };
        return Component.translatable("message.equivalent_access." + key);
    }

    private static ShopStatePayload state(ServerPlayer player, ShopView view) {
        Shop shop = view.shop();
        List<ShopCategoryPayload> categories =
                shop.categories().stream()
                        .map(c -> new ShopCategoryPayload(c.id(), c.name(), c.icon()))
                        .toList();
        List<ShopEntryPayload> rows = new ArrayList<>();
        for (ShopRow row : view.rows()) {
            ShopEntry e = row.entry();
            ItemStacks.resolve(player.registryAccess(), e.stackJson())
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

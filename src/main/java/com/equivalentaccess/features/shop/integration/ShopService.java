package com.equivalentaccess.features.shop.integration;

import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.condition.domain.Requirements;
import com.equivalentaccess.features.condition.integration.PlayerFacts;
import com.equivalentaccess.features.shop.domain.Placeholders;
import com.equivalentaccess.features.shop.domain.PurchaseFlow;
import com.equivalentaccess.features.shop.domain.Shop;
import com.equivalentaccess.features.shop.domain.ShopCategory;
import com.equivalentaccess.features.shop.domain.ShopEntry;
import com.equivalentaccess.shared.platform.ProjectEBridge;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server side of every shop: builds what a player sees, and performs purchases. */
final class ShopService {
    private ShopService() {}

    /**
     * Builds a real stack from the JSON in a shop file ({"id":..., "count":...,
     * "components":{...}}).
     */
    static Optional<ItemStack> resolve(HolderLookup.Provider registries, String stackJson) {
        return ItemStack.CODEC
                .parse(
                        RegistryOps.create(JsonOps.INSTANCE, registries),
                        JsonParser.parseString(stackJson))
                .result();
    }

    /**
     * Why an entry cannot be bought right now, or an empty string when nothing stands in the way.
     */
    static String lockText(PlayerFacts facts, ShopEntry e) {
        return Requirements.firstUnmet(e.requires(), facts);
    }

    /**
     * Already bought up to its limit, or something the entry offers is already in the player's
     * data.
     */
    static boolean isOwned(PlayerFacts facts, ShopEntry e, int bought) {
        return (e.limit() > 0 && bought >= e.limit()) || Requirements.isOwned(e.requires(), facts);
    }

    private static String key(String shopId, String entryId) {
        return shopId + "/" + entryId;
    }

    static int bought(ServerPlayer player, String shopId, String entryId) {
        return player.getData(ShopSlice.PURCHASES.get()).getOrDefault(key(shopId, entryId), 0);
    }

    static void sendState(ServerPlayer player, String shopId) {
        Shop shop = ShopCatalog.find(shopId).orElse(null);
        if (shop == null) return;
        List<ShopPayloads.Category> cats = new ArrayList<>();
        for (ShopCategory c : shop.categories())
            cats.add(new ShopPayloads.Category(c.id(), c.name(), c.icon()));
        List<ShopPayloads.Entry> rows = new ArrayList<>();
        PlayerFacts facts = new PlayerFacts(player, shop.facts());
        for (ShopEntry e : shop.entries()) {
            Optional<ItemStack> stack = resolve(player.registryAccess(), e.stackJson());
            if (stack.isEmpty())
                continue; // a broken entry is skipped here and reported by /equivalentaccess shop
            // check
            rows.add(
                    new ShopPayloads.Entry(
                            e.id(),
                            e.category(),
                            stack.get(),
                            e.name(),
                            e.note(),
                            e.price().of(facts),
                            lockText(facts, e),
                            Requirements.firstUnmetBrief(e.requires(), facts),
                            bought(player, shopId, e.id()),
                            e.limit(),
                            isOwned(facts, e, bought(player, shopId, e.id())),
                            e.runsCommands(),
                            e.details()));
        }
        PacketDistributor.sendToPlayer(
                player, new ShopPayloads.State(shop.id(), shop.title(), cats, rows));
    }

    static void buy(ServerPlayer player, String shopId, String entryId) {
        Shop shop = ShopCatalog.find(shopId).orElse(null);
        ShopEntry entry =
                shop == null
                        ? null
                        : shop.entries().stream()
                                .filter(x -> x.id().equals(entryId))
                                .findFirst()
                                .orElse(null);
        if (entry == null) return;
        Optional<ItemStack> stack = resolve(player.registryAccess(), entry.stackJson());
        if (stack.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("message.equivalent_access.shop_broken"), true);
            sendState(player, shopId);
            return;
        }
        PlayerFacts facts = new PlayerFacts(player, shop.facts());
        PurchaseFlow.Result result =
                PurchaseFlow.buy(
                        entry.price().of(facts),
                        entry.limit(),
                        bought(player, shopId, entryId),
                        lockText(facts, entry),
                        entry.commands(),
                        new PurchaseFlow.Wallet() {
                            @Override
                            public boolean tryCharge(long emc) {
                                return ProjectEBridge.tryRemoveEmc(player, emc);
                            }

                            @Override
                            public void refund(long emc) {
                                ProjectEBridge.addEmc(player, emc);
                            }
                        },
                        new ServerCommands(player),
                        () ->
                                Requirements.firstUnmet(
                                                entry.verify(),
                                                new PlayerFacts(player, shop.facts()))
                                        .isEmpty(),
                        () -> {
                            ItemStack give = stack.get().copy();
                            if (!player.getInventory().add(give)) player.drop(give, false);
                        });
        switch (result) {
            case BOUGHT -> {
                if (entry.limit() > 0) {
                    Map<String, Integer> map =
                            new HashMap<>(player.getData(ShopSlice.PURCHASES.get()));
                    map.merge(key(shopId, entryId), 1, Integer::sum);
                    player.setData(ShopSlice.PURCHASES.get(), map);
                }
                player.displayClientMessage(
                        Component.translatable(
                                entry.runsCommands()
                                        ? "message.equivalent_access.shop_learned"
                                        : "message.equivalent_access.shop_bought",
                                entry.runsCommands()
                                        ? Component.literal(entry.name())
                                        : stack.get().getHoverName()),
                        true);
            }
            case LOCKED ->
                    player.displayClientMessage(
                            Component.translatable("message.equivalent_access.shop_locked"), true);
            case LIMIT_REACHED ->
                    player.displayClientMessage(
                            Component.translatable("message.equivalent_access.shop_limit"), true);
            case CANNOT_AFFORD ->
                    player.displayClientMessage(
                            Component.translatable("message.equivalent_access.shop_cannot_afford"),
                            true);
            case VERIFY_FAILED -> {
                ModConstants.LOG.warn(
                        "Shop '{}' entry '{}': the commands ran but the player's data does not show the result, the purchase was refunded",
                        shopId,
                        entryId);
                player.displayClientMessage(
                        Component.translatable("message.equivalent_access.shop_verify_failed"),
                        true);
            }
            case COMMAND_FAILED -> {
                ModConstants.LOG.warn(
                        "Shop '{}' entry '{}': a command failed, the purchase was refunded",
                        shopId,
                        entryId);
                player.displayClientMessage(
                        Component.translatable("message.equivalent_access.shop_command_failed"),
                        true);
            }
        }
        sendState(player, shopId);
    }

    /**
     * Resolves every entry of a shop; returns the ids that fail. Used by /equivalentaccess shop
     * check.
     */
    static List<String> check(net.minecraft.commands.CommandSourceStack source, Shop shop) {
        HolderLookup.Provider registries = source.registryAccess();
        List<String> bad = new ArrayList<>();
        for (ShopEntry e : shop.entries()) {
            if (resolve(registries, e.stackJson()).isEmpty()) bad.add(e.id());
        }
        for (ShopEntry e : shop.entries()) {
            for (String command : e.commands()) {
                var parsed =
                        source.getServer()
                                .getCommands()
                                .getDispatcher()
                                .parse(Placeholders.fill(command, "Dev"), source.withPermission(4));
                if (parsed.getReader().canRead() || !parsed.getExceptions().isEmpty()) {
                    ModConstants.LOG.warn(
                            "Shop '{}' entry '{}': command does not parse: {}",
                            shop.id(),
                            e.id(),
                            command);
                    bad.add("cmd:" + e.id());
                }
            }
        }
        bad.addAll(PlayerFacts.invalidPaths(shop.facts()).stream().map(f -> "fact:" + f).toList());
        if (!bad.isEmpty())
            ModConstants.LOG.warn("Shop '{}': {} entr(ies) do not resolve", shop.id(), bad.size());
        return bad;
    }
}

package com.equivalentaccess.shop;

import com.equivalentaccess.core.EquivalentAccess;
import com.equivalentaccess.core.PlayerStats;
import com.equivalentaccess.projecte.ProjectEBridge;
import com.equivalentaccess.shop.requirement.Requirements;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Server side of every shop: builds what a player sees, and performs purchases. */
final class ShopService {
    private ShopService() {}

    /** Builds a real stack from the JSON in a shop file ({"id":..., "count":..., "components":{...}}). */
    static Optional<ItemStack> resolve(HolderLookup.Provider registries, JsonObject stackJson) {
        return ItemStack.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registries), stackJson).result();
    }

    /** Why an entry cannot be bought right now, or an empty string when nothing stands in the way. */
    static String lockText(PlayerFacts facts, Shop.Entry e) {
        return Requirements.firstUnmet(e.requires(), facts);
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
        for (Shop.Category c : shop.categories()) cats.add(new ShopPayloads.Category(c.id(), c.name(), c.icon()));
        List<ShopPayloads.Entry> rows = new ArrayList<>();
        PlayerFacts facts = new PlayerFacts(player, shop.facts());
        for (Shop.Entry e : shop.entries()) {
            Optional<ItemStack> stack = resolve(player.registryAccess(), e.stack());
            if (stack.isEmpty()) continue;   // a broken entry is skipped here and reported by /equivalentaccess shop check
            rows.add(new ShopPayloads.Entry(e.id(), e.category(), stack.get(), e.name(), e.note(), e.price(),
                    lockText(facts, e), bought(player, shopId, e.id()), e.limit()));
        }
        PacketDistributor.sendToPlayer(player, new ShopPayloads.State(shop.id(), shop.title(), cats, rows));
    }

    static void buy(ServerPlayer player, String shopId, String entryId) {
        Shop shop = ShopCatalog.find(shopId).orElse(null);
        Shop.Entry entry = shop == null ? null : shop.entries().stream().filter(x -> x.id().equals(entryId)).findFirst().orElse(null);
        if (entry == null) return;
        Optional<ItemStack> stack = resolve(player.registryAccess(), entry.stack());
        String reason = null;
        if (stack.isEmpty()) reason = "message.equivalent_access.shop_broken";
        else if (!lockText(new PlayerFacts(player, shop.facts()), entry).isEmpty()) reason = "message.equivalent_access.shop_locked";
        else if (entry.limit() > 0 && bought(player, shopId, entryId) >= entry.limit()) reason = "message.equivalent_access.shop_limit";
        else if (!ProjectEBridge.tryRemoveEmc(player, entry.price())) reason = "message.equivalent_access.shop_cannot_afford";
        if (reason != null) {
            player.displayClientMessage(Component.translatable(reason), true);
        } else {
            ItemStack give = stack.get().copy();
            if (!player.getInventory().add(give)) player.drop(give, false);
            if (entry.limit() > 0) {
                Map<String, Integer> map = new HashMap<>(player.getData(ShopSlice.PURCHASES.get()));
                map.merge(key(shopId, entryId), 1, Integer::sum);
                player.setData(ShopSlice.PURCHASES.get(), map);
            }
            player.displayClientMessage(Component.translatable("message.equivalent_access.shop_bought", stack.get().getHoverName()), true);
        }
        sendState(player, shopId);
    }

    /** Resolves every entry of a shop; returns the ids that fail. Used by /equivalentaccess shop check. */
    static List<String> check(HolderLookup.Provider registries, Shop shop) {
        List<String> bad = new ArrayList<>();
        for (Shop.Entry e : shop.entries()) {
            if (resolve(registries, e.stack()).isEmpty()) bad.add(e.id());
        }
        bad.addAll(PlayerFacts.invalidPaths(shop.facts()).stream().map(f -> "fact:" + f).toList());
        if (!bad.isEmpty()) EquivalentAccess.LOG.warn("Shop '{}': {} entr(ies) do not resolve", shop.id(), bad.size());
        return bad;
    }
}

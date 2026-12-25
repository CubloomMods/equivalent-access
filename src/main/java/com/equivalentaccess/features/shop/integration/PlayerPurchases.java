package com.equivalentaccess.features.shop.integration;

import com.equivalentaccess.features.shop.domain.PurchaseRecords;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;

/** The purchase counts in a player's saved data, keyed "shop/entry". */
final class PlayerPurchases implements PurchaseRecords {
    private final ServerPlayer player;

    PlayerPurchases(ServerPlayer player) {
        this.player = player;
    }

    @Override
    public int bought(String shopId, String entryId) {
        return player.getData(ShopSlice.PURCHASES.get()).getOrDefault(shopId + "/" + entryId, 0);
    }

    @Override
    public void record(String shopId, String entryId) {
        Map<String, Integer> counts = new HashMap<>(player.getData(ShopSlice.PURCHASES.get()));
        counts.merge(shopId + "/" + entryId, 1, Integer::sum);
        player.setData(ShopSlice.PURCHASES.get(), counts);
    }
}

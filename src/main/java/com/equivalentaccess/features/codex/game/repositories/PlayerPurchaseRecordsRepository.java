package com.equivalentaccess.features.codex.game.repositories;

import com.equivalentaccess.features.codex.domain.repositories.PurchaseRecordsRepository;
import com.equivalentaccess.features.codex.game.registries.ShopDataRegistry;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;

/** The purchase counts in a player's saved data, keyed "shop/entry". */
public final class PlayerPurchaseRecordsRepository implements PurchaseRecordsRepository {
    /** Whose purchases these are. */
    private final ServerPlayer player;

    /** The counts of this player. */
    public PlayerPurchaseRecordsRepository(ServerPlayer player) {
        this.player = player;
    }

    /** 0 when the entry was never bought. */
    @Override
    public int bought(String shopId, String entryId) {
        return player.getData(ShopDataRegistry.PURCHASES.get())
                .getOrDefault(shopId + "/" + entryId, 0);
    }

    /** Stores a new map so the attachment is replaced. */
    @Override
    public void record(String shopId, String entryId) {
        Map<String, Integer> counts =
                new HashMap<>(player.getData(ShopDataRegistry.PURCHASES.get()));
        counts.merge(shopId + "/" + entryId, 1, Integer::sum);
        player.setData(ShopDataRegistry.PURCHASES.get(), counts);
    }
}

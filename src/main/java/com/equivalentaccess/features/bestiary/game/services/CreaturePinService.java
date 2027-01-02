package com.equivalentaccess.features.bestiary.game.services;

import com.equivalentaccess.features.bestiary.game.payloads.FavouritePayload;
import com.equivalentaccess.features.bestiary.game.repositories.PlayerKillBookRepository;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Pins creatures to the top of a player's Bestiary. */
public final class CreaturePinService {
    /** Only a creature the player has met can be pinned, so the list cannot be flooded. */
    public void toggle(ServerPlayer player, String entityId) {
        PlayerKillBookRepository book = new PlayerKillBookRepository(player);
        if (!CreatureCatalogService.has(entityId) || !book.of(entityId).revealed()) return;
        book.toggleFavourite(entityId);
        PacketDistributor.sendToPlayer(
                player, new FavouritePayload(entityId, book.favourite(entityId)));
    }
}

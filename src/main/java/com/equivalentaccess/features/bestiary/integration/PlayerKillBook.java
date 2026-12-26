package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.features.bestiary.domain.KillBook;
import com.equivalentaccess.features.bestiary.domain.Progress;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.attachment.AttachmentType;

/** The kills in a player's saved data. */
final class PlayerKillBook implements KillBook {
    private final ServerPlayer player;

    PlayerKillBook(ServerPlayer player) {
        this.player = player;
    }

    @Override
    public Progress of(String entityId) {
        return new Progress(
                player.getData(BestiaryData.KILLS.get()).getOrDefault(entityId, 0),
                player.getData(BestiaryData.SIGIL_KILLS.get()).getOrDefault(entityId, 0));
    }

    @Override
    public void record(String entityId, boolean summoned) {
        AttachmentType<Map<String, Integer>> type =
                summoned ? BestiaryData.SIGIL_KILLS.get() : BestiaryData.KILLS.get();
        Map<String, Integer> counts = new HashMap<>(player.getData(type));
        counts.merge(entityId, 1, Integer::sum);
        player.setData(type, counts);
    }
}

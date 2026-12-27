package com.equivalentaccess.features.surveyor.game.repositories;

import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.domain.repositories.OwnedCompassRepository;
import com.equivalentaccess.features.surveyor.game.registries.CompassDataRegistry;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;

/** The compasses of one player, kept in their saved data. */
public final class PlayerOwnedCompassRepository implements OwnedCompassRepository {
    /** Whose compasses these are. */
    private final ServerPlayer player;

    /** The compasses of this player. */
    public PlayerOwnedCompassRepository(ServerPlayer player) {
        this.player = player;
    }

    /** Whether it is in the saved set. */
    @Override
    public boolean owns(String place) {
        return player.getData(CompassDataRegistry.OWNED.get()).containsKey(place);
    }

    /** Stores a new map so the attachment is replaced. */
    @Override
    public void add(String place) {
        Map<String, Integer> owned = new HashMap<>(player.getData(CompassDataRegistry.OWNED.get()));
        owned.put(place, 1);
        player.setData(CompassDataRegistry.OWNED.get(), owned);
    }

    /** The saved spot. */
    @Override
    public Optional<FoundSpotEntity> lastFound(String place) {
        return Optional.ofNullable(player.getData(CompassDataRegistry.FOUND.get()).get(place));
    }

    /** Stores a new map so the attachment is replaced. */
    @Override
    public void remember(String place, FoundSpotEntity spot) {
        Map<String, FoundSpotEntity> found =
                new HashMap<>(player.getData(CompassDataRegistry.FOUND.get()));
        found.put(place, spot);
        player.setData(CompassDataRegistry.FOUND.get(), found);
    }
}

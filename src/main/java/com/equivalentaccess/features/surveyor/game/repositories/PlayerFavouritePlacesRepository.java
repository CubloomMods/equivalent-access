package com.equivalentaccess.features.surveyor.game.repositories;

import com.equivalentaccess.features.surveyor.domain.repositories.FavouritePlacesRepository;
import com.equivalentaccess.features.surveyor.game.registries.CompassDataRegistry;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;

/** One player's favourite places, kept in their saved data. */
public final class PlayerFavouritePlacesRepository implements FavouritePlacesRepository {
    /** Whose favourites these are. */
    private final ServerPlayer player;

    /** The favourites of this player. */
    public PlayerFavouritePlacesRepository(ServerPlayer player) {
        this.player = player;
    }

    /** Whether it is in the saved set. */
    @Override
    public boolean isFavourite(String place) {
        return player.getData(CompassDataRegistry.FAVOURITES.get()).containsKey(place);
    }

    /** Stores a new map so the attachment is replaced. */
    @Override
    public void toggle(String place) {
        Map<String, Integer> marked =
                new HashMap<>(player.getData(CompassDataRegistry.FAVOURITES.get()));
        if (marked.remove(place) == null) marked.put(place, 1);
        player.setData(CompassDataRegistry.FAVOURITES.get(), marked);
    }
}

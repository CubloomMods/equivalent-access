package com.equivalentaccess.features.economy.value.domain.gateways;

import com.equivalentaccess.features.economy.value.domain.entities.RecipeEntity;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** What the running game knows about items that their values depend on. */
public interface GameItemsGateway {
    /** The ids of the items in a tag; empty for a tag the game does not have. */
    Set<String> tagged(String tagId);

    /** Every recipe of the game whose result's value can follow from its ingredients. */
    List<RecipeEntity> recipes();

    /** What using the item in a recipe hands back, such as the bucket of a filled one. */
    Optional<String> leftBehind(String itemId);

    /** A number that changes when the game has loaded its tags or recipes again. */
    long generation();
}

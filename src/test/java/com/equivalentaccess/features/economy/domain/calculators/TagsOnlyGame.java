package com.equivalentaccess.features.economy.domain.calculators;

import com.equivalentaccess.features.economy.domain.entities.RecipeEntity;
import com.equivalentaccess.features.economy.domain.gateways.GameItemsGateway;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** A game that has these tags and nothing else. */
final class TagsOnlyGame implements GameItemsGateway {
    /** The items of each tag. */
    private final Map<String, List<String>> tags;

    /** A game with these tags. */
    TagsOnlyGame(Map<String, List<String>> tags) {
        this.tags = tags;
    }

    /** The items of the tag. */
    @Override
    public Set<String> tagged(String tagId) {
        return Set.copyOf(tags.getOrDefault(tagId, List.of()));
    }

    /** No recipes. */
    @Override
    public List<RecipeEntity> recipes() {
        return List.of();
    }

    /** Nothing is handed back. */
    @Override
    public Optional<String> leftBehind(String itemId) {
        return Optional.empty();
    }

    /** The game never reloads. */
    @Override
    public long generation() {
        return 0;
    }
}

package com.equivalentaccess.features.codex.shop.domain.entities;

import com.equivalentaccess.features.economy.condition.domain.entities.RequirementEntity;
import java.util.List;
import java.util.Optional;

/**
 * One thing a shop sells.
 *
 * @param stackJson the item stack as the pack wrote it, decoded with the game's registries
 * @param limit purchases allowed per player, or 0 for no limit
 * @param commands run instead of handing over the stack, which is then only the icon
 * @param details extra tooltip lines
 * @param verify conditions that must hold after the commands ran
 */
public record ShopEntryEntity(
        String id,
        Optional<String> category,
        Optional<String> name,
        Optional<String> note,
        PriceEntity price,
        String stackJson,
        List<RequirementEntity> requires,
        int limit,
        List<String> commands,
        List<String> details,
        List<RequirementEntity> verify) {
    /** Keeps its own copies of the lists. */
    public ShopEntryEntity {
        requires = List.copyOf(requires);
        commands = List.copyOf(commands);
        details = List.copyOf(details);
        verify = List.copyOf(verify);
    }

    /** True when buying teaches or triggers something instead of giving an item. */
    public boolean runsCommands() {
        return !commands.isEmpty();
    }
}

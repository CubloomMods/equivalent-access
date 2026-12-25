package com.equivalentaccess.features.shop.domain;

import com.equivalentaccess.features.condition.domain.Requirement;
import java.util.List;

/**
 * One thing a shop sells.
 *
 * @param stackJson the item stack as the pack wrote it, decoded with the game's registries
 * @param limit purchases allowed per player, or 0 for no limit
 * @param commands run instead of handing over the stack, which is then only the icon
 * @param details extra tooltip lines
 * @param verify conditions that must hold after the commands ran
 */
public record ShopEntry(
        String id,
        String category,
        String name,
        String note,
        Price price,
        String stackJson,
        List<Requirement> requires,
        int limit,
        List<String> commands,
        List<String> details,
        List<Requirement> verify) {
    /** Keeps its own copies of the lists. */
    public ShopEntry {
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

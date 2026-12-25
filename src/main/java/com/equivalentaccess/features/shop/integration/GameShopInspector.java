package com.equivalentaccess.features.shop.integration;

import com.equivalentaccess.features.condition.integration.PlayerFacts;
import com.equivalentaccess.features.shop.domain.Placeholders;
import com.equivalentaccess.features.shop.domain.ShopInspector;
import java.util.List;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;

/** Checks shop content with the game's registries and command tree. */
final class GameShopInspector implements ShopInspector {
    private final CommandSourceStack source;

    GameShopInspector(CommandSourceStack source) {
        this.source = source;
    }

    @Override
    public boolean stackResolves(String stackJson) {
        return ItemStacks.resolve(source.registryAccess(), stackJson).isPresent();
    }

    @Override
    public boolean commandParses(String command) {
        var parsed =
                source.getServer()
                        .getCommands()
                        .getDispatcher()
                        .parse(Placeholders.fill(command, "Dev"), source.withPermission(4));
        return !parsed.getReader().canRead() && parsed.getExceptions().isEmpty();
    }

    @Override
    public List<String> invalidFacts(Map<String, String> facts) {
        return PlayerFacts.invalidPaths(facts);
    }
}

package com.equivalentaccess.features.codex.shop.game.gateways;

import com.equivalentaccess.features.codex.shop.data.parsers.ItemStackParser;
import com.equivalentaccess.features.codex.shop.domain.gateways.ShopInspectorGateway;
import com.equivalentaccess.features.economy.condition.game.gateways.PlayerFactGateway;
import com.equivalentaccess.shared.text.formatters.PlaceholderFormatter;
import java.util.List;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;

/** Checks shop content with the game's registries and command tree. */
public final class GameShopInspectorGateway implements ShopInspectorGateway {
    /** Whose command parser and registries are used. */
    private final CommandSourceStack source;

    /** Parses the stacks entries name. */
    private final ItemStackParser stacks;

    /** Checks as the command source sees the game. */
    public GameShopInspectorGateway(CommandSourceStack source, ItemStackParser stacks) {
        this.source = source;
        this.stacks = stacks;
    }

    /** True when the item codec accepts the stack. */
    @Override
    public boolean stackResolves(String stackJson) {
        return stacks.resolve(source.registryAccess(), stackJson).isPresent();
    }

    /** Parses with a stand-in player name, without running. */
    @Override
    public boolean commandParses(String command) {
        var parsed =
                source.getServer()
                        .getCommands()
                        .getDispatcher()
                        .parse(PlaceholderFormatter.fill(command, "Dev"), source.withPermission(4));
        return !parsed.getReader().canRead() && parsed.getExceptions().isEmpty();
    }

    /** Facts whose data path does not parse. */
    @Override
    public List<String> invalidFacts(Map<String, String> facts) {
        return PlayerFactGateway.invalidPaths(facts);
    }
}

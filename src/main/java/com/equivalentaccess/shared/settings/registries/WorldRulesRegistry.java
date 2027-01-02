package com.equivalentaccess.shared.settings.registries;

import com.equivalentaccess.shared.settings.entities.PercentRuleEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** The game rules that hold a world's settings. */
public final class WorldRulesRegistry {
    /** The on and off rules by name. */
    private final Map<String, GameRules.Key<GameRules.BooleanValue>> switches = new HashMap<>();

    /** The number rules by name. */
    private final Map<String, GameRules.Key<GameRules.IntegerValue>> numbers = new HashMap<>();

    /**
     * Adds a rule for every name, in the mod's section of the Game Rules screen; call once, on the
     * game's thread.
     */
    public void register(Map<String, Boolean> onOff, Map<String, PercentRuleEntity> percentages) {
        onOff.forEach((name, start) ->
                switches.put(
                        name,
                        GameRules.register(
                                name,
                                GameRuleCategoryRegistry.category(),
                                GameRules.BooleanValue.create(start))));
        percentages.forEach((name, rule) ->
                numbers.put(
                        name,
                        GameRules.register(
                                name,
                                GameRuleCategoryRegistry.category(),
                                GameRules.IntegerValue.create(
                                        rule.start(), 0, rule.most(), (server, value) -> {}))));
    }

    /** The running world's switch; empty while no world runs. */
    public Optional<Boolean> onOff(String name) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return Optional.ofNullable(switches.get(name))
                .filter(key -> server != null)
                .map(key -> server.getGameRules().getBoolean(key));
    }

    /** The running world's number, as its file has it; empty while no world runs. */
    public Optional<Integer> percent(String name) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return Optional.ofNullable(numbers.get(name))
                .filter(key -> server != null)
                .map(key -> server.getGameRules().getInt(key));
    }
}

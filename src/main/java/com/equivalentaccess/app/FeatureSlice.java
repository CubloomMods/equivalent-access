package com.equivalentaccess.app;

import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.bus.api.IEventBus;

/**
 * One self-contained feature that owns its registrations, logic and client code. The mod entry
 * point only knows this interface.
 */
public interface FeatureSlice {
    /** Short stable name, used for logging. */
    String name();

    /** Registers what both logical sides need, such as items, messages and commands. */
    void registerCommon(IEventBus modBus);

    /** What a running game finds wrong with the feature's files, for the check command. */
    default List<String> problems(CommandSourceStack source) {
        return List.of();
    }

    /** Registers client-only parts. Called only on the physical client, after registerCommon. */
    default void registerClient(IEventBus modBus) {}
}

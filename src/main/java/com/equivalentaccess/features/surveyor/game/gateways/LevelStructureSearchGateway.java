package com.equivalentaccess.features.surveyor.game.gateways;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.domain.calculators.CommandAnswerCalculator;
import com.equivalentaccess.features.surveyor.domain.entities.CommandAnswerEntity;
import com.equivalentaccess.features.surveyor.domain.entities.CommandFinderEntity;
import com.equivalentaccess.features.surveyor.domain.entities.SearchProgressEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.RunningSearchGateway;
import com.equivalentaccess.features.surveyor.domain.gateways.StructureSearchGateway;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.Structure;

/** Searches the level a player is in. */
public final class LevelStructureSearchGateway implements StructureSearchGateway {
    /** Who searches, and from where. */
    private final ServerPlayer player;

    /** Searches around this player. */
    public LevelStructureSearchGateway(ServerPlayer player) {
        this.player = player;
    }

    /** The id of the player's level. */
    @Override
    public String dimension() {
        return player.serverLevel().dimension().location().toString();
    }

    /** Whether the level's biome source has one of their biomes. */
    @Override
    public boolean spawnsHere(List<String> structures) {
        var biomes =
                player.serverLevel()
                        .getChunkSource()
                        .getGenerator()
                        .getBiomeSource()
                        .possibleBiomes();
        return holders(structures).stream()
                .anyMatch(each -> biomes.stream().anyMatch(each.value().biomes()::contains));
    }

    /** A search that works a little each tick. */
    @Override
    public RunningSearchGateway nearest(List<String> structures, int rings) {
        return new SlicedStructureSearchGateway(
                player.serverLevel(), player.blockPosition(), holders(structures), rings);
    }

    /**
     * Runs the pack's command once, with operator rights and its chat answer hidden. Each step then
     * reads its storage, which is never written, until the answer is not pending.
     */
    @Override
    public RunningSearchGateway ask(CommandFinderEntity finder) {
        boolean succeeded = run(finder);
        String here = dimension();
        SearchProgressEntity first =
                CommandAnswerCalculator.progress(answer(finder, succeeded), here);
        // read in the same tick, before another player's run can overwrite it
        if (!first.pending()) return () -> first;
        return () -> CommandAnswerCalculator.progress(answer(finder, succeeded), here);
    }

    /** Whether the command ran and reported success. */
    private boolean run(CommandFinderEntity finder) {
        boolean[] succeeded = {false};
        try {
            player.server
                    .getCommands()
                    .performPrefixedCommand(
                            player.createCommandSourceStack()
                                    .withPermission(Constants.Compass.COMMAND_PERMISSION)
                                    .withSuppressedOutput()
                                    .withCallback((success, result) -> succeeded[0] |= success),
                            finder.command());
        } catch (RuntimeException ex) {
            // another mod's command: its error costs this search, not the server
            Constants.Mod.LOG.error("Could not run '{}' to find a place", finder.command(), ex);
        }
        return succeeded[0];
    }

    /** What the storage holds now: the player's own entry when it has one, else its root. */
    private CommandAnswerEntity answer(CommandFinderEntity finder, boolean succeeded) {
        if (!succeeded) return CommandAnswerEntity.FAILED;
        CompoundTag held =
                player.server.getCommandStorage().get(ResourceLocation.parse(finder.storage()));
        String own = player.getUUID().toString();
        if (held.contains(own, Tag.TAG_COMPOUND)) held = held.getCompound(own);
        return new CommandAnswerEntity(
                true,
                held.getBoolean("pending"),
                held.contains("found") ? Optional.of(held.getBoolean("found")) : Optional.empty(),
                number(held, "x"),
                number(held, "z"),
                held.contains("dimension")
                        ? Optional.of(held.getString("dimension"))
                        : Optional.empty());
    }

    /** A whole number of the storage, when it has one. */
    private static Optional<Integer> number(CompoundTag held, String key) {
        return held.contains(key, Tag.TAG_ANY_NUMERIC)
                ? Optional.of(held.getInt(key))
                : Optional.empty();
    }

    /** Where the player stands. */
    @Override
    public double x() {
        return player.getX();
    }

    /** Where the player stands. */
    @Override
    public double z() {
        return player.getZ();
    }

    /** The registered structures among these ids. */
    private List<Holder<Structure>> holders(List<String> structures) {
        Registry<Structure> registry =
                player.serverLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
        return structures.stream()
                .map(ResourceLocation::tryParse)
                .flatMap(id -> Optional.ofNullable(id).stream())
                .flatMap(id ->
                        registry.getHolder(ResourceKey.create(Registries.STRUCTURE, id)).stream())
                .map(each -> (Holder<Structure>) each)
                .toList();
    }
}

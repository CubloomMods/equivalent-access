package com.equivalentaccess.features.bestiary.sigil.game.gateways;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.sigil.domain.gateways.SummonWorldGateway;
import com.equivalentaccess.features.bestiary.sigil.game.handlers.SummonMarkHandler;
import com.equivalentaccess.features.bestiary.sigil.game.services.SummonedShapeService;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;

/** Summons at one spot of one player's level. */
public final class LevelSummonWorldGateway implements SummonWorldGateway {
    /** Who summons. */
    private final ServerPlayer player;

    /** Where the creature appears. */
    private final BlockPos spot;

    /** Whether it stands on the clicked block. */
    private final boolean onTop;

    /** A summon at {@code spot}; {@code onTop} puts the creature on that block. */
    public LevelSummonWorldGateway(ServerPlayer player, BlockPos spot, boolean onTop) {
        this.player = player;
        this.spot = spot;
        this.onTop = onTop;
    }

    /** True for a registered entity type. */
    @Override
    public boolean knows(String entityId) {
        return type(entityId).isPresent();
    }

    /** True for a hostile creature on peaceful. */
    @Override
    public boolean tooPeacefulFor(String entityId) {
        return player.serverLevel().getDifficulty() == Difficulty.PEACEFUL
                && type(entityId).map(t -> !t.getCategory().isFriendly()).orElse(false);
    }

    /** True when the creature's box at the spot touches no block. */
    @Override
    public boolean hasRoom(String entityId) {
        return type(entityId)
                .map(t ->
                        player.serverLevel()
                                .noCollision(
                                        t.getSpawnAABB(
                                                spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5)))
                .orElse(false);
    }

    /** Marks what it spawned; an error from the creature counts as refused. */
    @Override
    public boolean spawn(String entityId) {
        try {
            Optional<Entity> spawned =
                    type(entityId)
                            .map(t ->
                                    t.spawn(
                                            player.serverLevel(),
                                            null,
                                            player,
                                            spot,
                                            MobSpawnType.MOB_SUMMONED,
                                            true,
                                            onTop));
            spawned.ifPresent(entity -> {
                SummonedShapeService.size(entity);
                // a jockey's rider and mount were summoned with it
                entity.getRootVehicle()
                        .getSelfAndPassengers()
                        .forEach(each -> {
                            SummonMarkHandler.put(each);
                            SummonedShapeService.keepGear(each);
                        });
            });
            return spawned.isPresent();
        } catch (RuntimeException ex) {
            // Another mod's creature: its error fails the summon, not the server.
            Constants.Mod.LOG.error("Could not summon {}", entityId, ex);
            return false;
        }
    }

    /** The creature type of an id, if any. */
    private static Optional<EntityType<?>> type(String entityId) {
        return Optional.ofNullable(ResourceLocation.tryParse(entityId))
                .flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional);
    }
}
